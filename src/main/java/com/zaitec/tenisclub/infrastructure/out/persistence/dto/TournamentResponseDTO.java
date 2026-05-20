package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.zaitec.tenisclub.dominio.model.Match;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// DTO de salida para exponer datos de torneo al cliente sin acoplar entidad interna.
public class TournamentResponseDTO {
    private String id;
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
    private List<Match> matches;
    private List<String> participants;
    private List<String> prizes;
    private String status;
}