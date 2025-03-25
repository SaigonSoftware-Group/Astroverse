package com.mongodb.apigateway.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtGrantedAuthoritiesConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import com.mongodb.apigateway.components.GrpcJwtDecoder;
import com.mongodb.apigateway.entrypoints.CustomAuthenticationEntryPoint;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(SecurityConfiguration.class);

    private final GrpcJwtDecoder grpcJwtDecoder;

    public SecurityConfiguration(GrpcJwtDecoder grpcJwtDecoder) {
        LOGGER.info("Setting up security configuration");
        this.grpcJwtDecoder = grpcJwtDecoder;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
            CustomAuthenticationEntryPoint authEntryPoint) {
        LOGGER.info("Setting up security web filter chain");
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .cors(ServerHttpSecurity.CorsSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        // public endpoints
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/swagger-ui.html", "/v1/api-docs/**", "/swagger-ui/**").permitAll()
                        .pathMatchers("/api/v1/account/auth/**").permitAll()
                        .pathMatchers("/api/v1/service/**").permitAll()
                        .pathMatchers("/webjars/swagger-ui/**").permitAll()
                        .pathMatchers("/**").permitAll()
                        // admin endpoints requiring admin role
                        // .pathMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        // author endponts requiring author role
                        // .pathMatchers("/api/v1/author/**").hasRole("AUTHOR")
                        // private endpoints requiring authentication
                        .anyExchange().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtDecoder(grpcJwtDecoder)
                                .jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .exceptionHandling(exceptionHandling -> exceptionHandling.authenticationEntryPoint(authEntryPoint))
                .build();
    }

    @Bean
    public ReactiveJwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");
        grantedAuthoritiesConverter.setAuthorityPrefix("ROLE_");
        LOGGER.info("Setting up JWT authentication converter");
        ReactiveJwtAuthenticationConverter jwtAuthenticationConverter = new ReactiveJwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(
                new ReactiveJwtGrantedAuthoritiesConverterAdapter(grantedAuthoritiesConverter));
        return jwtAuthenticationConverter;
    }

    @Bean
    @Primary
    public ReactiveJwtDecoder reactiveJwtDecoder() {
        LOGGER.info("Setting up JWT decoder");
        return grpcJwtDecoder;
    }
}