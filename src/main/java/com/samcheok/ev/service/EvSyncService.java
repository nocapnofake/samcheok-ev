package com.samcheok.ev.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.samcheok.ev.dao.ChargerDao;
import com.samcheok.ev.dao.ChargerHistoryDao;
import com.samcheok.ev.dao.RegionDao;
import com.samcheok.ev.dao.StationDao;
import com.samcheok.ev.dao.SyncBatchDao;
import com.samcheok.ev.domain.Charger;
import com.samcheok.ev.domain.ChargerStatusHistory;
import com.samcheok.ev.domain.ChargingStation;
import com.samcheok.ev.domain.EmmdRegion;
import com.samcheok.ev.domain.SyncBatchLog;
import com.samcheok.ev.dto.EvApiItemDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * [팀원 A - DB/API 동기화 리드]
 * 환경부(한국환경공단) 전기자동차 충전소 정보 Open API(getChargerInfo) 현황 동기화 및 상태 이력 누적 서비스
 * - ev.api.service-key가 설정되어 있으면 실제 공공데이터포털 API를 호출(LIVE_API)
 * - 미설정 시 공식 응답 JSON 스펙과 동일한 삼척시 로컬 피드(SAMPLE_FALLBACK)로 안전하게 동기화
 */
@Service
public class EvSyncService {

    private static final Logger log = LoggerFactory.getLogger(EvSyncService.class);

    @Value("${ev.api.base-url:https://apis.data.go.kr/B552584/EvCharger/getChargerInfo}")
    private String apiBaseUrl;

    @Value("${ev.api.service-key:}")
    private String apiServiceKey;

    @Value("${ev.api.zcode:51}")
    private String zcode;

    @Value("${ev.api.zscode:51230}")
    private String zscode;

    @Value("${ev.api.num-of-rows:999}")
    private int numOfRows;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final RegionDao regionDao;
    private final StationDao stationDao;
    private final ChargerDao chargerDao;
    private final SyncBatchDao syncBatchDao;
    private final ChargerHistoryDao historyDao;

    public EvSyncService(RestClient restClient,
                         ObjectMapper objectMapper,
                         RegionDao regionDao,
                         StationDao stationDao,
                         ChargerDao chargerDao,
                         SyncBatchDao syncBatchDao,
                         ChargerHistoryDao historyDao) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
        this.regionDao = regionDao;
        this.stationDao = stationDao;
        this.chargerDao = chargerDao;
        this.syncBatchDao = syncBatchDao;
        this.historyDao = historyDao;
    }

    public boolean isLiveApiConfigured() {
        return apiServiceKey != null && !apiServiceKey.isBlank();
    }

    public List<SyncBatchLog> getRecentBatches(int limit) {
        return syncBatchDao.findRecent(limit);
    }

    public List<ChargerStatusHistory> getRecentHistories(int limit) {
        return historyDao.findRecentAll(limit);
    }

    @Transactional
    public SyncBatchLog syncSamcheokChargers(Long triggeredByUserId, boolean forceSample) {
        boolean useLive = !forceSample && isLiveApiConfigured();
        String mode = useLive ? "LIVE_API" : "SAMPLE_FALLBACK";

        List<EvApiItemDto> items;
        String detailMessage;
        try {
            if (useLive) {
                items = fetchFromLiveApi();
                detailMessage = "환경부 EV Open API 실시간 동기화 완료 (zscode=" + zscode + ")";
            } else {
                items = loadSampleApiFeed();
                detailMessage = "공식 환경부 EV API JSON 스펙 샘플 피드 동기화 완료 (API 키 등록 시 즉시 LIVE 전환)";
            }
        } catch (Exception ex) {
            log.warn("EV API 호출 실패, 실패 배치 로그 기록: {}", ex.getMessage());
            SyncBatchLog failed = new SyncBatchLog();
            failed.setTriggeredBy(triggeredByUserId);
            failed.setSyncMode(mode);
            failed.setFetchedCount(0);
            failed.setStationCount(0);
            failed.setChargerCount(0);
            failed.setStatus("FAILED");
            failed.setMessage("동기화 오류: " + ex.getMessage());
            Long id = syncBatchDao.save(failed);
            failed.setBatchId(id);
            return failed;
        }

        List<EmmdRegion> regions = regionDao.findAll();
        Map<String, Long> stationIdCache = new HashMap<>();
        Set<String> syncedStatIds = new HashSet<>();
        List<ChargerStatusHistory> snapshots = new ArrayList<>();
        int deletedSkipped = 0;

        for (EvApiItemDto item : items) {
            if (item.getStatId() == null || item.getStatId().isBlank() || item.getChgerId() == null) {
                continue;
            }
            if ("Y".equalsIgnoreCase(item.getDelYn())) {
                deletedSkipped++;
                continue;
            }
            Double lat = parseDoubleOrNull(item.getLat());
            Double lng = parseDoubleOrNull(item.getLng());
            Long regionId = resolveRegionId(item.getAddr(), lat, lng, regions);

            Long stationId = stationIdCache.computeIfAbsent(item.getStatId().trim(), sid -> {
                ChargingStation station = toStationEntity(item, regionId);
                Optional<ChargingStation> existing = stationDao.findByStatId(sid);
                if (existing.isPresent()) {
                    Long existId = existing.get().getStationId();
                    stationDao.updateFromSync(existId, station);
                    return existId;
                }
                return stationDao.save(station);
            });
            syncedStatIds.add(item.getStatId().trim());

            Charger charger = toChargerEntity(item, stationId);
            Optional<Charger> existingCharger = chargerDao.findByStationAndChgerId(stationId, charger.getChgerId());
            Long chargerPk;
            if (existingCharger.isPresent()) {
                chargerPk = existingCharger.get().getChargerPk();
                chargerDao.updateFromSync(chargerPk, charger);
            } else {
                chargerPk = chargerDao.save(charger);
            }

            ChargerStatusHistory snap = new ChargerStatusHistory();
            snap.setChargerPk(chargerPk);
            snap.setStatCode(charger.getCurrentStat());
            snapshots.add(snap);
        }

        SyncBatchLog batch = new SyncBatchLog();
        batch.setTriggeredBy(triggeredByUserId);
        batch.setSyncMode(mode);
        batch.setFetchedCount(items.size());
        batch.setStationCount(syncedStatIds.size());
        batch.setChargerCount(snapshots.size());
        batch.setStatus("SUCCESS");
        String delInfo = deletedSkipped > 0 ? " (철거/삭제 " + deletedSkipped + "대 제외)" : "";
        batch.setMessage(detailMessage + " — 충전소 " + syncedStatIds.size() + "개소 / 충전기 " + snapshots.size() + "대 저장" + delInfo);
        Long batchId = syncBatchDao.save(batch);
        batch.setBatchId(batchId);

        for (ChargerStatusHistory s : snapshots) {
            s.setBatchId(batchId);
        }
        historyDao.batchInsert(snapshots);

        return batch;
    }

    private List<EvApiItemDto> fetchFromLiveApi() throws Exception {
        String encodedKey = normalizeServiceKey(apiServiceKey);

        // 1차 시도: 강원특별자치도 신코드 (zcode=51, zscode=51230)
        List<EvApiItemDto> items = callEvApi(encodedKey, zcode, zscode);
        if (!items.isEmpty()) {
            return items;
        }

        // 2차 폴백: 환경부 API가 구 행정구역코드(42 / 42230)를 사용하는 경우 자동 재조회
        if ("51".equals(zcode) || "51230".equals(zscode)) {
            log.info("zcode={}/zscode={} 응답 0건 → 구 강원 코드(42/42230)로 자동 재조회", zcode, zscode);
            items = callEvApi(encodedKey, "42", "42230");
            if (!items.isEmpty()) {
                return items;
            }
        }
        return items;
    }

    private List<EvApiItemDto> callEvApi(String encodedKey, String targetZcode, String targetZscode) throws Exception {
        String url = apiBaseUrl
                + "?serviceKey=" + encodedKey
                + "&pageNo=1&numOfRows=" + numOfRows
                + "&zcode=" + targetZcode
                + "&zscode=" + targetZscode
                + "&dataType=JSON";
        String body = restClient.get().uri(URI.create(url)).retrieve().body(String.class);
        if (body == null || body.isBlank()) {
            throw new IllegalStateException("환경부 API 응답이 비어 있습니다.");
        }
        String trimmed = body.trim();
        if (trimmed.startsWith("<")) {
            throw new IllegalStateException("환경부 API가 JSON 대신 XML 오류를 반환했습니다. 인증키 승인 상태(발급 후 1~2시간 소요)를 확인해 주세요: "
                    + trimmed.substring(0, Math.min(200, trimmed.length())));
        }
        return parseEvApiJson(trimmed);
    }

    /**
     * 공공데이터포털 Encoding 키(% 포함)와 Decoding 키(일반 문자열) 모두 자동 처리
     */
    private String normalizeServiceKey(String rawKey) {
        String trimmed = rawKey.trim();
        if (trimmed.contains("%")) {
            return trimmed;
        }
        return URLEncoder.encode(trimmed, StandardCharsets.UTF_8);
    }

    private List<EvApiItemDto> loadSampleApiFeed() throws Exception {
        ClassPathResource resource = new ClassPathResource("sample-data/samcheok_ev_api_sample.json");
        try (InputStream is = resource.getInputStream()) {
            JsonNode root = objectMapper.readTree(is);
            return extractItems(root);
        }
    }

    List<EvApiItemDto> parseEvApiJson(String jsonBody) throws Exception {
        JsonNode root = objectMapper.readTree(jsonBody);
        return extractItems(root);
    }

    private List<EvApiItemDto> extractItems(JsonNode root) throws Exception {
        JsonNode itemsNode = root.path("items").path("item");
        if (itemsNode.isMissingNode() || itemsNode.isNull()) {
            itemsNode = root.path("response").path("body").path("items").path("item");
        }
        List<EvApiItemDto> result = new ArrayList<>();
        if (itemsNode.isArray()) {
            for (JsonNode node : itemsNode) {
                result.add(objectMapper.treeToValue(node, EvApiItemDto.class));
            }
        } else if (itemsNode.isObject()) {
            result.add(objectMapper.treeToValue(itemsNode, EvApiItemDto.class));
        }
        return result;
    }

    /**
     * 3단계 삼척시 12개 읍·면·동 자동 매핑:
     * 1) 행정읍면동명 직접 일치 → 2) 소속 법정동/리 일치 → 3) 위도·경도(lat/lng) 기반 최단거리 중심점 매핑
     */
    public Long resolveRegionId(String addr, Double lat, Double lng, List<EmmdRegion> regions) {
        if (addr != null && !addr.isBlank()) {
            for (EmmdRegion r : regions) {
                if (addr.contains(r.getRegionName())) {
                    return r.getRegionId();
                }
            }
            for (EmmdRegion r : regions) {
                if (r.getLegalDongs() != null) {
                    for (String dong : r.getLegalDongs().split(",")) {
                        String trimmed = dong.trim();
                        if (!trimmed.isEmpty() && addr.contains(trimmed)) {
                            return r.getRegionId();
                        }
                    }
                }
            }
        }
        // 도로명 주소에 읍·면·동이 누락된 경우 좌표 기반 최단거리 읍면동 매핑
        if (lat != null && lng != null && lat > 36.0 && lng > 127.0) {
            Map<String, double[]> centroids = Map.ofEntries(
                    Map.entry("교동",   new double[]{37.4560, 129.1670}),
                    Map.entry("성내동", new double[]{37.4415, 129.1605}),
                    Map.entry("남양동", new double[]{37.4440, 129.1690}),
                    Map.entry("정라동", new double[]{37.4355, 129.1820}),
                    Map.entry("도계읍", new double[]{37.2345, 129.0462}),
                    Map.entry("원덕읍", new double[]{37.1635, 129.3380}),
                    Map.entry("근덕면", new double[]{37.3670, 129.2280}),
                    Map.entry("미로면", new double[]{37.3921, 129.0924}),
                    Map.entry("하장면", new double[]{37.3452, 128.9481}),
                    Map.entry("노곡면", new double[]{37.2720, 129.1520}),
                    Map.entry("가곡면", new double[]{37.1620, 129.2180}),
                    Map.entry("신기면", new double[]{37.3350, 129.0750})
            );
            Long bestId = null;
            double bestDist = Double.MAX_VALUE;
            for (EmmdRegion r : regions) {
                double[] c = centroids.get(r.getRegionName());
                if (c != null) {
                    double dLat = lat - c[0];
                    double dLng = lng - c[1];
                    double distSq = dLat * dLat + dLng * dLng;
                    if (distSq < bestDist) {
                        bestDist = distSq;
                        bestId = r.getRegionId();
                    }
                }
            }
            if (bestId != null) {
                return bestId;
            }
        }
        return regions.isEmpty() ? 1L : regions.get(0).getRegionId();
    }

    private ChargingStation toStationEntity(EvApiItemDto item, Long regionId) {
        ChargingStation s = new ChargingStation();
        s.setStatId(item.getStatId().trim());
        s.setRegionId(regionId);
        s.setStatNm(item.getStatNm() != null ? item.getStatNm().trim() : item.getStatId());
        s.setAddr(item.getAddr() != null ? item.getAddr().trim() : "강원특별자치도 삼척시");
        s.setLat(parseDoubleOrNull(item.getLat()));
        s.setLng(parseDoubleOrNull(item.getLng()));
        s.setBusiId(item.getBusiId());
        s.setBusiNm(item.getBusiNm() != null && !item.getBusiNm().isBlank() ? item.getBusiNm().trim() : "미지정");
        s.setUseTime(item.getUseTime() != null && !item.getUseTime().isBlank() ? item.getUseTime().trim() : "24시간 이용가능");
        s.setParkingFree("N".equalsIgnoreCase(item.getParkingFree()) ? "N" : "Y");
        s.setLimitYn("Y".equalsIgnoreCase(item.getLimitYn()) ? "Y" : "N");
        s.setLimitDetail(item.getLimitDetail() != null ? item.getLimitDetail().trim() : "");
        return s;
    }

    private Charger toChargerEntity(EvApiItemDto item, Long stationId) {
        Charger c = new Charger();
        c.setStationId(stationId);
        c.setChgerId(item.getChgerId().trim());
        String type = item.getChgerType() != null && !item.getChgerType().isBlank() ? item.getChgerType().trim() : "02";
        c.setChgerType(type);
        boolean isSlow = "02".equals(type) || "08".equals(type);
        c.setSpeedType(isSlow ? "SLOW" : "FAST");

        int kw = parseIntOrDefault(item.getOutput(), isSlow ? 7 : 50);
        c.setOutputKw(kw > 0 ? kw : (isSlow ? 7 : 50));

        String stat = normalizeStat(item.getStat());
        c.setCurrentStat(stat);
        c.setStatUpdDt(item.getStatUpdDt());
        return c;
    }

    private String normalizeStat(String stat) {
        if (stat == null) return "9";
        return switch (stat.trim()) {
            case "1", "2", "3", "4", "5", "9" -> stat.trim();
            default -> "9";
        };
    }

    private Double parseDoubleOrNull(String v) {
        if (v == null || v.isBlank()) return null;
        try {
            return Double.parseDouble(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private int parseIntOrDefault(String v, int def) {
        if (v == null || v.isBlank()) return def;
        try {
            return (int) Math.round(Double.parseDouble(v.trim()));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
