package com.bank.bank.infrastructure.driving.rest.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

public class SecurityUtile {

    public static String extractId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null
                || !auth.isAuthenticated()
                || auth instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentification requise"
            );
        }

        Object principal = auth.getPrincipal();

        if (principal instanceof Principal p) {
            return p.id();
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès interdit");
    }
}
