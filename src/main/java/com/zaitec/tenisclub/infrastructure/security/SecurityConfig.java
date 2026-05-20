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
        // Configuracion stateless con JWT: sin sesion de servidor y con reglas por ruta.
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                
                .exceptionHandling(ex -> ex
                    .authenticationEntryPoint((request, response, authException) ->
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No autorizado: se requiere autenticación")
                    )
                    .accessDeniedHandler((request, response, accessDeniedException) ->
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado: se requiere rol ADMIN")
                    )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                            "/webjars/**",
                            "/error"
                        ).permitAll()
                        
                        // Permitimos el login sin autenticación previa para obtener el JWT.
                        .requestMatchers(HttpMethod.POST, "/api/user/auth/login").permitAll()
                        
                        // Permitimos el registro de usuarios sin autenticación previa.
                        .requestMatchers(HttpMethod.POST, "/api/user/api/v1/auth/register").permitAll()
                        
                        // Solo los usuarios con rol SOCIO o ADMIN pueden eliminar su propia cuenta.
                        .requestMatchers(HttpMethod.DELETE, "/api/user/socios/**").hasAnyRole("SOCIO", "ADMIN")
                       
                        // Solo los usuarios con rol SOCIO o ADMIN pueden actualizar usuarios.
                        .requestMatchers(HttpMethod.PUT, "/api/user/socios/**").hasAnyRole("SOCIO", "ADMIN")
                        
                        // Solo los usuarios con rol SOCIO o ADMIN pueden realizar reservas.
                        .requestMatchers(HttpMethod.POST, "/api/auth/booking").hasAnyRole("SOCIO", "ADMIN")
                        
                        // El endpoint de consulta de disponibilidad es público para facilitar la consulta sin necesidad de autenticación.
                        .requestMatchers(HttpMethod.GET, "/api/pistas/disponibilidad").permitAll()
                        
                        // Solo los usuarios con rol ADMIN pueden crear, actualizar o eliminar pistas.
                        .requestMatchers(HttpMethod.POST, "/api/pistas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/pistas/**").hasRole("ADMIN")//Put se usa para actualizar recursos completos, en este caso una pista completa.
                        .requestMatchers(HttpMethod.DELETE, "/api/pistas/**").hasRole("ADMIN")
                        
                        // Endpoints administrativos de torneos (CRUD + acciones de ciclo de vida).
                        //Permitimos que tanto SOCIO como ADMIN puedan unirse a torneos
                        .requestMatchers(HttpMethod.POST, "/api/tournaments/*/join").hasAnyRole("SOCIO", "ADMIN")
                        //Permitimos que tanto SOCIO como ADMIN puedan abandonar torneos
                        .requestMatchers(HttpMethod.DELETE, "/api/tournaments/*/leave").hasAnyRole("SOCIO", "ADMIN")
                        //Permitimos que tanto SOCIO como ADMIN puedan ver su historial de torneos
                        .requestMatchers(HttpMethod.GET, "/api/tournaments/my-history").hasAnyRole("SOCIO", "ADMIN")
                        // Solo los usuarios con rol ADMIN pueden crear, actualizar o eliminar torneos.
                        .requestMatchers(HttpMethod.POST, "/api/tournaments", "/api/tournaments/").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,
                            "/api/tournaments/*/registration/close",
                            "/api/tournaments/*/start",
                            "/api/tournaments/*/bracket/generate").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/tournaments/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/tournaments/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/tournaments/**").hasRole("ADMIN")
                        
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
