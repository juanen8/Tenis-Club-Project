package com.zaitec.tenisclub.infrastructure.in.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UserRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.UserResponseDTO;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final RegistrarUserUseCase registrarUserUseCase;

    public UserController(RegistrarUserUseCase registrarUserUseCase) {
        this.registrarUserUseCase = registrarUserUseCase;
    }
    //Del user que entiende la BD a user de nuestro dominio
    @PostMapping
    public ResponseEntity<UserResponseDTO> crearUser(@RequestBody UserRequestDTO request) {
        User user = new User(null, request.getName(),request.getSurname(), request.getEmail(), request.getPassword(), request.getPhone(),null );

        User nuevoUser = registrarUserUseCase.crearUser(user);

        //
        UserResponseDTO response = new UserResponseDTO(
                nuevoUser.getId(),
                nuevoUser.getName(),
                nuevoUser.getEmail(),
                nuevoUser.getPassword(), //ojo que nos puede devolver el password y no el surname, posible error
                nuevoUser.getPhone(),
                nuevoUser.getRole()
        );

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

}
