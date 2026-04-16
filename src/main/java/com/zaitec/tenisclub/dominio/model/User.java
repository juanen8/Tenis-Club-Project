package com.zaitec.tenisclub.dominio.model;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String name; //Obligatorio
    private String surname; 
    private String email; //Obligatorio y no repetido
    private String password; //Obligatorio
    private String phone; //Obligatorio
    private String role;
}

//hola