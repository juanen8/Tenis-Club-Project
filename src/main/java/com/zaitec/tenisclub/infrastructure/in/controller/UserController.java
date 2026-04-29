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

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final RegistrarUserUseCase registrarUserUseCase;
    private final DeleteUserUseCase deleteUserUseCase;
    private final LoginUserUseCase loginUserUseCase;
    private final JwtService jwtService;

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

    @PostMapping("/auth/login")
    public ResponseEntity<LoginResponseDTO> loginUser(@RequestBody LoginRequestDTO request) {

        User userLogin = loginUserUseCase.loginUser(
                request.getEmail(),
                request.getPassword()
        );

        String token = jwtService.generateToken(userLogin.getEmail(), userLogin.getRole());

        LoginResponseDTO responseDTO = new LoginResponseDTO(
                userLogin.getName(),
                userLogin.getSurname(),
                userLogin.getEmail(),
                token
        );

        return new ResponseEntity<>(responseDTO, HttpStatus.OK);
    }

    @DeleteMapping("/socios/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String id,
            @RequestBody DeleteUserRequestDTO request
    ) {
        deleteUserUseCase.deleteUser(id, request.getPassword());
        return ResponseEntity.noContent().build();
    }
}
