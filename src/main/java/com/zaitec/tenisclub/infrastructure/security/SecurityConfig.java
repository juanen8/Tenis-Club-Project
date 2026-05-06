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
                
                //Se una exceptionHandling para manejar las excepciones de seguridad, como la falta de autenticación o autorización. En este caso, configuramos un manejador para cada tipo de excepción.
                // Configuramos un manejador de autenticación personalizado para endpoints protegidos.
                .exceptionHandling(ex -> ex// exeptionHandling se encarga de manejar las excepciones de seguridad, como la falta de autenticación o autorización. En este caso, configuramos un manejador para cada tipo de excepción.
                    .authenticationEntryPoint((request, response, authExeption)->//authenticationEntryPoint se encarga de manejar los errores de autenticación, como cuando un usuario no proporciona credenciales o proporciona credenciales inválidas. En este caso, respondemos con un error 401 Unauthorized y un mensaje personalizado.
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No autorizado: se requiere autenticación")//Si el usuario no está autenticado, respondemos con 401 Unauthorized.
                )

                )
                .exceptionHandling(exception -> exception
                    // Configuramos un manejador de acceso denegado personalizado para endpoints protegidos.
                        .accessDeniedHandler((request, response, ex) ->// Si el usuario autenticado no tiene el rol requerido, respondemos con 403 Forbidden.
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
                        
                        // Permitimos el login sin autenticación previa para obtener el JWT.
                        .requestMatchers(HttpMethod.POST, "/api/user/auth/login").permitAll()
                        
                        // Permitimos el registro de usuarios sin autenticación previa.
                        .requestMatchers(HttpMethod.POST, "/api/user/api/v1/auth/register").permitAll()
                        
                        // Solo los usuarios con rol SOCIO o ADMIN pueden eliminar su propia cuenta.
                        .requestMatchers(HttpMethod.DELETE, "/api/user/socios/**").hasAnyRole("SOCIO", "ADMIN")
                        
                        // Solo los usuarios con rol SOCIO o ADMIN pueden realizar reservas.
                        .requestMatchers(HttpMethod.POST, "/api/auth/booking").hasAnyRole("SOCIO", "ADMIN")
                        
                        // El endpoint de consulta de disponibilidad es público para facilitar la consulta sin necesidad de autenticación.
                        .requestMatchers(HttpMethod.GET, "/api/pistas/disponibilidad").permitAll()
                        
                        // Solo los usuarios con rol ADMIN pueden crear, actualizar o eliminar pistas.
                        .requestMatchers(HttpMethod.POST, "/api/pistas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/pistas/**").hasRole("ADMIN")//Put se usa para actualizar recursos completos, en este caso una pista completa.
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
