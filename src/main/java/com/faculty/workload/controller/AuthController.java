package com.faculty.workload.controller;

import com.faculty.workload.config.AuthInterceptor;
import com.faculty.workload.dto.LoginForm;
import com.faculty.workload.model.AdminUser;
import com.faculty.workload.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Spring MVC controller managing lightweight institutional admin login and session logout
 * matching Stitch screen {@code 01-login}.
 */
@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Renders the Sign In console screen or redirects already-authenticated admins to the Dashboard.
     *
     * @param loggedOut    optional logout confirmation flag
     * @param authRequired optional session-required flag
     * @param request      HTTP servlet request
     * @param model        Spring MVC view model
     * @return view {@code auth/login} or redirect to {@code /dashboard}
     */
    @GetMapping("/login")
    public String showLogin(
            @RequestParam(value = "loggedOut", required = false) Boolean loggedOut,
            @RequestParam(value = "authRequired", required = false) Boolean authRequired,
            HttpServletRequest request,
            Model model) {
        HttpSession existing = request.getSession(false);
        if (existing != null && existing.getAttribute(AuthInterceptor.SESSION_ADMIN_USERNAME) != null) {
            return "redirect:/dashboard";
        }
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        if (Boolean.TRUE.equals(loggedOut)) {
            model.addAttribute("authNotice", "You have been signed out cleanly.");
        } else if (Boolean.TRUE.equals(authRequired)) {
            model.addAttribute("authNotice", "Please sign in with administrator credentials to continue.");
        }
        return "auth/login";
    }

    /**
     * Authenticates administrator credentials using BCrypt verification and establishes a fresh session.
     *
     * @param form          login form payload
     * @param bindingResult Jakarta Bean Validation state
     * @param request       HTTP servlet request
     * @param redirectAttrs PRG flash attributes
     * @param model         Spring MVC view model
     * @return redirect to original target or {@code /dashboard}, or re-rendered {@code auth/login}
     */
    @PostMapping("/login")
    public String login(
            @Valid @ModelAttribute("loginForm") LoginForm form,
            BindingResult bindingResult,
            HttpServletRequest request,
            RedirectAttributes redirectAttrs,
            Model model) {
        if (bindingResult.hasErrors()) {
            form.setPassword(null);
            return "auth/login";
        }

        Optional<AdminUser> authenticated = authService.authenticate(form.getUsername(), form.getPassword());
        form.setPassword(null);
        if (authenticated.isEmpty()) {
            model.addAttribute("loginError", "Invalid username or password, or account inactive.");
            return "auth/login";
        }

        String redirectTarget = null;
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            Object candidate = oldSession.getAttribute(AuthInterceptor.SESSION_REDIRECT_TARGET);
            if (candidate instanceof String target && AuthInterceptor.isSafeRedirectTarget(target)) {
                redirectTarget = target;
            }
            oldSession.invalidate();
        }

        AdminUser admin = authenticated.get();
        HttpSession newSession = request.getSession(true);
        newSession.setAttribute(AuthInterceptor.SESSION_ADMIN_USERNAME, admin.getUsername());
        newSession.setAttribute(AuthInterceptor.SESSION_ADMIN_NAME, admin.getFullName());
        newSession.setAttribute(AuthInterceptor.SESSION_ADMIN_ROLE, admin.getRole());
        newSession.setAttribute(AuthInterceptor.SESSION_ADMIN_INITIALS, admin.getInitials());

        redirectAttrs.addFlashAttribute("successMessage", "Welcome back, " + admin.getFullName() + ".");
        return "redirect:" + (redirectTarget != null ? redirectTarget : "/dashboard");
    }

    /**
     * Invalidates the active admin session cleanly and redirects to the Sign In screen.
     *
     * @param request HTTP servlet request
     * @return PRG redirect to {@code /login?loggedOut=true}
     */
    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?loggedOut=true";
    }
}
