package com.zaitec.tenisclub.dominio.model; // Clase que representa el cuadro de un torneo de tenis, incluyendo su ID, nombre, estado y los partidos del cuadro.

// Importaciones necesarias para la clase.

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentBracket { // Clase que representa el cuadro de un torneo de tenis, incluyendo su ID,
                                 // nombre, estado y los partidos del cuadro.

    private String tournamentId; // El ID del torneo al que pertenece el cuadro.
    private String tournamentName; // El nombre del torneo al que pertenece el cuadro.
    private String status; // El estado del torneo al que pertenece el cuadro (por ejemplo, "en curso",
                           // "finalizado", etc.).
    private List<BracketMatch> bracket; // La lista de partidos que conforman el cuadro del torneo, representados por
                                        // objetos de la clase BracketMatch.

}