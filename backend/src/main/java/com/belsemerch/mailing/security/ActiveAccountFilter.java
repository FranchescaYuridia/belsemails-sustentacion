package com.belsemerch.mailing.security;

import com.belsemerch.mailing.persistence.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * El pase firmado puede seguir siendo válido unos minutos. Esta revisión
 * usa la cuenta real: si está desactivada, el acceso se corta, y si Sistemas
 * cambió el rol o los permisos, la petición usa los valores actuales.
 */
public class ActiveAccountFilter extends OncePerRequestFilter {
    private final UserRepository userRepository;

    public ActiveAccountFilter(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            String email = jwtAuthentication.getToken().getSubject();
            var user = email == null ? null : userRepository.findByEmail(email).orElse(null);
            if (user == null || !user.isActive() || user.getRole() == null) {
                SecurityContextHolder.clearContext();
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            List<GrantedAuthority> authorities = new ArrayList<>();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getRoleName()));
            user.getRole().getPermissions().forEach(permission ->
                    authorities.add(new SimpleGrantedAuthority(permission.getPermissionName().name()))
            );
            SecurityContextHolder.getContext().setAuthentication(
                    new JwtAuthenticationToken(jwtAuthentication.getToken(), authorities)
            );
        }
        filterChain.doFilter(request, response);
    }
}
