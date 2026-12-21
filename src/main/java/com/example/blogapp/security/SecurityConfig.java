package com.example.blogapp.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // static files, error page, auth pages
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/favicon.ico", "/error").permitAll()
                        .requestMatchers("/login", "/register", "/access-denied").permitAll()

                        // writing posts: AUTHOR or ADMIN (ownership is checked again in PostService)
                        // NOTE: must come BEFORE the public GET /posts/* rule, or "/posts/new" would match it
                        .requestMatchers("/posts/new", "/posts/*/edit", "/posts/*/delete").hasAnyRole("AUTHOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/posts").hasAnyRole("AUTHOR", "ADMIN")

                        // commenting is open to only logged-in users
                        .requestMatchers(HttpMethod.POST, "/posts/*/comments").authenticated()
                        .requestMatchers("/comments/*/update", "/comments/*/delete").authenticated()

                        // public reading: list, search, filter, sort, pagination, single post
                        .requestMatchers(HttpMethod.GET, "/", "/posts/*").permitAll()
                        .requestMatchers("/comments/*/update", "/comments/*/delete").authenticated()
                        .requestMatchers("/account/**").authenticated()
                        .requestMatchers("/posts/new", "/posts/*/edit", "/posts/*/delete", "/drafts").hasAnyRole("AUTHOR", "ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")                 // POST only (CSRF protected)
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/access-denied"));

        return http.build();
    }
}