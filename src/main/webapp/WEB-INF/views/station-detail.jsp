<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1><c:out value="${station.statNm}"/></h1>
        <p><c:out value="${station.regionName}"/> · <c:out value="${station.addr}"/> (<c:out value="${station.statId}"/>)</p>
    </div>
    <div style="display:flex; gap:8px;">
        <a href="/reports/new?stationId=${station.stationId}" class="btn btn-accent">＋ 이 충전소 불편 제보</a>
        <a href="/stations" class="btn btn-outline">목록으로</a>
    </div>
</div>

<section class="card">
    <div class="card-title">
        <span>🗺️ 충전소 위치 지도</span>
        <span class="badge ${not empty kakaoMapJsKey ? 'badge-ok' : 'badge-info'}">
            ${not empty kakaoMapJsKey ? '카카오맵 연동' : '실시간 인터랙티브 지도 (카카오맵 JS 키 등록 시 카카오맵 전환)'}
        </span>
    </div>

    <c:choose>
        <c:when test="${not empty station.lat and not empty station.lng}">
            <div id="stationMap"
                 data-lat="${station.lat}"
                 data-lng="${station.lng}"
                 data-name="<c:out value='${station.statNm}'/>"
                 data-addr="<c:out value='${station.addr}'/>"
                 style="width:100%; height:360px; border-radius:10px; border:1px solid #cbd5e1; background:#e2e8f0;">
            </div>

            <c:choose>
                <c:when test="${not empty kakaoMapJsKey}">
                    <script src="https://dapi.kakao.com/v2/maps/sdk.js?appkey=${kakaoMapJsKey}&autoload=false"
                            onerror="document.getElementById('stationMap').innerHTML='<div style=\'padding:36px;text-align:center;color:#b91c1c;\'><strong>카카오맵 SDK를 불러오지 못했습니다.</strong><br><span style=\'font-size:0.88rem;color:#475569;\'>카카오디벨로퍼스 → [제품 설정 → 카카오맵 활성화 ON] 및 [플랫폼 → Web 도메인 http://localhost:8080 등록]을 확인해 주세요.</span></div>';"></script>
                    <script>
                        (function () {
                            var el = document.getElementById('stationMap');
                            var lat = parseFloat(el.dataset.lat);
                            var lng = parseFloat(el.dataset.lng);
                            var esc = function (s) {
                                return String(s || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
                            };
                            var name = esc(el.dataset.name);
                            var addr = esc(el.dataset.addr);

                            if (window.kakao && window.kakao.maps) {
                                window.kakao.maps.load(function () {
                                    var pos = new kakao.maps.LatLng(lat, lng);
                                    var map = new kakao.maps.Map(el, { center: pos, level: 3 });
                                    map.addControl(new kakao.maps.ZoomControl(), kakao.maps.ControlPosition.RIGHT);
                                    map.addControl(new kakao.maps.MapTypeControl(), kakao.maps.ControlPosition.TOPRIGHT);
                                    var marker = new kakao.maps.Marker({ position: pos, map: map });
                                    var iw = new kakao.maps.InfoWindow({
                                        content: '<div style="padding:8px 12px; font-size:13px; line-height:1.4; white-space:nowrap;">'
                                            + '<strong>' + name + '</strong><br><span style="color:#64748b; font-size:12px;">' + addr + '</span></div>'
                                    });
                                    iw.open(map, marker);
                                });
                            }
                        })();
                    </script>
                </c:when>
                <c:otherwise>
                    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
                    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                    <script>
                        (function () {
                            var el = document.getElementById('stationMap');
                            var lat = parseFloat(el.dataset.lat);
                            var lng = parseFloat(el.dataset.lng);
                            var esc = function (s) {
                                return String(s || '').replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
                            };
                            var name = esc(el.dataset.name);
                            var addr = esc(el.dataset.addr);

                            if (window.L) {
                                var map = L.map('stationMap').setView([lat, lng], 16);
                                L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                                    maxZoom: 19,
                                    attribution: '&copy; OpenStreetMap contributors'
                                }).addTo(map);
                                var marker = L.marker([lat, lng]).addTo(map);
                                marker.bindPopup('<strong>' + name + '</strong><br>' + addr).openPopup();
                            }
                        })();
                    </script>
                </c:otherwise>
            </c:choose>
        </c:when>
        <c:otherwise>
            <div style="padding:28px; text-align:center; color:#64748b; background:#f8fafc; border-radius:10px;">
                등록된 위치 정보가 없어 지도를 표시할 수 없습니다.
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="card">
    <div class="card-title"><span>📋 충전소 기본 정보</span></div>
    <div class="table-wrap">
        <table>
            <tbody>
            <tr>
                <th style="width:160px;">운영기관</th>
                <td><c:out value="${station.busiNm}"/> (<c:out value="${station.busiId}"/>)</td>
                <th style="width:160px;">이용 가능 시간</th>
                <td><c:out value="${station.useTime}"/></td>
            </tr>
            <tr>
                <th>주차료 무료</th>
                <td>${station.parkingFree == 'Y' ? '무료' : '유료/조건부'}</td>
                <th>이용 제한 여부</th>
                <td>
                    ${station.limitYn == 'Y' ? '제한 있음' : '외부 개방 (제한 없음)'}
                    <c:if test="${not empty station.limitDetail}"> — <c:out value="${station.limitDetail}"/></c:if>
                </td>
            </tr>
            </tbody>
        </table>
    </div>
</section>

<div class="two-col">
    <section class="card">
        <div class="card-title"><span>🔌 소속 충전기 실시간 상태 (${chargers.size()}대)</span></div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr><th>충전기 ID</th><th>속도</th><th>타입</th><th>출력</th><th>현재 상태</th></tr>
                </thead>
                <tbody>
                <c:forEach var="c" items="${chargers}">
                    <tr>
                        <td><strong>#<c:out value="${c.chgerId}"/></strong></td>
                        <td><span class="badge ${c.speedType == 'FAST' ? 'badge-fast' : 'badge-slow'}"><c:out value="${c.speedLabel}"/></span></td>
                        <td><c:out value="${c.chgerTypeLabel}"/></td>
                        <td>${c.outputKw} kW</td>
                        <td><span class="badge badge-stat-${c.currentStat}"><c:out value="${c.statLabel}"/></span></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>

    <section class="card">
        <div class="card-title"><span>🕒 동기화 상태 이력 (최근 20건)</span></div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr><th>배치</th><th>충전기</th><th>상태</th><th>기록 시각</th></tr>
                </thead>
                <tbody>
                <c:forEach var="h" items="${histories}">
                    <tr>
                        <td>#${h.batchId}</td>
                        <td>#<c:out value="${h.chgerId}"/></td>
                        <td><span class="badge badge-stat-${h.statCode}"><c:out value="${h.statLabel}"/></span></td>
                        <td style="font-size:0.82rem; color:#64748b;">${h.recordedAt}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </section>
</div>

<section class="card">
    <div class="card-title"><span>📝 이 충전소의 불편 제보 (${reports.size()}건)</span></div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr><th>유형</th><th>제목</th><th>작성자</th><th>처리상태</th><th>상세</th></tr>
            </thead>
            <tbody>
            <c:forEach var="rep" items="${reports}">
                <tr>
                    <td><span class="badge badge-info"><c:out value="${rep.categoryLabel}"/></span></td>
                    <td><c:out value="${rep.title}"/></td>
                    <td><c:out value="${rep.authorName}"/></td>
                    <td><span class="badge ${rep.status == 'RESOLVED' ? 'badge-resolved' : (rep.status == 'IN_PROGRESS' ? 'badge-progress' : 'badge-severe')}"><c:out value="${rep.statusLabel}"/></span></td>
                    <td><a href="/reports/${rep.reportId}" class="btn btn-sm btn-outline">보기</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty reports}">
                <tr><td colspan="5" style="text-align:center; color:#64748b; padding:18px;">등록된 불편 제보가 없습니다.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="common/footer.jsp" %>
