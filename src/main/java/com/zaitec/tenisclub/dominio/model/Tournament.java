package com.zaitec.tenisclub.dominio.model; // Modelo de dominio que representa un torneo de tenis.

// Importaciones necesarias para el modelo de dominio del torneo.

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// Modelo de dominio que representa un torneo de tenis.

@Data
@NoArgsConstructor
@AllArgsConstructor
// Entidad de dominio del torneo con configuracion de inscripcion y estado de
// ejecucion.
public class Tournament {
    private String id;
    private String name;
    private String location;
    // Location se mapea a courtName en Mongo para mantener consistencia con el
    // modelo de dominio.
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private LocalDateTime registrationDeadline;
    // Para simplificar la gestion de inscripciones,
    // se asume que el torneo se cierra automaticamente
    // al alcanzar el maximo de participantes.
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
        // En eliminatoria directa exigimos potencia de 2 para construir el cuadro sin
        // huecos.
        if (this.type == TournamentType.ELIMINATORY) {
            return maxParticipants > 0 && (maxParticipants & (maxParticipants - 1)) == 0; // Verifica si maxParticipants
                                                                                          // es una potencia de 2 (2, 4,
                                                                                          // 8, 16, etc.) para un torneo
                                                                                          // eliminatorio.
        }
        return true;
    } // Metodo auxiliar para validar que el maximo de participantes es una potencia
      // de 2 en torneos eliminatorios.

    public int getParticipantCount() {
        // Metodo auxiliar para simplificar validaciones de minimos en casos de uso.
        return participants == null ? 0 : participants.size();
    } // Metodo auxiliar para obtener el numero actual de participantes inscritos.
}