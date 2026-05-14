package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import com.zaitec.tenisclub.dominio.model.Match;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TournamentResponseDTO {
    private String id;
    private String name;
    private String emailParticipant;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer maxParticipants;
    private String type;
    private List<Match> matches;
    private List<String> participants;
    private List<String> prizes;
    private String status;
}