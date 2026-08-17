package com.telco.backend.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("rol");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter jwtAuthenticationConverter =
                new JwtAuthenticationConverter();

        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // AGENTE
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/ventas"
                        ).hasRole("AGENTE")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/ventas/mis-ventas"
                        ).hasRole("AGENTE")

                        // BACKOFFICE
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/ventas/pendientes"
                        ).hasRole("BACKOFFICE")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/ventas/*/aprobar"
                        ).hasRole("BACKOFFICE")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/ventas/*/rechazar"
                        ).hasRole("BACKOFFICE")

                        // SUPERVISOR
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/ventas/equipo"
                        ).hasRole("SUPERVISOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/reportes/resumen"
                        ).hasRole("SUPERVISOR")

                        .anyRequest().authenticated()
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }
}