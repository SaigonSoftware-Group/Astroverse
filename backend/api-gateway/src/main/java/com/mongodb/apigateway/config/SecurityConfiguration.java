package com.mongodb.apigateway.config;

import javax.crypto.SecretKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtGrantedAuthoritiesConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import com.mongodb.apigateway.entrypoints.CustomAuthenticationEntryPoint;
import com.mongodb.apigateway.utils.JwtUtil;



@Configuration
@EnableWebFluxSecurity
@DependsOn("jwtUtil")
public class SecurityConfiguration {

        private static final Logger LOGGER = LoggerFactory.getLogger(SecurityConfiguration.class);

        private final JwtUtil jwtUtil;

        // @Value("${spring.profiles.active}")
        // private String activeProfile;

        @Value("${app.frontend-url}")
        private String frontendUrl;

        public SecurityConfiguration(JwtUtil jwtUtil) {
                this.jwtUtil = jwtUtil;
                LOGGER.info("SecurityConfiguration initialized with JwtUtil");
        }

        @Bean
        public ReactiveJwtDecoder jwtDecoder() {
                if (JwtUtil.getATSigningKey() == null) {
                        LOGGER.error("JWT signing key is null!");
                        throw new IllegalStateException("JWT keys not initialized");
                }

                LOGGER.info("Creating JWT decoder with AT signing key");
                return NimbusReactiveJwtDecoder.withSecretKey((SecretKey) JwtUtil.getATSigningKey())
                                .build();
        }

        // @Bean
        // public CorsConfigurationSource corsConfigurationSource() {
        //         CorsConfiguration configuration = new CorsConfiguration();
        //         configuration.addAllowedOrigin("http://localhost:5173"); // Allow your frontend origin
        //         // configuration.addAllowedOrigin("*"); // Allow your frontend origin
        //         configuration.addAllowedMethod("*"); // Allow all HTTP methods (GET, POST, etc.)
        //         configuration.addAllowedHeader("*"); // Allow all headers
        //         configuration.setAllowCredentials(true); // Allow credentials (e.g., cookies, Authorization headers)

        //         UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        //         source.registerCorsConfiguration("/**", configuration); // Apply CORS settings to all endpoints
        //         return source;
        // }


        @Bean
        public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http,
                        CustomAuthenticationEntryPoint authEntryPoint) {
                LOGGER.info("Setting up security web filter chain");
                return http
                                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                                // .cors(cors -> cors.configurationSource(corsConfigurationSource())) // Enable CORS
                                .authorizeExchange(exchanges -> exchanges
                                                // public endpoints
                                                .pathMatchers("/actuator/**").permitAll()
                                                .pathMatchers("/swagger-ui.html", "/v1/api-docs/**", "/swagger-ui/**").permitAll()
                                                .pathMatchers("/api/v1/auth/**").permitAll()
                                                .pathMatchers("/api/v1/service/**").permitAll()
                                                .pathMatchers("/api/v1/novel/**").permitAll()
                                                .pathMatchers("/api/v1/chapter/**").permitAll()
                                                .pathMatchers("/api/v1/genre/**").permitAll()
                                                .pathMatchers("/api/v1/comment/**").permitAll()
                                                .pathMatchers("/api/v1/account/searchById").permitAll()
                                                .pathMatchers("/api/v1/account/enablePincode").permitAll()
                                                .pathMatchers("/api/v1/auth/send-reset-email").permitAll()
                                                .pathMatchers("/api/v1/auth/reset-password").permitAll()
                                                .pathMatchers("/api/v1/recommendations/**").permitAll()
                                                .pathMatchers("/webjars/swagger-ui/**").permitAll()
                                                .pathMatchers("/api/v1/payment/vnpay/payment-status/**").permitAll()
                                                // admin endpoints requiring admin role
                                                // .pathMatchers("/api/v1/admin/**").hasRole("ADMIN")
                                                // author endponts requiring author role
                                                // .pathMatchers("/api/v1/author/**").hasRole("AUTHOR")
                                                // private endpoints requiring authentication
                                                .anyExchange().authenticated())
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .jwt(jwt -> jwt
                                                                .jwtDecoder(jwtDecoder())
                                                                .jwtAuthenticationConverter(
                                                                                jwtAuthenticationConverter()))
                                                .authenticationEntryPoint(authEntryPoint))
                                // .exceptionHandling(exceptionHandling ->
                                // exceptionHandling.authenticationEntryPoint(authEntryPoint))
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
}