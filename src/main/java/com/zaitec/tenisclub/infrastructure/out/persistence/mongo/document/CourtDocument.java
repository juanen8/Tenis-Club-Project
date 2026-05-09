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

    @Id // Anotación de MongoDB para indicar que este campo es el identificador del
        // documento
    private String id; // Campo para almacenar el ID del documento en MongoDB
    @Indexed(unique = true) // Anotación de MongoDB para crear un índice único en el campo name, lo que
                            // garantiza que no se puedan crear pistas con el mismo nombre
    private String name; // Campo para almacenar el nombre de la pista, que debe ser único
    private String type; // Campo para almacenar el tipo de pista (por ejemplo, tierra batida, hierba,
                         // pista dura)
    @Field("court_number") // Anotación de MongoDB para mapear el campo courtNumber al nombre court_number
                           // en la base de datos, lo que mejora la legibilidad y consistencia con otros
                           // campos
    private int courtNumber; // Campo para almacenar el número de la pista, que puede ser útil para
                             // identificarla en el club.
}
