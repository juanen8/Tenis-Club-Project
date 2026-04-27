package com.zaitec.tenisclub.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {// Configuración de seguridad para la aplicación, 
                             // utilizando Spring Security. Esta clase define las reglas de seguridad para las rutas de la API y 
                             // agrega el filtro de JWT para validar los tokens en cada solicitud.
       
    private final JwtFilter jwtFilter;// Inyectamos el filtro de JWT para que se ejecute en cada solicitud y valide el token

    public SecurityConfig(JwtFilter jwtFilter) {// Constructor para inyectar el filtro de JWT
        this.jwtFilter = jwtFilter;// Inyectamos el filtro de JWT a través del constructor
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {// Configuramos la seguridad HTTP para nuestra aplicación
        return http
                .csrf(csrf -> csrf.disable())// Deshabilitamos CSRF ya que estamos usando JWT para la autenticación y no necesitamos protección contra CSRF
                
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth// Configuramos las rutas que no requieren autenticación, como el registro y el login, y permitimos el acceso a Swagger UI sin autenticación 
                    .requestMatchers(// Permitir el acceso a Swagger UI sin autenticación
                            "/swagger-ui/**",
                            "/v3/api-docs/**",
                            "/swagger-resources/**",
                            "/webjars/**",
                            "/api/user/auth/**",
                            "/api/auth/booking/**"  //!!!!IMPORTANTE!!!!!provisional pruebas, en un futuro separar por ADMIN O SOCIO                        
                    ).permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/pistas/disponibilidad").permitAll()
                    // Permitir el acceso a las rutas de autenticación sin autenticación
                    .requestMatchers("/api/pistas/**").hasAnyRole("ADMIN", "SOCIO")// Cualquier otra ruta requiere autenticación
                        .anyRequest().authenticated()// Cualquier otra ruta requiere autenticación
                )
            
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)// Agregamos nuestro filtro de JWT antes del filtro de autenticación de Spring Security
                .build();// Construimos la cadena de filtros de seguridad
    }
}