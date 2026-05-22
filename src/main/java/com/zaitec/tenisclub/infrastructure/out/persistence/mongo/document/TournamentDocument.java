package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "tournaments")
@Data
@AllArgsConstructor
@NoArgsConstructor
// Documento Mongo de torneo. Se mantiene alineado con el modelo de dominio.
public class TournamentDocument {
    @Id
    private String id;
    @Indexed(unique = true) // Índice único para evitar duplicados por nombre.
    private String name;
    private String emailParticipant;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime registrationDeadline;
    private Integer maxParticipants;
    private Integer minParticipants;
    private Boolean autoStartWhenMinReached;
    private String type;
    private List<MatchDocument> matches;
    private List<String> participants;
    private List<String> prizes;
    private String status;
}