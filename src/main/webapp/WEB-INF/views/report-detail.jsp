<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div class="page-header">
    <div>
        <h1><c:out value="${report.title}"/></h1>
        <p>
            <span class="badge badge-info"><c:out value="${report.categoryLabel}"/></span>
            <span class="badge ${report.status == 'RESOLVED' ? 'badge-resolved' : (report.status == 'IN_PROGRESS' ? 'badge-progress' : 'badge-severe')}"><c:out value="${report.statusLabel}"/></span>
            &nbsp;·&nbsp; <c:out value="${report.regionName}"/> / <a href="/stations/${report.stationId}"><c:out value="${report.stationName}"/></a>
            &nbsp;·&nbsp; 작성자: <c:out value="${report.authorName}"/>
        </p>
    </div>
    <div style="display:flex; gap:8px;">
        <c:if test="${not empty sessionScope.loginUser and (sessionScope.loginUser.userId == report.userId or sessionScope.loginUser.admin)}">
            <a href="/reports/${report.reportId}/edit" class="btn btn-outline">수정</a>
            <form action="/reports/${report.reportId}/delete" method="post" style="margin:0;" onsubmit="return confirm('정말 이 제보를 삭제하시겠습니까?');">
                <button type="submit" class="btn btn-danger">삭제</button>
            </form>
        </c:if>
        <a href="/reports" class="btn btn-outline">목록으로</a>
    </div>
</div>

<section class="card">
    <div class="card-title"><span>📄 제보 상세 내용</span></div>
    <div style="white-space:pre-line; font-size:0.96rem; padding:6px 0 16px;">
        <c:out value="${report.content}"/>
    </div>
    <c:if test="${not empty report.adminReply}">
        <div class="alert alert-info" style="margin-top:12px;">
            <strong>🏛 관리자 처리 답변:</strong> <c:out value="${report.adminReply}"/>
        </div>
    </c:if>
</section>

<c:if test="${not empty sessionScope.loginUser and sessionScope.loginUser.admin}">
    <section class="card">
        <div class="card-title"><span>🔧 관리자 처리 상태 변경</span></div>
        <form action="/reports/${report.reportId}/status" method="post">
            <div class="form-grid">
                <div class="form-field">
                    <label>처리 상태</label>
                    <select name="status">
                        <option value="RECEIVED" ${report.status == 'RECEIVED' ? 'selected' : ''}>접수됨 (RECEIVED)</option>
                        <option value="IN_PROGRESS" ${report.status == 'IN_PROGRESS' ? 'selected' : ''}>확인·조치중 (IN_PROGRESS)</option>
                        <option value="RESOLVED" ${report.status == 'RESOLVED' ? 'selected' : ''}>처리완료 (RESOLVED)</option>
                    </select>
                </div>
                <div class="form-field" style="grid-column: span 2;">
                    <label>관리자 조치 답변</label>
                    <input type="text" name="adminReply" value="<c:out value='${report.adminReply}'/>" placeholder="현장 점검 결과나 유지보수 접수 내역을 입력해 주세요.">
                </div>
            </div>
            <button type="submit" class="btn btn-primary">처리 상태 저장</button>
        </form>
    </section>
</c:if>

<%@ include file="common/footer.jsp" %>
