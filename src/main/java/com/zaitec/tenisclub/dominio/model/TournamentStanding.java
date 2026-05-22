package com.zaitec.tenisclub.dominio.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentStanding {

    private int position;           //Posicion en la tabla
    private String player;          //Nombre del jugador
    private int played;             //Numero de partidos jugados
    private int wins;               //Numero de victorias
    private int losses;             //Numero de derrotas
    private int pointsScored;       //Puntos metidos
    private int pointsAgainst;      //Puntos que te meten
    private int pointDifference;    //Diferencia de puntos (los que metes - los que te meten)
}