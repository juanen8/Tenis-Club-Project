package com.zaitec.tenisclub.infrastructure.in.controller;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UserRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.UserResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final RegistrarUserUseCase registrarUserUseCase;

    public UserController(RegistrarUserUseCase registrarUserUseCase) {
        this.registrarUserUseCase = registrarUserUseCase;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> crearUser(@RequestBody UserRequestDTO request) {
        User user = new User(null, request.getUserName(), request.getEmail(), request.getPassword());

        User nuevoUser = registrarUserUseCase.crearUser(user);

        UserResponseDTO response = new UserResponseDTO(
                nuevoUser.getId(),
                nuevoUser.getUserName(),
                nuevoUser.getEmail()
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
}
