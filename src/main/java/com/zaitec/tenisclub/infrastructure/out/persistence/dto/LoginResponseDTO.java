package com.zaitec.tenisclub.infrastructure.out.persistence.dto;
import lombok.*;

//Respuesta del login cuando esta correcto el inicio de sesion
//NOTA: cuales son los datos básicos de un usuario
@Data
@AllArgsConstructor
public class LoginResponseDTO {

    private String name;
    private String surname;
    private String email;


}
