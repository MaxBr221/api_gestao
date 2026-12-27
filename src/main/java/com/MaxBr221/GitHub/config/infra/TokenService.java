package com.MaxBr221.GitHub.config.infra;

import com.MaxBr221.GitHub.dtos.authDTO.DadosTokenJWT;
import com.MaxBr221.GitHub.model.Proprietario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
public class TokenService {
    @Value("${api.security.token.secret}")
    private String secret;

    public DadosTokenJWT createToken(Proprietario proprietario) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            Instant expiracao = getExpiration();
            Long tenantIdClaim = proprietario.getTenantId() != null
                    ? proprietario.getTenantId()
                    : proprietario.getId();

            var jwtBuilder = JWT.create()
                    .withIssuer("api-gestao")
                    .withSubject(proprietario.getLogin())
                    .withClaim("name", proprietario.getNome())
                    .withClaim("tenantId", tenantIdClaim)
                    .withExpiresAt(expiracao);

            if (proprietario.getId() != null) {
                jwtBuilder.withClaim("proprietarioId", proprietario.getId());
            }

            String token = jwtBuilder.sign(algorithm);
            return new DadosTokenJWT(token, expiracao.getEpochSecond());
        } catch (JWTCreationException e) {
            throw new RuntimeException("Erro ao gerar token", e);
        }
    }

    public DecodedJWT verifyToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer("api-gestao")
                    .build()
                    .verify(token);
        } catch (JWTVerificationException e) {
            log.warn("Falha na verificação do token JWT: {}", e.getMessage());
            return null;
        }
    }

    public String validateToken(String token) {
        DecodedJWT decodedJWT = verifyToken(token);
        return decodedJWT != null ? decodedJWT.getSubject() : null;
    }

    private Instant getExpiration() {
        return Instant.now().plus(12, ChronoUnit.HOURS);
    }

}
