<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="common/header.jsp" %>

<div style="max-width:460px; margin:24px auto;">
    <section class="card">
        <div class="card-title"><span>🔐 로그인 (SamcheokEV)</span></div>
        <form action="/auth/login" method="post">
            <div class="form-field" style="margin-bottom:12px;">
                <label>아이디</label>
                <input type="text" name="username" required placeholder="아이디 입력">
            </div>
            <div class="form-field" style="margin-bottom:16px;">
                <label>비밀번호</label>
                <input type="password" name="password" required placeholder="비밀번호 입력">
            </div>
            <button type="submit" class="btn btn-primary" style="width:100%;">로그인</button>
        </form>

        <div class="alert alert-info" style="margin-top:18px; font-weight:500; font-size:0.86rem;">
            <strong>4인 팀 시연용 계정 안내</strong><br>
            • 관리자 (동기화·제보 처리): <code>admin / admin1234</code><br>
            • 일반 회원 (불편 제보 CRUD): <code>member1 / user1234</code> (또는 <code>member2</code>, <code>member3</code>)
        </div>
    </section>
</div>

<%@ include file="common/footer.jsp" %>
