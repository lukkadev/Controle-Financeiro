package com.financas.controle.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtServico {

    private final SecretKey chave;
    private final long validadeEmMs;

    public JwtServico(
            @Value("${aplicacao.jwt.segredo}") String segredo,
            @Value("${aplicacao.jwt.validade-ms}") long validadeEmMs) {
        this.chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.validadeEmMs = validadeEmMs;
    }

    public String gerarToken(String email, Long usuarioId) {
        Date agora = new Date();
        Date expiracao = new Date(agora.getTime() + validadeEmMs);
        return Jwts.builder()
                .subject(email)
                .claim("usuarioId", usuarioId)
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chave)
                .compact();
    }

    public String extrairEmail(String token) {
        return extrairClaim(token, Claims::getSubject);
    }

    public Long extrairUsuarioId(String token) {
        return extrairClaim(token, claims -> claims.get("usuarioId", Long.class));
    }

    public boolean tokenValido(String token, String email) {
        final String emailToken = extrairEmail(token);
        return emailToken.equals(email) && !tokenExpirado(token);
    }

    private boolean tokenExpirado(String token) {
        return extrairClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extrairClaim(String token, Function<Claims, T> resolvedor) {
        Claims claims = Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolvedor.apply(claims);
    }
}
