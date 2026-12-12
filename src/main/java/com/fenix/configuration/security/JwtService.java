package com.fenix.configuration.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    public static final long DURACION = 3600;
    private final SecretKey key;
    private final ConcurrentHashMap<String,Instant> revocados = new ConcurrentHashMap<>();

    public JwtService(@Value("${security.jwt.secret}") String secret) {
        key = secret.isBlank() ? Jwts.SIG.HS256.key().build() : Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    public String generar(String nombreUsuario) {
        Instant ahora = Instant.now();
        return Jwts.builder().subject(nombreUsuario).id(UUID.randomUUID().toString())
            .issuedAt(Date.from(ahora)).expiration(Date.from(ahora.plusSeconds(DURACION)))
            .signWith(key).compact();
    }

    public Claims verificar(String token) {
        var claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
        return revocados.containsKey(claims.getId()) ? null : claims;
    }

    public void revocar(String token) {
        var claims = verificar(token);
        if (claims != null) revocados.put(claims.getId(), claims.getExpiration().toInstant());
        Instant ahora = Instant.now();
        revocados.entrySet().removeIf(item -> !item.getValue().isAfter(ahora));
    }
}
