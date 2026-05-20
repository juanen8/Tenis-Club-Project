package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import lombok.Data;

@Data
public class CreateTournamentRequestDTO {
    private String name;// Obligatorio
    private String type;// Obligatorio
    private String status;// Obligatorio
    private Integer maxParticipants;// Obligatorio
    private String location;// Opcional
    private String startDate;// Obligatorio
    private String endDate;// Obligatorio
    private String[] matches;// Opcional
    private String[] participants;// Opcional
    private String[] prizes;// Opcional
    private String emailParticipant;// Opcional
}