package com.algaworks.algashop.ordering.utils;

import org.mockito.Mockito;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MockJwtFactory {

    public static final String DEFAULT_ISSUER_URI = "http://auth.algashop.local:8081";

    public static final String[] DEFAULT_SCOPES = new String[] {
            "orders:read",
            "orders:write",
            "shopping-carts:read",
            "shopping-carts:write",
            "customers:read",
            "customers:write"
    };

    public static final String DEFAULT_SUBJECT = "6e148bd5-47f6-4022-b9da-07cfaa294f7a";

    public static final String DEFAULT_TOKEN_VALUE = "fake.jwt.token";

    public static final String NO_SCOPE_TOKEN_VALUE = "fake.jwt.no-scope";

    public static final String EXPIRED_TOKEN_VALUE = "fake.jwt.expired";
    public static final String JOHN_CUSTOMER_TOKEN_VALUE = "fake.jwt.john.customer";
    public static final String SOPHIA_CUSTOMER_TOKEN_VALUE = "fake.jwt.sophia.customer";
    public static final String JANE_CUSTOMER_TOKEN_VALUE = "fake.jwt.jane.customer";
    public static final String UNKNOWN_CUSTOMER_TOKEN_VALUE = "fake.jwt.unknown.customer";
    public static final String ADMIN_TOKEN_VALUE = "fake.jwt.admin";

    private static final String JOHN_CUSTOMER_ID = "6e148bd5-47f6-4022-b9da-07cfaa294f7a";
    private static final String SOPHIA_CUSTOMER_ID = "f6a7b8c9-d0e1-f2a3-b4c5-d6e7f8a9b0c1";
    private static final String DEFAULT_ROLE = "CUSTOMER";
    private static final String[] DEFAULT_AUDIENCES = {"ecommerce-web-app"};

    public static JwtDecoder createMockJwtDecoder() {
        JwtDecoder jwtDecoder = Mockito.mock(JwtDecoder.class);

        Mockito.when(jwtDecoder.decode(DEFAULT_TOKEN_VALUE))
                .thenReturn(buildDefaultJwt());

        Mockito.when(jwtDecoder.decode(NO_SCOPE_TOKEN_VALUE))
                .thenReturn(buildNoScopeJwt());

        Mockito.when(jwtDecoder.decode(EXPIRED_TOKEN_VALUE))
                .thenThrow(new RuntimeException("Token is expired"));

        Mockito.when(jwtDecoder.decode(JOHN_CUSTOMER_TOKEN_VALUE))
                .thenReturn(buildJwt(JOHN_CUSTOMER_TOKEN_VALUE, JOHN_CUSTOMER_ID,
                        DEFAULT_ISSUER_URI, DEFAULT_SCOPES, "CUSTOMER", DEFAULT_AUDIENCES));

        Mockito.when(jwtDecoder.decode(SOPHIA_CUSTOMER_TOKEN_VALUE))
                .thenReturn(buildJwt(SOPHIA_CUSTOMER_TOKEN_VALUE, SOPHIA_CUSTOMER_ID,
                        DEFAULT_ISSUER_URI, DEFAULT_SCOPES, "CUSTOMER", DEFAULT_AUDIENCES));

        Mockito.when(jwtDecoder.decode(JANE_CUSTOMER_TOKEN_VALUE))
                .thenReturn(buildJwt(JANE_CUSTOMER_TOKEN_VALUE, "3a4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d",
                        DEFAULT_ISSUER_URI, DEFAULT_SCOPES, "CUSTOMER", DEFAULT_AUDIENCES));

        Mockito.when(jwtDecoder.decode(UNKNOWN_CUSTOMER_TOKEN_VALUE))
                .thenReturn(buildJwt(UNKNOWN_CUSTOMER_TOKEN_VALUE, "00000000-0000-0000-0000-000000000000",
                        DEFAULT_ISSUER_URI, DEFAULT_SCOPES, "CUSTOMER", DEFAULT_AUDIENCES));

        Mockito.when(jwtDecoder.decode(ADMIN_TOKEN_VALUE))
                .thenReturn(buildJwt(ADMIN_TOKEN_VALUE, "admin-id",
                        DEFAULT_ISSUER_URI, DEFAULT_SCOPES, "ADMIN", DEFAULT_AUDIENCES));

        return jwtDecoder;
    }

    private static Jwt buildDefaultJwt() {
        return buildJwt(DEFAULT_TOKEN_VALUE, DEFAULT_SUBJECT, DEFAULT_ISSUER_URI, DEFAULT_SCOPES, DEFAULT_ROLE, DEFAULT_AUDIENCES);
    }

    private static Jwt buildNoScopeJwt() {
        return buildJwt(NO_SCOPE_TOKEN_VALUE, DEFAULT_SUBJECT, DEFAULT_ISSUER_URI, new String[]{}, DEFAULT_ROLE, DEFAULT_AUDIENCES);
    }


    public static Jwt buildJwt(String tokenValue, String subject,
                               String issuer, String[] scopes, String role, String[] audiences) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(600);

        Map<String, Object> claims = new HashMap<>();
        claims.put("sub", subject);
        claims.put("iss", issuer);
        claims.put("role", role);
        claims.put("aud", List.of(audiences));

        if (scopes != null && scopes.length > 0) {
            claims.put("scope", String.join(" ", scopes));
        }
        if (role != null) {
            claims.put("roles", role);
        }

        return Jwt.withTokenValue(tokenValue)
                .issuedAt(now)
                .expiresAt(expiresAt)
                .issuer(issuer)
                .subject(subject)
                .claims(c -> c.putAll(claims))
                .headers(h -> h.put("alg", "none"))
                .build();
    }

}
