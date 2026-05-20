package com.zaitec.tenisclub.dominio.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/* 
Representa un partido dentro de un torneo.
Contiene la información de los jugadores, el marcador y la lógica de bracket.*/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Match {
    private String id;
    private String player1;
    private String player2;
    private String courtName;
    private Integer scorePlayer1;
    private Integer scorePlayer2;
    private String winner;
    private int round;
    /* ID del partido al que avanza el ganador (bracket). Null si es la final. */
    private String nextMatchId;
    /** true si este partido es la final del torneo. */
    private boolean isFinal;
}