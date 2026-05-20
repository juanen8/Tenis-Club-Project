package com.zaitec.tenisclub.dominio.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BracketMatch {
    private String id;
    private int round;
    private boolean finalMatch;
    private BracketPlayer player1;
    private BracketPlayer player2;
    private Integer scorePlayer1;
    private Integer scorePlayer2;
    private BracketPlayer winner;
    private List<BracketMatch> children;
}