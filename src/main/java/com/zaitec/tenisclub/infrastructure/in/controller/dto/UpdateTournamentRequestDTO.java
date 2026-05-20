package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
// DTO para actualizacion parcial de torneo.
public class UpdateTournamentRequestDTO {
    private String name;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime registrationDeadline;
    private Integer maxParticipants;
    private Integer minParticipants;
    private Boolean autoStartWhenMinReached;
}