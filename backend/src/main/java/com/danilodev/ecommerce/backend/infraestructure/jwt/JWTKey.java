package com.danilodev.ecommerce.backend.infraestructure.jwt;

import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;

@Component
public class JWTKey {
    private final Key key;

    public JWTKey(@Value("${app.jwt.secret}") String secret) {
        if (secret.isBlank()) {
            throw new IllegalStateException(
                    "Falta app.jwt.secret (ver application-local.properties.example)");
        }
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret.trim()));
    }

    public Key get() {
        return key;
    }
}
