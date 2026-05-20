package com.zaitec.tenisclub.dominio.model;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    // Configuracion para iniciar automaticamente al alcanzar el minimo de
    // participantes.
    private TournamentType type;
    private List<Match> matches;
    private List<String> participants;
    private String emailParticipant; // Al tener lista de participantes, esto no se si tendría lógica
    private List<String> prizes;
    private TournamentStatus status;
    //Para cumplir con AC1 esta clase al crearla tendría que tener un nivel asignado
    public boolean hasValidParticipantCount() {
        // En eliminatoria directa exigimos potencia de 2 para construir el cuadro sin
        // huecos.
        if (this.type == TournamentType.ELIMINATORY) {
            return maxParticipants > 0 && (maxParticipants & (maxParticipants - 1)) == 0;
        }
        return true;
    } // Metodo auxiliar para validar que el maximo de participantes es una potencia
      // de 2 en torneos eliminatorios.

    public int getParticipantCount() {
        // Metodo auxiliar para simplificar validaciones de minimos en casos de uso.
        return participants == null ? 0 : participants.size();
    } // Metodo auxiliar para obtener el numero actual de participantes inscritos.
}