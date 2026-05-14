package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentRequestDTO {
    private String name;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer maxParticipants;
    /** Nombre del tipo de torneo (debe coincidir con TournamentType enum). */
    private String type;
    private List<String> prizes;
}