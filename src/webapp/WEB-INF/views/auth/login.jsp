<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="fwms" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="en" data-theme="light" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign In &mdash; Faculty Workload</title>
    <script>
        (function () {
            try {
                var saved = localStorage.getItem('fwms-theme');
                var prefersDark = window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches;
                var theme = (saved === 'dark' || saved === 'light') ? saved : (prefersDark ? 'dark' : 'light');
                document.documentElement.setAttribute('data-theme', theme);
                document.documentElement.setAttribute('data-bs-theme', theme);
            } catch (e) {}
        })();
    </script>
    <link rel="stylesheet" href="${ctx}/assets/vendor/bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="${ctx}/assets/css/theme.css">
</head>
<body>
<a href="#login-form-main" class="skip-link">Skip to sign-in form</a>

<div class="min-vh-100 d-flex flex-column justify-content-between p-4" style="background-color: var(--color-bg);">
    <div class="d-flex align-items-center justify-content-between">
        <div class="d-flex align-items-center gap-2">
            <span class="fwms-brand-mark" style="background-color: var(--color-primary);">
                <fwms:icon name="crest" size="18" />
            </span>
            <span class="fw-bold">Faculty Workload</span>
        </div>

        <button type="button"
                class="fwms-theme-toggle"
                data-theme-toggle
                aria-pressed="false"
                aria-label="Switch to dark mode">
            <span data-theme-icon="sun"><fwms:icon name="sun" size="15" /></span>
            <span data-theme-icon="moon" class="d-none"><fwms:icon name="moon" size="15" /></span>
            <span class="fwms-theme-track" aria-hidden="true"><span class="fwms-theme-thumb"></span></span>
            <span data-theme-label>Light</span>
        </button>
    </div>

    <main id="login-form-main" class="w-100 my-auto">
        <div class="fwms-card fwms-auth-card">
            <h1 class="h4 fw-bold mb-1">Sign in</h1>
            <p class="text-muted small mb-4">Faculty Workload Management System</p>

            <c:if test="${not empty loginError}">
                <div class="fwms-error-summary mb-3" role="alert" tabindex="-1" data-error-summary>
                    <div class="d-flex align-items-start gap-2 small">
                        <fwms:icon name="alert-circle" size="17" cssClass="mt-1 flex-shrink-0" />
                        <span><c:out value="${loginError}" /></span>
                    </div>
                </div>
            </c:if>

            <c:if test="${not empty authNotice}">
                <div class="alert d-flex align-items-center gap-2 small mb-3"
                     style="background-color: var(--status-under-bg); border-color: var(--status-under-border); color: var(--status-under-text);"
                     role="status">
                    <fwms:icon name="info" size="16" cssClass="flex-shrink-0" />
                    <span><c:out value="${authNotice}" /></span>
                </div>
            </c:if>

            <form:form modelAttribute="loginForm"
                       method="post"
                       action="${ctx}/login"
                       data-prevent-double-submit="true">
                <div class="mb-3">
                    <label for="username" class="form-label">Username</label>
                    <div class="fwms-input-icon-wrap">
                        <span class="fwms-input-leading-icon"><fwms:icon name="user" size="16" /></span>
                        <form:input path="username"
                                    id="username"
                                    cssClass="form-control"
                                    cssErrorClass="form-control is-invalid"
                                    autocomplete="username"
                                    placeholder="admin"
                                    required="required" />
                    </div>
                    <form:errors path="username" element="div" cssClass="invalid-feedback d-block" />
                </div>

                <div class="mb-4">
                    <label for="password" class="form-label">Password</label>
                    <div class="fwms-input-icon-wrap">
                        <span class="fwms-input-leading-icon"><fwms:icon name="lock" size="16" /></span>
                        <form:password path="password"
                                       id="password"
                                       cssClass="form-control"
                                       cssErrorClass="form-control is-invalid"
                                       style="padding-right: 42px;"
                                       autocomplete="current-password"
                                       placeholder="Enter password"
                                       required="required" />
                        <button type="button"
                                class="fwms-password-toggle"
                                data-password-toggle="true"
                                data-target-input="password"
                                aria-pressed="false"
                                aria-label="Show password">
                            <span data-eye-icon="show"><fwms:icon name="eye" size="16" /></span>
                            <span data-eye-icon="hide" class="d-none"><fwms:icon name="eye-off" size="16" /></span>
                        </button>
                    </div>
                    <form:errors path="password" element="div" cssClass="invalid-feedback d-block" />
                </div>

                <button type="submit" class="btn btn-fwms-primary w-100 py-2" data-loading-text="Signing in...">
                    <span>Sign In</span>
                </button>
            </form:form>

            <div class="mt-3 text-center small text-muted">
                Default login: <span class="font-mono-num fw-semibold">admin</span> / <span class="font-mono-num fw-semibold">Admin@2026</span>
            </div>
        </div>
    </main>

    <div></div>
</div>

<script src="${ctx}/assets/vendor/bootstrap/js/bootstrap.bundle.min.js"></script>
<script src="${ctx}/assets/js/app.js"></script>
</body>
</html>
