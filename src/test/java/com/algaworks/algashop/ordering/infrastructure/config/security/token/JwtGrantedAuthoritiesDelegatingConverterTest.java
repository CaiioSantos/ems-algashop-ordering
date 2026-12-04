package com.algaworks.algashop.ordering.infrastructure.config.security.token;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

class JwtGrantedAuthoritiesDelegatingConverterTest {

    @Test
    void shouldConvertCustomerRoleFromRolesClaim() {
        Instant now = Instant.now();
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .subject("6e148bd5-47f6-4022-b9da-07cfaa294f7a")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(60))
                .claim("roles", "CUSTOMER")
                .build();

        Collection<GrantedAuthority> authorities =
                new JwtGrantedAuthoritiesDelegatingConverter().convert(jwt);

        assertThat(authorities)
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_CUSTOMER");
    }
}
