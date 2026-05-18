package com.zaitec.tenisclub.dominio.model;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Tournament {
    private String id;
    private String name;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer maxParticipants;
    private TournamentType type;
    private List<Match> matches;
    private List<String> participants;
    private String emailParticipant; // Al tener lista de participantes, esto no se si tendría lógica
    private List<String> prizes;
    private TournamentStatus status; 
    //Para cumplir con AC1 esta clase al crearla tendría que tener un nivel asignado
    public boolean hasValidParticipantCount() {
        if (this.type == TournamentType.ELIMINATORY) {
            return maxParticipants > 0 && (maxParticipants & (maxParticipants - 1)) == 0;
        }
        return true;
    }
}