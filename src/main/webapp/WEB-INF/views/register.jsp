<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div style="max-width:480px; margin:24px auto;">
    <section class="card">
        <div class="card-title"><span>📝 회원가입</span></div>
        <form action="/auth/register" method="post">
            <div class="form-field" style="margin-bottom:12px;">
                <label>아이디 (3자 이상) *</label>
                <input type="text" name="username" required minlength="3">
            </div>
            <div class="form-field" style="margin-bottom:12px;">
                <label>비밀번호 (4자 이상, BCrypt 암호화 저장) *</label>
                <input type="password" name="password" required minlength="4">
            </div>
            <div class="form-field" style="margin-bottom:12px;">
                <label>이름 *</label>
                <input type="text" name="fullName" required>
            </div>
            <div class="form-field" style="margin-bottom:16px;">
                <label>소속 / 구분</label>
                <input type="text" name="teamPart" placeholder="예: 삼척시민 / 강원대 학생">
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;">가입하기</button>
        </form>
    </section>
</div>

<%@ include file="common/footer.jsp" %>
