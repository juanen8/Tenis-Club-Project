package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;
import lombok.NoArgsConstructor;

//Paso 6- Documento MongoDB
//Clase que representa lo que entiende la base datos y como se guarda
//
//En este caso, es una clase con anotaciones de MongoDB (@Document) que representa un usuario. Tiene los mismos campos que el modelo de dominio, pero con anotaciones específicas de MongoDB para indicar cómo se debe guardar en la base de datos. Por ejemplo, el campo email tiene la anotación @Indexed(unique = true) para indicar que debe ser único en la base de datos. El campo id tiene la anotación @Id para indicar que es el identificador del documento en MongoDB.
@Document(collection = "courts")
@Data
@NoArgsConstructor
public class CourtDocument {

    @Id
    private String id;
    @Indexed(unique = true)
    private String name;
    private String type;
    @Field("court_number")
    private int courtNumber;
}
