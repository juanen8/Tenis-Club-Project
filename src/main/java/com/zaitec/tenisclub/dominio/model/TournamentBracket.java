package com.zaitec.tenisclub.dominio.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentBracket {
    private String tournamentId;
    private String tournamentName;
    private String status;
    private List<BracketMatch> bracket;
}