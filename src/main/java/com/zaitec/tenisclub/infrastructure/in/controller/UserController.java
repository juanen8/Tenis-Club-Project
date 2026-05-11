package com.zaitec.tenisclub.infrastructure.in.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.DeleteUserUseCase;
import com.zaitec.tenisclub.dominio.ports.in.LoginUserUseCase;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.DeleteUserRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.LoginRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UserRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateUserRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.LoginResponseDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.UserResponseDTO;
import com.zaitec.tenisclub.dominio.exception.UserForbiddenException;
import com.zaitec.tenisclub.dominio.ports.in.UpdateUserUseCase;
import com.zaitec.tenisclub.infrastructure.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


// Controlador REST para operaciones de usuario (registro, login y baja lógica).
@RestController
@RequestMapping("/api/user")
public class UserController {

        private final RegistrarUserUseCase registrarUserUseCase;// Caso de uso de alta
        private final DeleteUserUseCase deleteUserUseCase;// Caso de uso de baja lógica
        private final LoginUserUseCase loginUserUseCase;// Caso de uso de autenticación
        private final JwtService jwtService;// Servicio de emisión de JWT
        private final UpdateUserUseCase updateUserUseCase;// Caso de uso para actualizar usuario por email

    public UserController(
            RegistrarUserUseCase registrarUserUseCase,
            DeleteUserUseCase deleteUserUseCase,
            LoginUserUseCase loginUserUseCase,
            JwtService jwtService,
            UpdateUserUseCase updateUserUseCase
    ) {
        this.registrarUserUseCase = registrarUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
        this.jwtService = jwtService;
        this.updateUserUseCase = updateUserUseCase;
    }

        // Endpoint público para registrar usuarios

    @Operation(summary = "Registrar un usuario")
    @PostMapping("/api/v1/auth/register")
    public ResponseEntity<UserResponseDTO> crearUser(@RequestBody UserRequestDTO request) {

        User user = new User(
                null,
                request.getName(),
                request.getSurname(),
                request.getEmail(),
                request.getPassword(),
                request.getPhone(),
                null
        );

        User nuevoUser = registrarUserUseCase.crearUser(user);

        UserResponseDTO response = new UserResponseDTO(
                nuevoUser.getId(),
                nuevoUser.getName(),
                nuevoUser.getSurname(),
                nuevoUser.getEmail(),
                nuevoUser.getPhone(),
                nuevoUser.getRole()
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

        // Endpoint público de login que devuelve token JWT.
    @Operation(summary = "Inicio de sesión")
    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponseDTO> loginUser(@RequestBody LoginRequestDTO request) {

        User userLogin = loginUserUseCase.loginUser(
                request.getEmail(),
                request.getPassword()
        );

        String token = jwtService.generateToken(userLogin.getEmail(), userLogin.getRole());

        LoginResponseDTO responseDTO = new LoginResponseDTO(
                userLogin.getId(),
                userLogin.getName(),
                userLogin.getSurname(),
                userLogin.getEmail(),
                token
        );

        return new ResponseEntity<>(responseDTO, HttpStatus.OK);
    }

        // Endpoint protegido para borrar cuenta propia.
        @Operation(summary = "Eliminar cuenta de usuario")
        @DeleteMapping("/socios/{id}")
        public ResponseEntity<Void> deleteUser(
                @PathVariable String id,
                @RequestBody DeleteUserRequestDTO request
        ) {
        deleteUserUseCase.deleteUser(id, request.getPassword());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/socios/{email}")
    @Operation(summary = "Actualizar usuario propio o, si es ADMIN, cualquier usuario")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos de actualización inválidos"),
            @ApiResponse(responseCode = "401", description = "Token no válido o ausente"),
            @ApiResponse(responseCode = "403", description = "Solo el propio usuario o ADMIN puede editar"),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable String email,
            @RequestBody UpdateUserRequestDTO request) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String authEmail = auth != null ? auth.getName() : null;

        boolean isAdmin = auth != null && auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        boolean isOwnUser = authEmail != null && authEmail.equalsIgnoreCase(email);

        if (!isAdmin && !isOwnUser) {
            throw new UserForbiddenException("No tienes permiso para actualizar este usuario");
        }

        User updated = updateUserUseCase.updateUser(email, request);

        return ResponseEntity.ok(
                new UserResponseDTO(
                        updated.getId(),
                        updated.getName(),
                        updated.getSurname(),
                        updated.getEmail(),
                        updated.getPhone(),
                        updated.getRole()
                )
        );
    }
}
