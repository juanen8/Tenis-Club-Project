package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;
import lombok.NoArgsConstructor;

//Paso 6- Documento MongoDB
//Clase que representa lo que entiende la base datos y como se guarda
//
//En este caso, es una clase con anotaciones de MongoDB (@Document) que representa un usuario. Tiene los mismos campos que el modelo de dominio, pero con anotaciones específicas de MongoDB para indicar cómo se debe guardar en la base de datos. Por ejemplo, el campo email tiene la anotación @Indexed(unique = true) para indicar que debe ser único en la base de datos. El campo id tiene la anotación @Id para indicar que es el identificador del documento en MongoDB.
@Document(collection = "bookings")
@CompoundIndex( // Índice compuesto para garantizar la unicidad de las reservas por pista, fecha y hora
    name = "uq_booking_court_date_time",// Nombre del índice
    def = "{'courtName': 1, 'date': 1, 'startTime': 1}",// Campos que forman el índice compuesto (courtName, date, startTime)
    unique = true// Indica que el índice debe ser único, lo que garantiza que no se puedan crear reservas solapadas para la misma pista, fecha y hora
)
@Data
@NoArgsConstructor
public class BookingDocument {

    @Id
    private String id;
    private String courtName;
    private String userEmail;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String status;
}


// 2. BASE DE DATOS (externo a ti)

// Esto se lo tienes que pasar a ellos:

// ALTER TABLE booking
// ADD CONSTRAINT uq_booking_court_date_time
// UNIQUE (court_id, date, start_time);

// ✔️ ESTE es el verdadero bloqueo del solapamiento