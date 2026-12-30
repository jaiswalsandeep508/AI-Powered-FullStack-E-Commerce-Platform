package com.ecommerce.config;

import com.ecommerce.security.JwtAuthenticationFilter;
import com.ecommerce.security.SecurityAccessDeniedException;
import com.ecommerce.security.SecurityAuthEntryPoint;

import lombok.RequiredArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final SecurityAuthEntryPoint securityAuthEntryPoint;

    private final SecurityAccessDeniedException securityAccessDeniedException;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity httpSecurity) throws Exception {

        httpSecurity

                .csrf(csrf -> csrf.disable())

                .headers(headers ->
                        headers.frameOptions(frameOption -> frameOption.disable())
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth ->
                        auth

                                .requestMatchers(
                                        "/actuator/health",
                                        "/actuator/info",
                                        "/h2-console/**"
                                ).permitAll()

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/v1/brands",
                                        "/api/v1/brands/**",
                                        "/api/v1/categories",
                                        "/api/v1/categories/**",
                                        "/api/v1/products",
                                        "/api/v1/products/**",
                                        "/api/v1/reviews",
                                        "/api/v1/reviews/**"
                                ).permitAll()

                                // Public product filtering
                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/v1/products/filter"
                                ).permitAll()

                                .anyRequest().authenticated()
                )

                .exceptionHandling(exception ->
                        exception
                                .authenticationEntryPoint(securityAuthEntryPoint)
                                .accessDeniedHandler(securityAccessDeniedException)
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return httpSecurity.build();
    }
}