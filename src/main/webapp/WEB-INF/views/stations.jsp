<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>충전소 목록 및 복합 검색</h1>
        <p>읍·면·동, 운영기관, 급속·완속 여부, 이용 제한 여부 4가지 조건으로 삼척시 충전소를 검색하고 상세 화면에서 바로 지도로 위치를 확인합니다.</p>
    </div>
    <c:if test="${not empty sessionScope.loginUser and sessionScope.loginUser.admin}">
        <a href="/stations/new" class="btn btn-primary">＋ 충전소 수동 등록</a>
    </c:if>
</div>

<section class="card">
    <form action="/stations" method="get" class="filter-bar">
        <div class="filter-group">
            <label>읍·면·동</label>
            <select name="regionId">
                <option value="">전체 읍면동</option>
                <c:forEach var="reg" items="${regions}">
                    <option value="${reg.regionId}" ${regionId == reg.regionId ? 'selected' : ''}>
                        <c:out value="${reg.regionName}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-group">
            <label>운영기관</label>
            <select name="busiNm">
                <option value="ALL">전체 기관</option>
                <c:forEach var="op" items="${operators}">
                    <option value="${op}" ${busiNm == op ? 'selected' : ''}><c:out value="${op}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-group">
            <label>충전 속도</label>
            <select name="speedType">
                <option value="ALL">급속 + 완속</option>
                <option value="FAST" ${speedType == 'FAST' ? 'selected' : ''}>급속 보유</option>
                <option value="SLOW" ${speedType == 'SLOW' ? 'selected' : ''}>완속 보유</option>
            </select>
        </div>
        <div class="filter-group">
            <label>이용 제한 여부</label>
            <select name="limitYn">
                <option value="ALL">전체</option>
                <option value="N" ${limitYn == 'N' ? 'selected' : ''}>외부 개방 (제한없음)</option>
                <option value="Y" ${limitYn == 'Y' ? 'selected' : ''}>이용 제한 있음</option>
            </select>
        </div>
        <div class="filter-group" style="flex:1; min-width:180px;">
            <label>충전소명 / 주소 검색</label>
            <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="예: 삼척시청, 해수욕장, ME5123...">
        </div>
        <div style="display:flex; gap:6px;">
            <button type="submit" class="btn btn-primary">검색</button>
            <a href="/stations" class="btn btn-outline">초기화</a>
        </div>
    </form>

    <div style="margin-bottom:10px; color:#475569; font-size:0.9rem;">
        검색 결과: <strong>${stations.size()}개소</strong>
    </div>

    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>읍면동</th>
                <th>충전소명 (ID)</th>
                <th>운영기관</th>
                <th>급속 / 완속</th>
                <th>실시간 상태</th>
                <th>이용 제한</th>
                <th>상세</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="s" items="${stations}">
                <tr>
                    <td><span class="badge badge-muted"><c:out value="${s.regionName}"/></span></td>
                    <td>
                        <strong><a href="/stations/${s.stationId}" style="color:#0f172a; text-decoration:none;"><c:out value="${s.statNm}"/></a></strong>
                        <div style="font-size:0.8rem; color:#64748b;"><c:out value="${s.statId}"/> · <c:out value="${s.addr}"/></div>
                    </td>
                    <td><c:out value="${s.busiNm}"/></td>
                    <td>
                        <span class="badge badge-fast">급속 ${s.fastChargers}</span>
                        <span class="badge badge-slow">완속 ${s.slowChargers}</span>
                    </td>
                    <td>
                        <span class="badge badge-ok">대기 ${s.availableChargers}</span>
                        <c:if test="${s.brokenChargers > 0}">
                            <span class="badge badge-severe">이상 ${s.brokenChargers}</span>
                        </c:if>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${s.limitYn == 'Y'}">
                                <span class="badge badge-limit">제한있음</span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge badge-ok">개방</span>
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td><a href="/stations/${s.stationId}" class="btn btn-sm btn-primary">상세·지도</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty stations}">
                <tr><td colspan="7" style="text-align:center; padding:28px; color:#64748b;">조건에 맞는 충전소가 없습니다.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="common/footer.jsp" %>
