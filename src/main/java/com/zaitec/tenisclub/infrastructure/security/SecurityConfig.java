package com.zaitec.tenisclub.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(exception -> exception
                        .accessDeniedHandler((request, response, ex) ->
                                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                                        "Acceso denegado: se requiere rol ADMIN"))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/user/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/user/api/v1/auth/register").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/user/socios/**").hasAnyRole("SOCIO", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/auth/booking").hasAnyRole("SOCIO", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/pistas/disponibilidad").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/pistas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/pistas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/pistas/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
