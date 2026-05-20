package com.zaitec.tenisclub.infrastructure.in.controller.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
// DTO para alta de torneo desde API.
public class TournamentRequestDTO {
    @NotBlank
    private String name;
    @NotBlank
    private String location;
    @NotNull
    private LocalDateTime startDate;
    @NotNull
    private LocalDateTime endDate;
    @NotNull
    private LocalDateTime registrationDeadline;
    @NotNull
    @Min(32)
    @Max(64)
    private Integer maxParticipants;
    @NotNull
    @Min(32)
    private Integer minParticipants;
    private Boolean autoStartWhenMinReached;
    /** Nombre del tipo de torneo (debe coincidir con TournamentType enum). */
    @NotBlank
    private String type;
    private List<String> prizes;
}