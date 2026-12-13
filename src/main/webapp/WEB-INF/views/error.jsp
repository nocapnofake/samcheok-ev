<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<section class="card" style="max-width:640px; margin:32px auto; text-align:center;">
    <h2 style="color:#dc2626; margin-top:0;"><c:out value="${not empty errorTitle ? errorTitle : '요청을 처리할 수 없습니다'}"/></h2>
    <p style="color:#475569;"><c:out value="${not empty errorMessage ? errorMessage : '잠시 후 다시 시도해 주세요.'}"/></p>
    <div style="margin-top:20px;">
        <a href="/" class="btn btn-primary">메인 대시보드로 이동</a>
    </div>
</section>

<%@ include file="common/footer.jsp" %>
