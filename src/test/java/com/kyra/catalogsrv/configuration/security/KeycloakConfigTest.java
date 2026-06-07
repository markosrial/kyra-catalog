package com.kyra.catalogsrv.configuration.security;

import static org.junit.jupiter.api.Assertions.assertIterableEquals;

import com.kyra.catalogsrv.testutils.testcontainers.ElasticsearchMixin;
import com.kyra.catalogsrv.testutils.testcontainers.PostgresSQLMixin;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles({"test", "test-postgres", "test-keycloak"})
class KeycloakConfigTest implements ElasticsearchMixin, PostgresSQLMixin {


  @Autowired
  JwtAuthenticationConverter jwtAuthenticationConverter;

  @Test
  void contextLoads() {
  }

  @Test
  void jwtAuthenticationConverter_Ok() {

    Jwt jwt = Jwt.withTokenValue("token")
        .header("alg", "none")
        .claim("resource_access",
            Map.of("kyra-catalog-service",
                Map.of("roles",
                    List.of(UserPermissions.READ_CATALOG, UserPermissions.MANAGE_CATALOG)
                )
            ))
        .build();

    AbstractAuthenticationToken auth =
        jwtAuthenticationConverter.convert(jwt);

    assertIterableEquals(
        List.of(UserPermissions.MANAGE_CATALOG, UserPermissions.READ_CATALOG),
        auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList());

  }

  @Test
  void jwtAuthenticationConverter_Empty() {

    // Check empty with unknown claim
    Jwt jwt = Jwt.withTokenValue("token")
        .header("alg", "none")
        .claim("unknown_claim",
            Map.of("kyra-catalog-service",
                Map.of("roles",
                    List.of(UserPermissions.READ_CATALOG, UserPermissions.MANAGE_CATALOG)
                )
            ))
        .build();

    AbstractAuthenticationToken auth =
        jwtAuthenticationConverter.convert(jwt);

    assertIterableEquals(List.of(), auth.getAuthorities());

    // Check empty with unknown client key
    jwt = Jwt.withTokenValue("token")
        .header("alg", "none")
        .claim("resource_access",
            Map.of("unknown-service", Map.of()
            ))
        .build();

    auth =        jwtAuthenticationConverter.convert(jwt);

    assertIterableEquals(List.of(), auth.getAuthorities());

    // Check empty roles
    jwt = Jwt.withTokenValue("token")
        .header("alg", "none")
        .claim("resource_access",
            Map.of("kyra-catalog-service", Map.of()
            ))
        .build();

    auth = jwtAuthenticationConverter.convert(jwt);

    assertIterableEquals(List.of(), auth.getAuthorities());

  }

}
