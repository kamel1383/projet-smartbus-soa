package tn.smartbus.transport.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class MonitoringSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain monitoringSecurity(HttpSecurity http)
            throws Exception {

        return http
            .securityMatcher(request -> request.getLocalPort() == 9090)
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/prometheus"
                ).permitAll()
                .anyRequest().denyAll())
            .build();
    }
}