package pe.nom.charlygastelo.app.cardservice.infrastructure.config.security;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import reactor.core.publisher.Mono;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class JwtValidationFilterTest {

    private KeyPair keyPair;
    private JwtValidationFilter filter;

    @BeforeEach
    void setUp() throws Exception {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        keyPair = keyPairGenerator.generateKeyPair();

        SecurityPermitPathsProperties permitPaths = new SecurityPermitPathsProperties();
        permitPaths.setPermitPaths(List.of("/public/**"));
        filter = new JwtValidationFilter(permitPaths, Jwts.parser().verifyWith(keyPair.getPublic()).build());
    }

    @Test
    void authenticatesValidRs256Token() {
        String token = token("RS256");
        MockServerWebExchange exchange = exchange(token);
        AtomicReference<Authentication> authentication = new AtomicReference<>();

        filter.filter(exchange, ignored -> ReactiveSecurityContextHolder.getContext()
                        .doOnNext(context -> authentication.set(context.getAuthentication()))
                        .then())
                .block();

        assertThat(authentication.get()).isNotNull();
        assertThat(authentication.get().getPrincipal())
                .isEqualTo(new UserPrincipal("user-1", "customer-1", List.of("USER")));
        assertThat(authentication.get().getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
    }

    @Test
    void rejectsTokenSignedWithUnsupportedAlgorithm() {
        MockServerWebExchange exchange = exchange(token("RS384"));

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void rejectsTokenWithoutRolesClaim() {
        String token = Jwts.builder()
                .subject("user-1")
                .expiration(Date.from(Instant.now().plusSeconds(60)))
                .signWith(keyPair.getPrivate(), Jwts.SIG.RS256)
                .compact();
        MockServerWebExchange exchange = exchange(token);

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private String token(String algorithm) {
        var builder = Jwts.builder()
                .subject("user-1")
                .claim("customerId", "customer-1")
                .claim("roles", List.of("USER"))
                .expiration(Date.from(Instant.now().plusSeconds(60)));
        var signatureAlgorithm = "RS384".equals(algorithm) ? Jwts.SIG.RS384 : Jwts.SIG.RS256;
        return builder.signWith(keyPair.getPrivate(), signatureAlgorithm).compact();
    }

    private MockServerWebExchange exchange(String token) {
        return MockServerWebExchange.from(MockServerHttpRequest.get("/private")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build());
    }
}
