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
public class Tournament {
    private String id; // Identificador único del torneo.
    private String name; // Nombre del torneo.
    private String location; // Ubicación donde se llevará a cabo el torneo.
    private LocalDateTime startDate; // Fecha y hora de inicio del torneo.
    private LocalDateTime endDate; // Fecha y hora de finalización del torneo.
    private Integer maxParticipants; // Número máximo de participantes permitidos en el torneo.
    private TournamentType type; // Tipo de torneo (por ejemplo, eliminatorio, round-robin, etc.).
    private List<Match> matches; // Lista de partidos que se jugarán en el torneo.
    private List<String> participants; // Lista de participantes en el torneo.
    private String emailParticipant; // Correo electrónico del participante.
    private List<String> prizes; // Lista de premios del torneo.
    private TournamentStatus status; // Estado del torneo.

    // Método para verificar si el número de participantes es válido para un torneo
    // eliminatorio.

    public boolean hasValidParticipantCount() {
        if (this.type == TournamentType.ELIMINATORY) {
            return maxParticipants > 0 && (maxParticipants & (maxParticipants - 1)) == 0; // Verifica si maxParticipants
                                                                                          // es una potencia de 2 (2, 4,
                                                                                          // 8, 16, etc.) para un torneo
                                                                                          // eliminatorio.
        }
        return true; // Para otros tipos de torneo, se considera válido.
    }
}