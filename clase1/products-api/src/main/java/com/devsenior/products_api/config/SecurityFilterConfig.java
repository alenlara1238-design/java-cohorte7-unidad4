package com.devsenior.products_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityFilterConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http
    ){
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/products",
                    "/api/products/**"
                ).hasAnyRole("USER", "ADMIN")

                .requestMatchers(HttpMethod.POST,
                    "/api/products"
                ).hasRole("ADMIN")

                .requestMatchers(HttpMethod.PUT,
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(HttpMethod.DELETE,
                    "/api/products/**"
                ).hasRole("ADMIN")

                //cualquier otra solicitud queda bloqueada
                .anyRequest().denyAll()
            )

            .httpBasic(basic ->{});

        return http.build();
    }

}
