package com.ajmaqpaulo.facturacion.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * HTTP-level security is permissive on purpose:
 *
 *   - SOAP authentication is performed at the SOAP envelope level via
 *     WS-Security UsernameToken (configured in {@link WebServiceConfig}).
 *   - Actuator endpoints (/actuator/health/*, /actuator/prometheus) are
 *     intentionally open so probes and scrapers do not need credentials.
 *
 * In a production deployment you would typically front this with a gateway
 * that terminates TLS and adds network-level access control.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .httpBasic(Customizer.withDefaults())
            .formLogin(form -> form.disable());
        return http.build();
    }
}
