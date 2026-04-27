package com.zaitec.tenisclub.infrastructure.security;

import java.security.Key;
import java.util.Date;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.LoginJwtExeption;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/*
  NOTA: Esta clase es un servicio que se encarga de generar tokens JWT para los usuarios autenticados. El token JWT se utiliza 
  para autenticar las solicitudes posteriores del cliente, permitiendo que el servidor verifique la identidad del usuario sin 
  necesidad de enviar las credenciales en cada solicitud. El token contiene información sobre el usuario y tiene una fecha de 
  expiración para garantizar la seguridad.
 */
@Service
public class JwtService {// Servicio para manejar la generación y validación de tokens JWT. Este servicio se utiliza en el controlador para generar un token cuando el usuario se autentica correctamente, y también se utiliza en el filtro de seguridad para validar el token en cada solicitud.
    
private final String SECRET_KEY = "mi_clave_super_segura_1234567890123456";; // Debe ser de al menos 256 bits (32 caracteres)
<<<<<<< feature/Endpoint-POST-/pistas-con-validaciones,-control-de-rol
    private final long EXPIRATION_TIME = 43200000; // 12 horas para pruebas, en producción debería ser más largo (ej. 15 minutos = 900000 ms)
=======
    private final long EXPIRATION_TIME = 1000; // 1 segundo para pruebas, en producción debería ser más largo (ej. 15 minutos = 900000 ms)
>>>>>>> develop

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());// Genera la clave de firma a partir de la cadena secreta
    }

    public String generateToken(String email) {
        return Jwts.builder()
                .setSubject(email) // Establece el sujeto del token (en este caso, el email del usuario)
                .setIssuedAt(new Date()) // Establece la fecha de emisión del token
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // Establece la fecha de expiración del token
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // Firma el token con la clave secreta y el algoritmo HS256
                .compact(); // Compila el token en una cadena compacta
          
    }
<<<<<<< feature/Endpoint-POST-/pistas-con-validaciones,-control-de-rol

    public String generateToken(String email, String role) { // Sobrecarga del método para incluir el rol del usuario en el token
        return Jwts.builder() // Construye el token JWT 
                .setSubject(email) // Establece el sujeto del token (en este caso, el email del usuario)
                .claim("role", role) // Agrega una reclamación personalizada al token para incluir el rol del usuario
                .setIssuedAt(new Date())  // Establece la fecha de emisión del token
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // Establece la fecha de expiración del token
                .signWith(getSigningKey(), SignatureAlgorithm.HS256) // Firma el token con la clave secreta y el algoritmo HS256
                .compact(); // Compila el token en una cadena compacta
    }

=======
>>>>>>> develop
    public String extractEmail(String token) {
    try {
        return Jwts.parserBuilder()// Configura el parser de JWT
                .setSigningKey(getSigningKey())// Establece la clave de firma para validar el token
                .build()// Construye el parser
                .parseClaimsJws(token)// Analiza el token y obtiene las reclamaciones (claims)
                .getBody()// Obtiene el cuerpo de las reclamaciones
                .getSubject();// Obtiene el sujeto del token, que en este caso es el email del usuario
    } catch (ExpiredJwtException e) {// Aquí es donde manejas que el token ha expirado
        // Aquí es donde manejas que el tiempo ha pasado
        throw new LoginJwtExeption("El token ha expirado. Por favor, logueate de nuevo.");//
    } catch (JwtException e) {
        throw new LoginJwtExeption("Token inválido.");// Aquí es donde manejas que el token es inválido por cualquier otra razón (firma incorrecta, formato incorrecto, etc.)
    }
}
<<<<<<< feature/Endpoint-POST-/pistas-con-validaciones,-control-de-rol

public String extractRole(String token) { // Método para extraer el rol del usuario desde el token JWT
    try {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey()) // Establece la clave de firma para validar el token
                .build()
                .parseClaimsJws(token) // Analiza el token y obtiene las reclamaciones (claims)
                .getBody()
                .get("role", String.class); // Obtiene la reclamación personalizada "role" del token, que contiene el rol del usuario
    } catch (ExpiredJwtException e) {
        throw new LoginJwtExeption("El token ha expirado. Por favor, logueate de nuevo.");
    } catch (JwtException e) {
        throw new LoginJwtExeption("Token inválido.");
    }
}
=======
>>>>>>> develop
}