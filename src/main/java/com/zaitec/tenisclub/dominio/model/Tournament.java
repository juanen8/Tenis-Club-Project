package com.zaitec.tenisclub.dominio.model;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
// Entidad de dominio del torneo con configuracion de inscripcion y estado de ejecucion.
public class Tournament {
    private String id;
    private String name;
    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime registrationDeadline;
    private Integer maxParticipants;
    private Integer minParticipants;
    private Boolean autoStartWhenMinReached;
    private TournamentType type;
    private List<Match> matches;
    private List<String> participants;
    private String emailParticipant;
    private List<String> prizes;
    private TournamentStatus status; 

    public boolean hasValidParticipantCount() {
        // En eliminatoria directa exigimos potencia de 2 para construir el cuadro sin huecos.
        if (this.type == TournamentType.ELIMINATORY) {
            return maxParticipants > 0 && (maxParticipants & (maxParticipants - 1)) == 0;
        }
        return true;
    }

    public int getParticipantCount() {
        // Metodo auxiliar para simplificar validaciones de minimos en casos de uso.
        return participants == null ? 0 : participants.size();
    }
}