<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>삼척시 전기차 충전 인프라 현황 및 진단 대시보드</h1>
        <p>환경부 EV Open API 기반 12개 읍·면·동 충전소 현황·부족 지역 통계 진단(Apache Commons Math)과 현장 불편 제보를 통합 관리합니다.</p>
    </div>
    <div style="display:flex; gap:8px; flex-wrap:wrap;">
        <a href="/diagnosis/export/excel" class="btn btn-primary">📊 엑셀 리포트(.xlsx)</a>
        <a href="/reports/new" class="btn btn-accent">＋ 불편 제보 등록</a>
    </div>
</div>

<div class="kpi-grid">
    <div class="kpi-card primary">
        <div class="kpi-label">삼척시 등록 충전소 / 충전기</div>
        <div class="kpi-value">${summary.totalStations}개소 · ${summary.totalChargers}대</div>
        <div class="kpi-sub">급속 ${summary.totalFastChargers}대 (${summary.overallFastRatioPct}%) · 완속 ${summary.totalSlowChargers}대</div>
    </div>
    <div class="kpi-card">
        <div class="kpi-label">실시간 충전기 상태</div>
        <div class="kpi-value">${summary.totalAvailableChargers}대 사용가능</div>
        <div class="kpi-sub">충전중 ${summary.totalChargingChargers}대 · 통신이상/점검/중지 <strong>${summary.totalIssueChargers}대</strong></div>
    </div>
    <div class="kpi-card danger">
        <div class="kpi-label">평균 미만 부족 읍·면·동</div>
        <div class="kpi-value">${summary.severeDeficitCount + summary.deficitCount} / 12곳</div>
        <div class="kpi-sub">심각 부족 ${summary.severeDeficitCount}곳 · 평균 ${summary.meanChargersPerRegion}대 (σ=${summary.stdChargersPerRegion})</div>
    </div>
    <div class="kpi-card">
        <div class="kpi-label">미처리 현장 불편 제보</div>
        <div class="kpi-value">${summary.totalOpenReports}건</div>
        <div class="kpi-sub">고장·점검 vs 제보 상관계수 r = ${summary.correlationR}</div>
    </div>
</div>

<div class="two-col">
    <section class="card">
        <div class="card-title">
            <span>🚨 평균 대비 충전 인프라 부족 읍·면·동 TOP 현황</span>
            <a href="/diagnosis" class="btn btn-sm btn-outline">전체 12개 읍면동 진단 →</a>
        </div>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>읍면동</th>
                    <th>충전소</th>
                    <th>충전기(급속/완속)</th>
                    <th>급속비율</th>
                    <th>Z-Score</th>
                    <th>진단 판정</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="r" items="${summary.regionList}" end="7">
                    <tr class="${r.statusGrade == 'SEVERE_DEFICIT' ? 'row-severe' : (r.statusGrade == 'DEFICIT' ? 'row-deficit' : '')}">
                        <td><strong><a href="/stations?regionId=${r.regionId}"><c:out value="${r.regionName}"/></a></strong></td>
                        <td>${r.stationCount}개소</td>
                        <td>${r.totalChargers}대 (${r.fastChargers}/${r.slowChargers})</td>
                        <td>${r.fastRatioPct}%</td>
                        <td>${r.zScore}</td>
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
        <div class="card-title">
            <span>📝 최근 불편 제보</span>
            <a href="/reports" class="btn btn-sm btn-outline">전체 제보 →</a>
        </div>
        <c:forEach var="rep" items="${recentReports}">
            <div style="padding:10px 0; border-bottom:1px solid #e2e8f0;">
                <div style="display:flex; justify-content:space-between; gap:8px; margin-bottom:4px;">
                    <span class="badge badge-info"><c:out value="${rep.categoryLabel}"/></span>
                    <span class="badge ${rep.status == 'RESOLVED' ? 'badge-resolved' : (rep.status == 'IN_PROGRESS' ? 'badge-progress' : 'badge-severe')}">
                        <c:out value="${rep.statusLabel}"/>
                    </span>
                </div>
                <a href="/reports/${rep.reportId}" style="font-weight:700; color:#0f172a; text-decoration:none;">
                    <c:out value="${rep.title}"/>
                </a>
                <div style="font-size:0.82rem; color:#64748b; margin-top:2px;">
                    <c:out value="${rep.regionName}"/> · <c:out value="${rep.stationName}"/> · <c:out value="${rep.authorName}"/>
                </div>
            </div>
        </c:forEach>
    </section>
</div>

<section class="card">
    <div class="card-title">
        <span>🔄 최근 공공 API 현황 동기화 이력</span>
        <span class="badge ${liveApiConfigured ? 'badge-ok' : 'badge-muted'}">
            ${liveApiConfigured ? 'LIVE API 키 연결됨' : '샘플 스펙 모드 (API 키 등록 시 즉시 LIVE 전환)'}
        </span>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr><th>배치 #</th><th>모드</th><th>수집 건수</th><th>충전소/충전기</th><th>실행자</th><th>상태</th><th>메시지</th></tr>
            </thead>
            <tbody>
            <c:forEach var="b" items="${recentBatches}">
                <tr>
                    <td>#${b.batchId}</td>
                    <td><span class="badge badge-info"><c:out value="${b.syncMode}"/></span></td>
                    <td>${b.fetchedCount}건</td>
                    <td>${b.stationCount}개소 / ${b.chargerCount}대</td>
                    <td><c:out value="${b.triggeredByName}"/></td>
                    <td><span class="badge ${b.status == 'SUCCESS' ? 'badge-ok' : 'badge-severe'}"><c:out value="${b.status}"/></span></td>
                    <td><c:out value="${b.message}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="common/footer.jsp" %>
