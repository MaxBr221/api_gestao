package com.MaxBr221.GitHub.config.infra;

import com.MaxBr221.GitHub.model.Proprietario;
import com.MaxBr221.GitHub.repository.ProprietarioRepository;
import com.MaxBr221.GitHub.tenant.TenantContext;
import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class SecurityFilter extends OncePerRequestFilter {
    private final TokenService tokenService;
    private final ProprietarioRepository proprietarioRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        try {
            if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
                filterChain.doFilter(request, response);
                return;
            }

            String path = request.getRequestURI();

            if ("/auth".equals(path) || path.startsWith("/auth/")) {
                filterChain.doFilter(request, response);
                return;
            }

            String token = recoverToken(request);

            if (token != null) {
                DecodedJWT decodedJWT = tokenService.verifyToken(token);

                if (decodedJWT != null) {
                    String login = decodedJWT.getSubject();
                    Long proprietarioId = decodedJWT.getClaim("proprietarioId").asLong();
                    Long tenantIdClaim = decodedJWT.getClaim("tenantId").asLong();

                    if (login == null || (proprietarioId == null && tenantIdClaim == null)) {
                        log.warn("Token JWT sem subject ou identificação de tenant em {} {}", request.getMethod(), path);
                        response.sendError(
                                HttpServletResponse.SC_UNAUTHORIZED,
                                "Token sem tenantId"
                        );
                        return;
                    }

                    Proprietario proprietario = resolveProprietario(login, proprietarioId, tenantIdClaim)
                            .orElse(null);

                    if (proprietario != null && proprietario.isEnabled()) {
                        TenantContext.setTenantId(proprietario.getId());

                        var auth = new UsernamePasswordAuthenticationToken(
                                proprietario,
                                null,
                                proprietario.getAuthorities()
                        );

                        SecurityContextHolder.getContext().setAuthentication(auth);
                    } else {
                        log.warn(
                                "Proprietário não encontrado ou inativo para token válido (login='{}', proprietarioId={}, tenantId={}) em {} {}",
                                login,
                                proprietarioId,
                                tenantIdClaim,
                                request.getMethod(),
                                path
                        );
                    }
                } else {
                    log.warn("Token JWT inválido ou expirado em {} {}", request.getMethod(), path);
                }
            }

            filterChain.doFilter(request, response);

        } finally {
            TenantContext.clear();
        }
    }

    private Optional<Proprietario> resolveProprietario(String login, Long proprietarioId, Long tenantIdClaim) {
        if (proprietarioId != null) {
            return proprietarioRepository.findByIdAndLogin(proprietarioId, login)
                    .filter(p -> tenantIdClaim == null
                            || p.getTenantId() == null
                            || tenantIdClaim.equals(p.getTenantId())
                            || tenantIdClaim.equals(p.getId()));
        }

        if (tenantIdClaim != null) {
            return proprietarioRepository.findByLoginAndTenantId(login, tenantIdClaim)
                    .or(() -> proprietarioRepository.findByIdAndLogin(tenantIdClaim, login));
        }

        return Optional.empty();
    }

    private String recoverToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null) {
            authHeader = request.getHeader("authorization");
        }

        if (authHeader == null || !authHeader.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return null;
        }

        String token = authHeader.substring(7).trim();
        return token.isEmpty() ? null : token;
    }

}
