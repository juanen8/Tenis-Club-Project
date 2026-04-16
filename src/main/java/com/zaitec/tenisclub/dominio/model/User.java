package com.zaitec.tenisclub.dominio.model;

<<<<<<< HEAD
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

=======
import lombok.*;
//Paso 1.Modelo de dominio
//El modelo de dominio es la representacion pura de nuestra entidad. No tiene anotaciones de base de datos
//ni de ningun framework de persistencia. Solo Lombok para evitar boilerplate.
//Lombok hace los getters y setters de todas las variables de forma automática
// y constructor
>>>>>>> 48a4b46d0a00b494ebfd96b929d9411c5e16c4a7
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String name;//Obligatorio
    private String surname;
    private String email;//Obligatorio y que no se repita el mismo email en la base de datos
    private String password;//Obligatorio
    private String phone;// Obligatorio
    private String role;
}

