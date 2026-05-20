package com.zaitec.tenisclub.infrastructure.in.controller;

import com.zaitec.tenisclub.dominio.model.BracketMatch;
import com.zaitec.tenisclub.dominio.model.BracketPlayer;
import com.zaitec.tenisclub.dominio.model.TournamentBracket;
import com.zaitec.tenisclub.dominio.ports.in.GetTournamentBracketUseCase;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.BracketMatchResponseDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.BracketPlayerResponseDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.TournamentBracketResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tournaments")
@Tag(name = "Tournament")
@SecurityRequirement(name = "bearerAuth")
public class TournamentBracketController {

    private static final String TBD = "TBD";

    private final GetTournamentBracketUseCase getTournamentBracketUseCase;

    public TournamentBracketController(GetTournamentBracketUseCase getTournamentBracketUseCase) {
        this.getTournamentBracketUseCase = getTournamentBracketUseCase;
    }

    @GetMapping("/{id}/bracket")
    @Operation(summary = "Obtener bracket de un torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bracket obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado")
    })
    public ResponseEntity<TournamentBracketResponseDTO> getTournamentBracket(@PathVariable String id) {
        TournamentBracket bracket = getTournamentBracketUseCase.getTournamentBracket(id);
        return ResponseEntity.ok(toResponse(bracket));
    }

    private TournamentBracketResponseDTO toResponse(TournamentBracket bracket) {
        return new TournamentBracketResponseDTO(
                bracket.getTournamentId(),
                bracket.getTournamentName(),
                bracket.getStatus(),
                toMatchResponses(bracket.getBracket())
        );
    }

    private List<BracketMatchResponseDTO> toMatchResponses(List<BracketMatch> matches) {
        if (matches == null) {
            return Collections.emptyList();
        }

        return matches.stream()
                .map(this::toMatchResponse)
                .collect(Collectors.toList());
    }

    private BracketMatchResponseDTO toMatchResponse(BracketMatch match) {
        return new BracketMatchResponseDTO(
                match.getId(),
                match.getRound(),
                match.isFinalMatch(),
                toPlayerResponse(match.getPlayer1()),
                toPlayerResponse(match.getPlayer2()),
                match.getScorePlayer1(),
                match.getScorePlayer2(),
                toPlayerResponse(match.getWinner()),
                toMatchResponses(match.getChildren())
        );
    }

    private BracketPlayerResponseDTO toPlayerResponse(BracketPlayer player) {
        if (player == null) {
            return new BracketPlayerResponseDTO(null, TBD);
        }

        return new BracketPlayerResponseDTO(
                player.getId(),
                player.getFullName() == null || player.getFullName().isBlank()
                        ? TBD
                        : player.getFullName()
        );
    }
}