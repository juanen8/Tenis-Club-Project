package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
//Paso 6- Documento MongoDB
//Clase que representa lo que entiende la base datos y como se guarda
//
@Document(collection = "users")
@Data
@NoArgsConstructor
public class UserDocument {

    @Id
    private String id;
    private String name;
    private String surname;
    @Indexed(unique = true)
    private String email;
    private String password;
    private String phone;
    private String role;
}
