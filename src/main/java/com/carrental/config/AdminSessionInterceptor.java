package com.carrental.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminSessionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUri = request.getRequestURI();
        if (requestUri.startsWith("/admin/login") || requestUri.startsWith("/css/") || requestUri.startsWith("/js/")
                || requestUri.startsWith("/images/") || requestUri.startsWith("/webjars/") || requestUri.startsWith("/favicon")) {
            return true;
        }

        Object adminLoggedIn = request.getSession().getAttribute("ADMIN_LOGGED_IN");
        if (adminLoggedIn instanceof Boolean && (Boolean) adminLoggedIn) {
            return true;
        }

        response.sendRedirect("/admin/login");
        return false;
    }
}