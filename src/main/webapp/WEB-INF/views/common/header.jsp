<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SamcheokEV — 삼척 전기차 충전 인프라 진단·불편 제보 시스템</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<header class="topbar">
    <div class="topbar-inner">
        <a href="/" class="brand">⚡ SamcheokEV <span>삼척시 12개 읍·면·동</span></a>
        <nav class="nav">
            <a href="/" class="${activeMenu == 'home' ? 'active' : ''}">종합 현황</a>
            <a href="/stations" class="${activeMenu == 'stations' ? 'active' : ''}">충전소 검색</a>
            <a href="/diagnosis" class="${activeMenu == 'diagnosis' ? 'active' : ''}">지역별 진단</a>
            <a href="/reports" class="${activeMenu == 'reports' ? 'active' : ''}">불편 제보</a>
            <c:if test="${not empty sessionScope.loginUser and sessionScope.loginUser.admin}">
                <a href="/sync" class="${activeMenu == 'sync' ? 'active' : ''}">현황 동기화</a>
            </c:if>
        </nav>
        <div class="user-box">
            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <span class="user-pill">
                        <c:out value="${sessionScope.loginUser.fullName}"/>
                        (<c:out value="${sessionScope.loginUser.role}"/>)
                    </span>
                    <form action="/auth/logout" method="post" style="margin:0;">
                        <button type="submit" class="btn btn-sm btn-outline">로그아웃</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="/auth/login" class="btn btn-sm btn-outline">로그인</a>
                    <a href="/auth/register" class="btn btn-sm btn-accent">회원가입</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>
<main class="container">
    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>
    <c:if test="${not empty param.error}">
        <div class="alert alert-error"><c:out value="${param.error}"/></div>
    </c:if>
