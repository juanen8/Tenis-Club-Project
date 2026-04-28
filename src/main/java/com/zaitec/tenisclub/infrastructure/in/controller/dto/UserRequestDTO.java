package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import jakarta.validation.Valid;
import lombok.Data;

//Paso 5.1. DTO de entrada
//Esta clase es donde guardamos lo que nos manda el cliente
//Separando así nuestro dominio de infrastructure
//No tiene el Id el cliente no lo conoce, ni rol

@Valid//Para validar los campos de esta clase, como el email o el password
@Data
public class UserRequestDTO {
    private String name;//Obligatorio
    private String surname;
    private String email;//Obligatorio y que no se repita el mismo email en la base de datos
    private String password;//Obligatorio
    private String phone;// Obligatorio
    private String role;
}