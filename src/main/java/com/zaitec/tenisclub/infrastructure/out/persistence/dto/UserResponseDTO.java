package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
//Paso 5.2. DTO de salida
//Esta clase es donde guardamos lo que le mandamos nosotros al cliente
//Separando así nuestro dominio de infrastructure
@Data
@AllArgsConstructor
public class UserResponseDTO {

    private String id;// para que el usuario al borrar su cuenta, pueda identificar su cuenta con el id y eliminarla
    private String name;//Obligatorio
    private String surname;
    private String email;//Obligatorio y que no se repita el mismo email en la base de datos
    private String phone;// Obligatorio
    private String role;
}