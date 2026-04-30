package com.zaitec.tenisclub.application.usecases;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.DeleteUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;

@Service
public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

    private final UserRepository userRepository;// Repositorio para localizar y guardar usuario anonimizado
    private final PasswordEncoder passwordEncoder;// Encoder para comparar/reescribir contraseña

    public DeleteUserUseCaseImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void deleteUser(String id, String password) {

        // Validación de datos de entrada
        if (id == null || id.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El id del usuario es obligatorio");
        }

        if (password == null || password.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }

        // Obtenemos el usuario autenticado del contexto de seguridad
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Debes iniciar sesión para eliminar tu cuenta");
        }

        String emailAutenticado = authentication.getName();

        // Confirmamos que el usuario autenticado existe en sistema
        User usuarioAutenticado = userRepository.buscarPorEmail(emailAutenticado)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Usuario autenticado no encontrado"
                ));

        // Solo permitimos eliminar la propia cuenta
        if (!usuarioAutenticado.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No puedes eliminar la cuenta de otro usuario"
            );
        }

        // Recuperamos el usuario a eliminar y validamos contraseña
        User usuarioABorrar = userRepository.buscarPorId(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));

        if (!passwordMatches(password, usuarioABorrar.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Contraseña incorrecta"
            );
        }

        // Anonimizamos datos para conservar trazabilidad sin información personal
        usuarioABorrar.setName("Deleted");
        usuarioABorrar.setSurname("Deleted");
        usuarioABorrar.setEmail("deleted_" + usuarioABorrar.getId() + "@deleted.local");
        usuarioABorrar.setPhone("000000000");
        usuarioABorrar.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        usuarioABorrar.setRole("DELETED");

        userRepository.guardar(usuarioABorrar);
    }

    // Soporta contraseñas hasheadas BCrypt y texto plano legado.
    private boolean passwordMatches(String rawPassword, String storedPassword) {
        if (storedPassword == null) {
            return false;
        }

        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }

        return storedPassword.equals(rawPassword);
    }
}
