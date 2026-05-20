package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TournamentBracketResponseDTO {
    private String tournamentId;
    private String tournamentName;
    private String status;
    private List<BracketMatchResponseDTO> bracket;
}