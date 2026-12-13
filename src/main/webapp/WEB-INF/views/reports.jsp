<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1>충전소 불편 제보 게시판</h1>
        <p>고장·통신이상, 요금·결제 오류, 내연기관 주차 방해 등 현장 불편을 충전소와 연결해 제보하고 처리 상태를 추적합니다.</p>
    </div>
    <a href="/reports/new" class="btn btn-accent">＋ 불편 제보 작성</a>
</div>

<section class="card">
    <form action="/reports" method="get" class="filter-bar">
        <div class="filter-group">
            <label>읍·면·동</label>
            <select name="regionId">
                <option value="">전체</option>
                <c:forEach var="reg" items="${regions}">
                    <option value="${reg.regionId}" ${regionId == reg.regionId ? 'selected' : ''}><c:out value="${reg.regionName}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-group">
            <label>불편 유형</label>
            <select name="category">
                <option value="ALL">전체 유형</option>
                <option value="BROKEN" ${category == 'BROKEN' ? 'selected' : ''}>고장·통신이상</option>
                <option value="FEE" ${category == 'FEE' ? 'selected' : ''}>요금·결제 오류</option>
                <option value="PARKING" ${category == 'PARKING' ? 'selected' : ''}>주차 방해·점유</option>
                <option value="FACILITY" ${category == 'FACILITY' ? 'selected' : ''}>시설·진입 불편</option>
            </select>
        </div>
        <div class="filter-group">
            <label>처리 상태</label>
            <select name="status">
                <option value="ALL">전체 상태</option>
                <option value="RECEIVED" ${status == 'RECEIVED' ? 'selected' : ''}>접수됨</option>
                <option value="IN_PROGRESS" ${status == 'IN_PROGRESS' ? 'selected' : ''}>확인·조치중</option>
                <option value="RESOLVED" ${status == 'RESOLVED' ? 'selected' : ''}>처리완료</option>
            </select>
        </div>
        <div class="filter-group" style="flex:1; min-width:180px;">
            <label>제목 / 내용 / 충전소명</label>
            <input type="text" name="keyword" value="<c:out value='${keyword}'/>" placeholder="검색어 입력">
        </div>
        <div style="display:flex; gap:6px;">
            <button type="submit" class="btn btn-primary">조회</button>
            <a href="/reports" class="btn btn-outline">초기화</a>
        </div>
    </form>

    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>번호</th>
                <th>유형</th>
                <th>읍면동 / 충전소</th>
                <th>제보 제목</th>
                <th>작성자</th>
                <th>처리상태</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="rep" items="${reports}">
                <tr>
                    <td>#${rep.reportId}</td>
                    <td><span class="badge badge-info"><c:out value="${rep.categoryLabel}"/></span></td>
                    <td>
                        <span class="badge badge-muted"><c:out value="${rep.regionName}"/></span>
                        <a href="/stations/${rep.stationId}"><c:out value="${rep.stationName}"/></a>
                    </td>
                    <td>
                        <a href="/reports/${rep.reportId}" style="font-weight:700; color:#0f172a; text-decoration:none;">
                            <c:out value="${rep.title}"/>
                        </a>
                    </td>
                    <td><c:out value="${rep.authorName}"/></td>
                    <td>
                        <span class="badge ${rep.status == 'RESOLVED' ? 'badge-resolved' : (rep.status == 'IN_PROGRESS' ? 'badge-progress' : 'badge-severe')}">
                            <c:out value="${rep.statusLabel}"/>
                        </span>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty reports}">
                <tr><td colspan="6" style="text-align:center; padding:24px; color:#64748b;">조건에 맞는 제보가 없습니다.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</section>

<%@ include file="common/footer.jsp" %>
