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
    private String id; // El campo id es el identificador único del documento en MongoDB, anotado con
                       // @Id para indicar que es la clave primaria.
    @Indexed(unique = true) // Anotación para crear un índice único en el campo name, lo que garantiza que
                            // no se puedan crear pistas con el mismo nombre.
    private String name; // El campo name representa el nombre de la pista, y es único para evitar
                         // duplicados.
    private String type; // El campo type representa el tipo de pista (por ejemplo, tierra batida,
                         // hierba, etc.).
    @Field("court_number") // Anotación para mapear el campo courtNumber al nombre "court_number" en
                           // MongoDB
    private int courtNumber; // El campo courtNumber representa el número de la pista, y se mapea a
                             // "court_number" en MongoDB para seguir una convención de nombres más común en
                             // bases de datos.
}
