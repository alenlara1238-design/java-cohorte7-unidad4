package com.devsenior.products_api.service;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class CustomUserDetailsService {

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder){
        UserDetails user = User.builder()
                            .username("user")
                            .password(passwordEncoder.encode("1234"))
                            .roles("USER")
                            .build();

        UserDetails admin = User.builder()
                            .username("admin")
                            .password(passwordEncoder.encode("1234"))
                            .roles("ADMIN")
                            .build();
        
        return new InMemoryUserDetailsManager(user, admin);
    }
}
