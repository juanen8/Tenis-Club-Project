package com.zaitec.tenisclub.dominio.model;

import lombok.*;
//Paso 1.Modelo de dominio
//El modelo de dominio es la representacion pura de nuestra entidad. No tiene anotaciones de base de datos
//ni de ningun framework de persistencia. Solo Lombok para evitar boilerplate.
//Lombok hace los getters y setters de todas las variables de forma automática
// y constructor
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String name;
    private String surname;
    private String email;
    private String password;
    private String phone;
    private String role;    
}

