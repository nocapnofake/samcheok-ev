package com.samcheok.ev.service;

import com.samcheok.ev.dao.ChargerDao;
import com.samcheok.ev.dao.ChargerHistoryDao;
import com.samcheok.ev.dao.RegionDao;
import com.samcheok.ev.dao.StationDao;
import com.samcheok.ev.domain.Charger;
import com.samcheok.ev.domain.ChargerStatusHistory;
import com.samcheok.ev.domain.ChargingStation;
import com.samcheok.ev.domain.EmmdRegion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * [팀원 B - 충전소 조회·검색 리드] 충전소·충전기 조회/복합검색/등록 서비스
 */
@Service
public class StationService {

    private final StationDao stationDao;
    private final ChargerDao chargerDao;
    private final ChargerHistoryDao historyDao;
    private final RegionDao regionDao;

    public StationService(StationDao stationDao,
                          ChargerDao chargerDao,
                          ChargerHistoryDao historyDao,
                          RegionDao regionDao) {
        this.stationDao = stationDao;
        this.chargerDao = chargerDao;
        this.historyDao = historyDao;
        this.regionDao = regionDao;
    }

    public List<EmmdRegion> getAllRegions() {
        return regionDao.findAll();
    }

    public List<String> getDistinctOperators() {
        return stationDao.findDistinctOperators();
    }

    public List<ChargingStation> searchStations(Long regionId, String busiNm, String speedType, String limitYn, String keyword) {
        return stationDao.search(regionId, busiNm, speedType, limitYn, keyword);
    }

    public ChargingStation getStationById(Long stationId) {
        return stationDao.findById(stationId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 충전소입니다. ID=" + stationId));
    }

    public List<Charger> getChargersByStation(Long stationId) {
        return chargerDao.findByStationId(stationId);
    }

    public List<ChargerStatusHistory> getStatusHistoryByStation(Long stationId, int limit) {
        return historyDao.findRecentByStationId(stationId, limit);
    }

    @Transactional
    public Long createStationWithInitialCharger(ChargingStation station, String chgerType, int outputKw) {
        if (stationDao.findByStatId(station.getStatId().trim()).isPresent()) {
            throw new IllegalArgumentException("이미 등록된 충전소 ID입니다: " + station.getStatId());
        }
        Long stationId = stationDao.save(station);

        Charger initial = new Charger();
        initial.setStationId(stationId);
        initial.setChgerId("01");
        String type = (chgerType != null && !chgerType.isBlank()) ? chgerType : "04";
        initial.setChgerType(type);
        boolean isSlow = "02".equals(type) || "08".equals(type);
        initial.setSpeedType(isSlow ? "SLOW" : "FAST");
        initial.setOutputKw(outputKw > 0 ? outputKw : (isSlow ? 7 : 50));
        initial.setCurrentStat("2");
        initial.setStatUpdDt("MANUAL");
        chargerDao.save(initial);
        return stationId;
    }
}
