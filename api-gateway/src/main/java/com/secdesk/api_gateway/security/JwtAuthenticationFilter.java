package com.secdesk.api_gateway.security;

import java.nio.charset.StandardCharsets;
import java.util.Set;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String HEADER_ID = "X-User-Id";
    private static final String HEADER_ROLE = "X-User-Role";
    private static final Set<String> ROLES_VALIDES = Set.of("UTILISATEUR", "RESPONSABLE", "ADMIN");
    private static final int TAILLE_MAX_TOKEN = 4096;

    private record Identite(long id, String role) {
    }

    private final SecretKey key;

    public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    // Ce filtre doit passer avant tout le reste (routage, load balancer...)
    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // 1. Chemins suspects : refusés d'avance
        if (cheminSuspect(request.getURI().getRawPath())) {
            return refuser(exchange, HttpStatus.BAD_REQUEST, "Chemin de requête invalide");
        }
        String chemin = request.getURI().getPath().toLowerCase();

        // 2. Endpoints internes : réservés aux appels entre services (Feign)
        if (chemin.equals("/auth/internal") || chemin.startsWith("/auth/internal/")) {
            return refuser(exchange, HttpStatus.FORBIDDEN, "Accès interdit");
        }

        // 3. Préflight CORS et routes publiques : pas de token, mais jamais d'identité venant du client
        if (HttpMethod.OPTIONS.equals(request.getMethod()) || estPublique(request.getMethod(), chemin)) {
            return chain.filter(sansIdentite(exchange));
        }

        // 4. Un token Bearer est obligatoire
        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return refuser(exchange, HttpStatus.UNAUTHORIZED, "Authentification requise");
        }
        String token = authorization.substring(7).trim();
        if (token.isEmpty() || token.length() > TAILLE_MAX_TOKEN) {
            return refuser(exchange, HttpStatus.UNAUTHORIZED, "Token invalide ou expiré");
        }

        // 5. Signature, expiration, contenu
        Identite identite = verifier(token);
        if (identite == null) {
            return refuser(exchange, HttpStatus.UNAUTHORIZED, "Token invalide ou expiré");
        }

        // 6. Les en-têtes du client sont supprimés puis recréés à partir du token vérifié
        ServerHttpRequest requeteAvecIdentite = request.mutate()
                .headers(h -> {
                    h.remove(HEADER_ID);
                    h.remove(HEADER_ROLE);
                    h.set(HEADER_ID, String.valueOf(identite.id()));
                    h.set(HEADER_ROLE, identite.role());
                })
                .build();
        return chain.filter(exchange.mutate().request(requeteAvecIdentite).build());
    }

    private Identite verifier(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
            String role = claims.get("role", String.class);
            long id = Long.parseLong(claims.getSubject());
            if (role == null || !ROLES_VALIDES.contains(role) || id <= 0) {
                return null;
            }
            return new Identite(id, role);
        } catch (JwtException | IllegalArgumentException e) {
            // Signature fausse, token expiré, mal formé, non signé, sub non numérique...
            return null;
        }
    }

    private boolean estPublique(HttpMethod methode, String chemin) {
        return HttpMethod.POST.equals(methode)
                && (chemin.equals("/auth/login") || chemin.equals("/auth/register"));
    }

    private boolean cheminSuspect(String cheminBrut) {
        String c = cheminBrut.toLowerCase();
        return c.contains("..") || c.contains("//") || c.contains(";") || c.contains("\\")
                || c.contains("%2e") || c.contains("%2f") || c.contains("%5c")
                || c.contains("%00") || c.contains("%25");
    }

    private ServerWebExchange sansIdentite(ServerWebExchange exchange) {
        ServerHttpRequest requete = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove(HEADER_ID);
                    h.remove(HEADER_ROLE);
                })
                .build();
        return exchange.mutate().request(requete).build();
    }

    private Mono<Void> refuser(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpRequest request = exchange.getRequest();
        log.warn("Requete rejetee ({}) : {} {}", status.value(), request.getMethod(),
                request.getURI().getRawPath());

        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        if (status == HttpStatus.UNAUTHORIZED) {
            response.getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        }
        String json = "{\"status\":" + status.value() + ",\"erreur\":\"" + message + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}