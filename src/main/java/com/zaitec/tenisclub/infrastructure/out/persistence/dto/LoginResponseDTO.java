package com.zaitec.tenisclub.infrastructure.out.persistence.dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Respuesta del login cuando esta correcto el inicio de sesion
//NOTA: cuales son los datos básicos de un usuario
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
    
    private String id;// para que el usuario al borrar su cuenta, pueda identificar su cuenta con el id y eliminarla
    private String name;
    private String surname;
    private String email;
    //NOTA: el token JWT generado para el usuario autenticado aqui se incluye en la respuesta para que el cliente lo pueda usar en futuras solicitudes autenticadas
    private String token;// El token JWT generado para el usuario autenticado aqui se incluye en la respuesta para que el cliente lo pueda usar en futuras solicitudes autenticadas

}
