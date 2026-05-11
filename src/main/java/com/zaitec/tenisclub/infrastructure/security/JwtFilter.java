package com.zaitec.tenisclub.infrastructure.security;

import java.io.IOException;
import java.util.Collections;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.zaitec.tenisclub.dominio.exception.LoginJwtExeption;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {// Filtro de seguridad que se ejecuta en cada solicitud para validar el token JWT. 

    private final JwtService jwtService;// Inyectamos el servicio de JWT para poder validar el token en cada solicitud y extraer la información del usuario (email) para establecerla en el contexto de seguridad de Spring Security.

    public JwtFilter(JwtService jwtService) {// Constructor para inyectar el servicio de JWT a través del constructor. Esto nos permite usar el servicio de JWT para validar los tokens en cada solicitud.
        this.jwtService = jwtService;// Inyectamos el servicio de JWT a través del constructor para poder validar el token en cada solicitud y extraer la información del usuario (email) para establecerla en el contexto de seguridad de Spring Security.
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,// Método que se ejecuta en cada solicitud para validar el token JWT. Este método extrae el token del encabezado Authorization, lo valida utilizando el servicio de JWT, y si es válido, extrae el email del usuario y lo establece en el contexto de seguridad de Spring Security para que pueda ser utilizado en los controladores y servicios.
                                    HttpServletResponse response,// El objeto HttpServletResponse se utiliza para enviar la respuesta al cliente, y se puede usar para establecer el estado HTTP y el cuerpo de la respuesta en caso de que el token sea inválido o haya ocurrido un error de autenticación.
                                    FilterChain filterChain)// El objeto FilterChain se utiliza para pasar la solicitud al siguiente filtro en la cadena de filtros de seguridad de Spring Security después de que hayamos validado el token JWT.   
            throws ServletException, IOException {// Este método puede lanzar una ServletException si ocurre un error en el procesamiento de la solicitud, o una IOException si ocurre un error de entrada/salida al escribir la respuesta.

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || authHeader.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        String bearerPrefix = "bearer ";
        if (!authHeader.toLowerCase().startsWith(bearerPrefix)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authHeader.substring(authHeader.indexOf(' ') + 1);
            String email = jwtService.extractEmail(token);
            String role = jwtService.extractRole(token);

            request.setAttribute("userEmail", email);

            var authority = role == null || role.isBlank()
                    ? Collections.<SimpleGrantedAuthority>emptyList()
                    : Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

            var authentication = new UsernamePasswordAuthenticationToken(email, null, authority);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            filterChain.doFilter(request, response);
        } catch (LoginJwtExeption e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, e.getMessage());
            return;
        }

    }
}










