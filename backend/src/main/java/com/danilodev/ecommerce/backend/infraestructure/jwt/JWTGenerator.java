package com.danilodev.ecommerce.backend.infraestructure.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.Date;

import static com.danilodev.ecommerce.backend.infraestructure.jwt.Constants.*;

@Service
public class JWTGenerator {
    private final JWTKey jwtKey;

    public JWTGenerator(JWTKey jwtKey) {
        this.jwtKey = jwtKey;
    }

    public String getToken(Authentication authentication) {
        long now = System.currentTimeMillis();
        String token = Jwts
                .builder()
                .setId("ecommerce")
                .setSubject(authentication.getName())
                .claim("authorities", authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority).toList())
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + TOKEN_EXPIRATION_TIME))
                .signWith(jwtKey.get(), SignatureAlgorithm.HS512)
                .compact();
        return TOKEN_BEARER_PREFIX + token;
    }
}
