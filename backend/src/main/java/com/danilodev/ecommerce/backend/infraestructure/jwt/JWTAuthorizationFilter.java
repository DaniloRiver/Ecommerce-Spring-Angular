package com.danilodev.ecommerce.backend.infraestructure.jwt;

import com.danilodev.ecommerce.backend.infraestructure.service.CustomUserDetailService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

import static com.danilodev.ecommerce.backend.infraestructure.jwt.Constants.*;

/**
 * Autentica la peticion si trae un token valido. Si no, continua como anonima y
 * las reglas de SecurityConfig deciden (401 en rutas protegidas).
 */
@Component
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    private final CustomUserDetailService customUserDetailService;
    private final JWTKey jwtKey;

    public JWTAuthorizationFilter(CustomUserDetailService customUserDetailService, JWTKey jwtKey) {
        this.customUserDetailService = customUserDetailService;
        this.jwtKey = jwtKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(HEADER_AUTHORIZATION);
        if (header != null && header.startsWith(TOKEN_BEARER_PREFIX)) {
            try {
                authenticate(header.substring(TOKEN_BEARER_PREFIX.length()));
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
                SecurityContextHolder.clearContext();
            }
        }
        filterChain.doFilter(request, response);
    }

    private void authenticate(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(jwtKey.get())
                .build()
                .parseClaimsJws(token)
                .getBody();
        UserDetails userDetails = customUserDetailService.loadUserByUsername(claims.getSubject());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities()));
    }
}
