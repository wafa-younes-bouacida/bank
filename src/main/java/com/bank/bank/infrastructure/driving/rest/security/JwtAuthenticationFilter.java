package com.bank.bank.infrastructure.driving.rest.security;

import com.bank.bank.domain.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;
    private final ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService, ObjectMapper objectMapper) {
        this.jwtTokenService = jwtTokenService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return "/swagger-ui.html".equals(path)
                || path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs/")
                || "/v3/api-docs".equals(path);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        String token;

        if (authHeader != null && !authHeader.isBlank()) {
            if (!authHeader.startsWith("Bearer ")) {
                rejectRequest(request, response);
                return;
            }
            token = authHeader.substring(7);
        } else if (isActionsPage(request)) {
            token = findActionsPageCookie(request);
            if (token == null) {
                filterChain.doFilter(request, response);
                return;
            }
        } else {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Map<String, Object> claims = jwtTokenService.parseClaims(token);
            String login = (String) claims.get("sub");
            String clientId = (String) claims.get("clientId");

            if (login == null || login.isBlank() || clientId == null || clientId.isBlank()) {
                SecurityContextHolder.clearContext();
                rejectRequest(request, response);
                return;
            }

            Principal principal = new Principal(login, clientId);
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(principal, null, List.of());
            SecurityContextHolder.getContext().setAuthentication(authToken);
        } catch (JwtException | IllegalArgumentException | ClassCastException e) {
            SecurityContextHolder.clearContext();
            rejectRequest(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isActionsPage(HttpServletRequest request) {
        return (request.getContextPath() + "/actions").equals(request.getRequestURI());
    }

    private String findActionsPageCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if ("actions_jwt".equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    private void rejectRequest(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {
        if (isActionsPage(request)) {
            response.addHeader(
                    "Set-Cookie",
                    ResponseCookie.from("actions_jwt", "")
                            .httpOnly(true)
                            .secure(request.isSecure())
                            .sameSite("Lax")
                            .path("/actions")
                            .maxAge(0)
                            .build()
                            .toString()
            );
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(
                response.getOutputStream(),
                new ErrorResponse(401, "Unauthorized", "Token invalide ou expiré", LocalDateTime.now())
        );
    }
}
