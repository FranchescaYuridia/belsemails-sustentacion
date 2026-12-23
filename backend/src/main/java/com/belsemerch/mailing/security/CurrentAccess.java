package com.belsemerch.mailing.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Lectura de la sesión actual. Sin sesión (pruebas) no restringe la cartera. */
public final class CurrentAccess {
    private CurrentAccess() {
    }

    public static boolean has(String authority) {
        Authentication authentication = authentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(granted -> authority.equals(granted.getAuthority()));
    }

    /** Sistemas y Marketing consultan todos los clientes. El asesor, solo su cartera. */
    public static boolean managesAllClients() {
        Authentication authentication = authentication();
        if (authentication == null) {
            return true;
        }
        return has("CLIENT_READ");
    }

    public static String email() {
        Authentication authentication = authentication();
        return authentication == null ? null : authentication.getName();
    }

    private static Authentication authentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
