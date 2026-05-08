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

        String authHeader = request.getHeader("Authorization");// Extraemos el encabezado Authorization de la solicitud, que es donde se espera que el cliente envíe el token JWT en el formato

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {// Si el encabezado Authorization no está presente o no comienza con "Bearer ", significa que no se ha enviado un token JWT válido, por lo que simplemente pasamos la solicitud al siguiente filtro sin hacer nada.
            filterChain.doFilter(request, response);// Pasamos la solicitud al siguiente filtro en la cadena de filtros de seguridad de Spring Security sin hacer nada, ya que no se ha enviado un token JWT válido.
            return;
        }
       try {// Si el encabezado Authorization está presente y comienza con "Bearer ", extraemos el token JWT del encabezado, lo validamos utilizando el servicio de JWT, y si es válido, extraemos el email del usuario y lo establecemos en el contexto de seguridad de Spring Security para que pueda ser utilizado en los controladores y servicios.
        String token = authHeader.substring(7);// Extraemos el token JWT del encabezado Authorization, eliminando la parte "Bearer " al principio del valor del encabezado.
        String email = jwtService.extractEmail(token);// Validamos el token JWT utilizando el servicio de JWT, y si es válido, extraemos el email del usuario del token. Si el token no es válido o ha expirado, el servicio de JWT lanzará una excepción personalizada (LoginJwtExeption) que manejaremos en el bloque catch para devolver una respuesta adecuada al cliente.
        String role = jwtService.extractRole(token);
        
        request.setAttribute("userEmail", email);// Establecemos el email del usuario como un atributo en la solicitud para que pueda ser utilizado en los controladores y servicios. Esto nos permite acceder al email del usuario autenticado en cualquier parte de la aplicación a través de la solicitud.

        var authority = role == null || role.isBlank() // Si el rol es nulo o está en blanco, no asignamos ninguna autoridad al usuario. De lo contrario, asignamos una autoridad basada en el rol extraído del token (por ejemplo, "ROLE_ADMIN" o "ROLE_SOCIO").
            ? Collections.<SimpleGrantedAuthority>emptyList() // Si el rol es nulo o está en blanco, no asignamos ninguna autoridad al usuario, por lo que devolvemos una lista vacía de autoridades.
            : Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase())); // Si el rol no es nulo ni está en blanco, asignamos una autoridad basada en el rol extraído del token. 

        var authentication = new UsernamePasswordAuthenticationToken(email, null, authority); // Creamos un objeto de autenticación de Spring Security (UsernamePasswordAuthenticationToken) utilizando el email del usuario como principal, sin credenciales (null), y con las autoridades asignadas basadas en el rol extraído del token. Este objeto de autenticación se utilizará para establecer la identidad del usuario en el contexto de seguridad de Spring Security.
        SecurityContextHolder.getContext().setAuthentication(authentication); // Establecemos el objeto de autenticación en el contexto de seguridad de Spring Security, lo que indica que el usuario ha sido autenticado correctamente y su identidad está disponible para ser utilizada en los controladores y servicios de la aplicación.

        filterChain.doFilter(request, response);// Pasamos la solicitud al siguiente filtro en la cadena de filtros de seguridad de Spring Security después de haber validado el token JWT y establecido el email del usuario en la solicitud.
        } catch (LoginJwtExeption e) {// Si ocurre una excepción de autenticación relacionada con el token JWT (como un token expirado o inválido), capturamos la excepción y devolvemos una respuesta con el estado HTTP 401 Unauthorized y un mensaje de error adecuado.
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);// Establecemos el estado HTTP de la respuesta a 401 Unauthorized para indicar que la solicitud no ha sido aplicada porque carece de credenciales de autenticación válidas para el recurso de destino.
            response.getWriter().write(e.getMessage());// Escribimos el mensaje de error de la excepción en el cuerpo de la respuesta para que el cliente pueda entender por qué la autenticación ha fallado (por ejemplo, si el token ha expirado o es inválido).
        }

    }
}










