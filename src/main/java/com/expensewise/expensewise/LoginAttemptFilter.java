
package com.expensewise.expensewise;

import java.io.IOException;
import java.util.Locale;

import org.springframework.web.filter.OncePerRequestFilter;

import com.expensewise.expensewise.service.LoginAttemptService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


public class LoginAttemptFilter extends OncePerRequestFilter {

    private final LoginAttemptService loginAttemptService;

    public LoginAttemptFilter(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod())
                && "/login".equals(request.getServletPath())) {

            String username = request.getParameter("username");

            if (username != null && !username.isBlank()) {

                String key = createKey(
                        username, request.getRemoteAddr());

                if (loginAttemptService.isBlocked(key)) {
                    response.sendRedirect(
                            request.getContextPath() + "/login?locked");
                    return;
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    public static String createKey(String username, String remoteAddress) {
        return username.trim().toLowerCase(Locale.ROOT)
                + "|" + remoteAddress;
    }
}
