package com.faculty.workload.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Lightweight session-based authentication interceptor protecting all administrative
 * MVC routes while leaving {@code /login}, {@code /logout}, {@code /assets/**}, and error views accessible.
 */
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_ADMIN_USERNAME = "loggedInAdminUsername";
    public static final String SESSION_ADMIN_NAME = "loggedInAdminName";
    public static final String SESSION_ADMIN_ROLE = "loggedInAdminRole";
    public static final String SESSION_ADMIN_INITIALS = "loggedInAdminInitials";
    public static final String SESSION_REDIRECT_TARGET = "redirectAfterLogin";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SESSION_ADMIN_USERNAME) != null) {
            return true;
        }

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String relativePath = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;

        if ("GET".equalsIgnoreCase(request.getMethod()) && isSafeRedirectTarget(relativePath)) {
            String query = request.getQueryString();
            String fullTarget = (query != null && !query.isBlank())
                    ? relativePath + "?" + query
                    : relativePath;
            request.getSession(true).setAttribute(SESSION_REDIRECT_TARGET, fullTarget);
        }

        response.sendRedirect(contextPath + "/login?authRequired=true");
        return false;
    }

    /**
     * Validates that a post-login target stays strictly relative to the application context.
     *
     * @param relativePath context-stripped request path
     * @return {@code true} if safe to store and redirect to after sign-in
     */
    public static boolean isSafeRedirectTarget(String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) {
            return false;
        }
        if (!relativePath.startsWith("/") || relativePath.startsWith("//") || relativePath.contains("\\")) {
            return false;
        }
        if (relativePath.contains("\r") || relativePath.contains("\n")) {
            return false;
        }
        return !relativePath.startsWith("/login")
                && !relativePath.startsWith("/logout")
                && !relativePath.startsWith("/assets/")
                && !relativePath.startsWith("/error");
    }
}
