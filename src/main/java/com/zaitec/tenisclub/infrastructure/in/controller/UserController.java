package com.zaitec.tenisclub.infrastructure.in.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.LoginResponseDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.UserResponseDTO;
import com.zaitec.tenisclub.infrastructure.security.JwtService;

import io.swagger.v3.oas.annotations.Operation;


// Controlador REST para operaciones de usuario (registro, login y baja lógica).
@RestController
@RequestMapping("/api/user")
public class UserController {

        private final RegistrarUserUseCase registrarUserUseCase;// Caso de uso de alta
        private final DeleteUserUseCase deleteUserUseCase;// Caso de uso de baja lógica
        private final LoginUserUseCase loginUserUseCase;// Caso de uso de autenticación
        private final JwtService jwtService;// Servicio de emisión de JWT

    public UserController(
            RegistrarUserUseCase registrarUserUseCase,
            DeleteUserUseCase deleteUserUseCase,
            LoginUserUseCase loginUserUseCase,
            JwtService jwtService
    ) {
        this.registrarUserUseCase = registrarUserUseCase;
        this.deleteUserUseCase = deleteUserUseCase;
        this.loginUserUseCase = loginUserUseCase;
        this.jwtService = jwtService;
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
}
