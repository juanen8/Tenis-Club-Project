package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDTO {
   private String id;
    private String name;//Obligatorio
    private String surname;
    private String email;//Obligatorio y que no se repita el mismo email en la base de datos
    private String phone;// Obligatorio
    private String role;
}