<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>공공 API 현황 동기화 및 상태 이력 관리 (관리자)</h1>
        <p>환경부 전기자동차 충전소 정보 Open API(<code>getChargerInfo</code>)를 호출해 충전소·충전기를 UPSERT하고, 시점별 충전기 상태를 이력으로 적재합니다.</p>
    </div>
</div>

<section class="card">
    <div class="card-title">
        <span>⚡ 현황 동기화 실행</span>
        <span class="badge ${liveApiConfigured ? 'badge-ok' : 'badge-deficit'}">
            ${liveApiConfigured ? 'LIVE API 키 설정됨 (실시간 호출 가능)' : 'API 키 미설정 — 공식 스펙 샘플 피드(32대) 모드'}
        </span>
    </div>
    <p style="color:#475569; margin-top:0; font-size:0.92rem;">
        <code>application.properties</code>의 <code>ev.api.service-key</code>에 공공데이터포털 인증키를 입력하면 실시간 환경부 API(<code>zcode=51, zscode=51230</code>)를 호출하며, 키가 비어 있으면 동일한 공식 JSON 구조의 삼척시 샘플 피드로 동기화 및 상태 이력 누적을 수행합니다.
    </p>
    <div style="display:flex; gap:10px; flex-wrap:wrap;">
        <form action="/sync/run" method="post" style="margin:0;">
            <input type="hidden" name="forceSample" value="false">
            <button type="submit" class="btn btn-primary">🔄 지금 현황 동기화 실행 (${liveApiConfigured ? 'LIVE API' : '공식 스펙 샘플'})</button>
        </form>
        <c:if test="${liveApiConfigured}">
            <form action="/sync/run" method="post" style="margin:0;">
                <input type="hidden" name="forceSample" value="true">
                <button type="submit" class="btn btn-outline">샘플 피드로 테스트 동기화</button>
            </form>
        </c:if>
    </div>
</section>

<section class="card">
    <div class="card-title"><span>📋 동기화 배치 실행 이력</span></div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr><th>배치 #</th><th>모드</th><th>수집 건수</th><th>충전소</th><th>충전기(스냅샷)</th><th>실행자</th><th>상태</th><th>메시지</th></tr>
            </thead>
            <tbody>
            <c:forEach var="b" items="${batches}">
                <tr>
                    <td>#${b.batchId}</td>
                    <td><span class="badge badge-info"><c:out value="${b.syncMode}"/></span></td>
                    <td>${b.fetchedCount}건</td>
                    <td>${b.stationCount}개소</td>
                    <td>${b.chargerCount}대</td>
                    <td><c:out value="${b.triggeredByName}"/></td>
                    <td><span class="badge ${b.status == 'SUCCESS' ? 'badge-ok' : 'badge-severe'}"><c:out value="${b.status}"/></span></td>
                    <td><c:out value="${b.message}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<section class="card">
    <div class="card-title"><span>🕒 최근 적재된 충전기 상태 스냅샷 (최근 25건)</span></div>
    <div class="table-wrap">
        <table>
            <thead>
            <tr><th>이력 #</th><th>배치 #</th><th>충전소</th><th>충전기</th><th>상태</th><th>기록 시각</th></tr>
            </thead>
            <tbody>
            <c:forEach var="h" items="${recentHistories}">
                <tr>
                    <td>#${h.historyId}</td>
                    <td>#${h.batchId}</td>
                    <td><c:out value="${h.statNm}"/></td>
                    <td>#<c:out value="${h.chgerId}"/></td>
                    <td><span class="badge badge-stat-${h.statCode}"><c:out value="${h.statLabel}"/></span></td>
                    <td style="font-size:0.82rem; color:#64748b;">${h.recordedAt}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="common/footer.jsp" %>
