package com.zaitec.tenisclub.infrastructure.out.persistence.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BracketMatchResponseDTO {
    private String id;
    private int round;

    @JsonProperty("isFinal")
    private boolean finalMatch;

    private BracketPlayerResponseDTO player1;
    private BracketPlayerResponseDTO player2;
    private Integer scorePlayer1;
    private Integer scorePlayer2;
    private BracketPlayerResponseDTO winner;
    private List<BracketMatchResponseDTO> children;
}