package com.library.management.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * After a correct username/password, checks that the login type chosen on the page
 * (Admin / Student) matches the role of the account stored in the database.
 */
@Component
public class RoleCheckSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        String selected = request.getParameter("loginRole"); // "admin" or "student"
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean matches = selected == null || ("admin".equals(selected) == isAdmin);
        if (!matches) {
            new SecurityContextLogoutHandler().logout(request, response, authentication);
            response.sendRedirect(request.getContextPath() + "/login?roleError=" + selected);
            return;
        }
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
