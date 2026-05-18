package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 
Documento embebido que representa un partido dentro de un TournamentDocument.
No tiene @Document porque se embebe en el array de matches del torneo.*/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchDocument {
    private String id;
    private String courtName;
    private String player1;
    private String player2;
    private Integer scorePlayer1;
    private Integer scorePlayer2;
    private String winner;
    private int round;
    private String nextMatchId;
    private boolean isFinal;
}