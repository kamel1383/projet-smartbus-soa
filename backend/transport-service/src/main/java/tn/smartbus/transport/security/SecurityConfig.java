package tn.smartbus.transport.security;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess =
                    jwt.getClaimAsMap("realm_access");

            if (realmAccess == null
                    || !(realmAccess.get("roles") instanceof Collection<?> roles)) {
                return List.<GrantedAuthority>of();
            }

            return roles.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .filter(role -> List.of(
                            "ADMIN", "DRIVER", "CITIZEN"
                    ).contains(role))
                    .map(role -> (GrantedAuthority)
                            new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
        });

        String[] publicResources = {
            "/api/v1/buses",
            "/api/v1/buses/**",
            "/api/v1/stations",
            "/api/v1/stations/**",
            "/api/v1/routes",
            "/api/v1/routes/**",
            "/catalog",
            "/catalog/**"
        };

        String[] businessCollections = {
            "/api/v1/buses",
            "/api/v1/stations",
            "/api/v1/routes"
        };

        String[] businessItems = {
            "/api/v1/buses/*",
            "/api/v1/stations/*",
            "/api/v1/routes/*"
        };

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()

                        .requestMatchers(HttpMethod.GET, publicResources)
                        .permitAll()

                        .requestMatchers(HttpMethod.POST, businessCollections)
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PUT, businessItems)
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, businessItems)
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/catalog/categories"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/catalog/categories/*"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/catalog/categories/*"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/catalog/categories/*"
                        ).hasRole("ADMIN")

                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(converter)))
                .build();
    }
}