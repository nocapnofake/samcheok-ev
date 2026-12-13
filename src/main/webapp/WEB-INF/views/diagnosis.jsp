<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>삼척시 12개 읍·면·동 충전 인프라 통계 진단</h1>
        <p><strong>Apache Commons Math 3.6.1</strong> (`DescriptiveStatistics`, `SimpleRegression`)로 평균·표준편차·Z-Score를 산출해 평균 미만 부족 지역을 자동 판정합니다.</p>
    </div>
    <a href="/diagnosis/export/excel" class="btn btn-primary">📊 4시트 엑셀(.xlsx) 내보내기</a>
</div>

<div class="kpi-grid">
    <div class="kpi-card primary">
        <div class="kpi-label">읍면동당 평균 충전기 (μ)</div>
        <div class="kpi-value">${summary.meanChargersPerRegion}대</div>
        <div class="kpi-sub">표준편차 σ = ${summary.stdChargersPerRegion}대</div>
    </div>
    <div class="kpi-card">
        <div class="kpi-label">읍면동당 평균 급속 비율</div>
        <div class="kpi-value">${summary.meanFastRatioPct}%</div>
        <div class="kpi-sub">표준편차 σ = ${summary.stdFastRatioPct}%</div>
    </div>
    <div class="kpi-card danger">
        <div class="kpi-label">부족 판정 읍·면·동</div>
        <div class="kpi-value">${summary.severeDeficitCount + summary.deficitCount}곳</div>
        <div class="kpi-sub">심각 부족 ${summary.severeDeficitCount} · 평균 미만 ${summary.deficitCount} · 양호 ${summary.adequateCount}</div>
    </div>
    <div class="kpi-card">
        <div class="kpi-label">고장·점검 vs 제보 회귀</div>
        <div class="kpi-value">r = ${summary.correlationR}</div>
        <div class="kpi-sub">결정계수 R² = ${summary.rSquared}</div>
    </div>
</div>

<section class="card">
    <div class="card-title">
        <span>📊 읍·면·동별 충전 인프라 진단표 (부족 지역 우선 정렬)</span>
        <span style="font-size:0.84rem; color:#64748b;">붉은 행: 심각 부족(평균 미만 &amp; Z≤-0.6 또는 급속 0대) · 노란 행: 평균 미만 부족</span>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>읍면동</th>
                <th>인구</th>
                <th>충전소</th>
                <th>총 충전기</th>
                <th>급속 / 완속</th>
                <th>급속비율</th>
                <th>운영기관수</th>
                <th>가용률</th>
                <th>Z-Score</th>
                <th>미처리 제보</th>
                <th>진단 판정</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${summary.regionList}">
                <tr class="${r.statusGrade == 'SEVERE_DEFICIT' ? 'row-severe' : (r.statusGrade == 'DEFICIT' ? 'row-deficit' : '')}">
                    <td><strong><a href="/stations?regionId=${r.regionId}"><c:out value="${r.regionName}"/></a></strong></td>
                    <td><fmt:formatNumber value="${r.population}"/></td>
                    <td>${r.stationCount}개소</td>
                    <td><strong>${r.totalChargers}대</strong></td>
                    <td>${r.fastChargers} / ${r.slowChargers}</td>
                    <td>
                        <span class="bar-track">
                            <span class="bar-fill ${r.fastRatioPct == 0 ? 'danger' : (r.fastRatioPct < summary.meanFastRatioPct ? 'warn' : '')}" style="width:${r.fastRatioPct}%;"></span>
                        </span>
                        ${r.fastRatioPct}%
                    </td>
                    <td>${r.operatorCount}개사</td>
                    <td>${r.availabilityRatePct}%</td>
                    <td>${r.zScore}</td>
                    <td>${r.openReportCount}건</td>
                    <td>
                        <span class="badge ${r.statusGrade == 'SEVERE_DEFICIT' ? 'badge-severe' : (r.statusGrade == 'DEFICIT' ? 'badge-deficit' : 'badge-ok')}">
                            <c:out value="${r.statusLabel}"/>
                        </span>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<section class="card">
    <div class="card-title"><span>🏢 운영기관별 충전소·충전기 분포</span></div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr><th>운영기관</th><th>충전소 수</th><th>총 충전기</th><th>급속 충전기</th><th>점유율</th></tr>
            </thead>
            <tbody>
            <c:forEach var="op" items="${summary.operatorShares}">
                <tr>
                    <td><strong><c:out value="${op.busiNm}"/></strong></td>
                    <td>${op.stationCount}개소</td>
                    <td>${op.chargerCount}대</td>
                    <td>${op.fastCount}대</td>
                    <td>
                        <span class="bar-track"><span class="bar-fill" style="width:${op.sharePct}%;"></span></span>
                        ${op.sharePct}%
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="common/footer.jsp" %>
