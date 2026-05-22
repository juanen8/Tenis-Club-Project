package com.zaitec.tenisclub.dominio.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
// ---------------------------------------------
// Clase BracketPlayer
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BracketPlayer {
    private String id; // ID único para cada jugador en el cuadro del torneo.
    private String fullName; // Nombre completo del jugador.
}

// ---------------------------------------------
// Esta clase alimenta los players de BaracketMatch,
// Esta clase alimenta los players de BracketMatch,
// permitiendo almacenar el nombre completo y el ID de cada jugador en el cuadro
// del torneo.