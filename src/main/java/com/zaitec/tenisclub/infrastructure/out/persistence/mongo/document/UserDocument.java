package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
<<<<<<< HEAD

import lombok.Data;
import lombok.NoArgsConstructor;

=======
//Paso 6- Documento MongoDB
//Clase que representa lo que entiende la base datos y como se guarda
//
>>>>>>> 48a4b46d0a00b494ebfd96b929d9411c5e16c4a7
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
}
