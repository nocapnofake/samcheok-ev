package com.samcheok.ev.config;

import com.samcheok.ev.domain.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        User loginUser = session != null ? (User) session.getAttribute("loginUser") : null;
        String uri = request.getRequestURI();

        if (loginUser == null) {
            String msg = URLEncoder.encode("로그인이 필요한 기능입니다.", StandardCharsets.UTF_8);
            response.sendRedirect("/auth/login?error=" + msg);
            return false;
        }

        boolean adminOnly = uri.startsWith("/sync")
                || uri.startsWith("/stations/new")
                || uri.startsWith("/stations/create")
                || uri.contains("/chargers/add")
                || (uri.startsWith("/reports/") && uri.endsWith("/status"));

        if (adminOnly && !loginUser.isAdmin()) {
            String msg = URLEncoder.encode("관리자 권한이 필요한 기능입니다.", StandardCharsets.UTF_8);
            response.sendRedirect("/?error=" + msg);
            return false;
        }

        return true;
    }
}
