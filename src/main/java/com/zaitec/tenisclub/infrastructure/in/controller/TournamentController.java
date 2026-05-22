package com.zaitec.tenisclub.infrastructure.in.controller;

import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.model.TournamentType;
import com.zaitec.tenisclub.dominio.ports.in.CreateTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.in.DeleteTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.in.UpdateMatchUseCase;
import com.zaitec.tenisclub.dominio.ports.in.UpdateTournamentUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.TournamentRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateMatchRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateTournamentRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.TournamentResponseDTO;
import com.zaitec.tenisclub.dominio.model.TournamentStanding;
import com.zaitec.tenisclub.dominio.ports.in.GetTournamentStandingsUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tournaments")
@Tag(name = "Tournament")
@SecurityRequirement(name = "bearerAuth")
public class TournamentController {

    private final CreateTournamentUseCase createTournamentUseCase;
    private final UpdateTournamentUseCase updateTournamentUseCase;
    private final UpdateMatchUseCase updateMatchUseCase;
    private final DeleteTournamentUseCase deleteTournamentUseCase;
    private final GetTournamentStandingsUseCase getTournamentStandingsUseCase;

    public TournamentController(CreateTournamentUseCase createTournamentUseCase,
                                UpdateTournamentUseCase updateTournamentUseCase,
                                UpdateMatchUseCase updateMatchUseCase,
                                DeleteTournamentUseCase deleteTournamentUseCase,
                                GetTournamentStandingsUseCase getTournamentStandingsUseCase) {
        this.createTournamentUseCase = createTournamentUseCase;
        this.updateTournamentUseCase = updateTournamentUseCase;
        this.updateMatchUseCase = updateMatchUseCase;
        this.deleteTournamentUseCase = deleteTournamentUseCase;
        this.getTournamentStandingsUseCase = getTournamentStandingsUseCase;
    }

    @PostMapping
    @Operation(summary = "Crear un torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Torneo creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede crear torneos")
    })
    public ResponseEntity<TournamentResponseDTO> createTournament(@RequestBody TournamentRequestDTO request) {
        Tournament tournament = new Tournament(
                null,
                request.getName(),
                request.getLocation(),
                request.getStartDate(),
                request.getEndDate(),
                request.getRegistrationDeadline(),
                request.getMaxParticipants(),
                request.getMinParticipants(),
                request.getAutoStartWhenMinReached(),
                parseTournamentType(request.getType()),
                null,
                null,
                null,
                request.getPrizes(),
                TournamentStatus.OPEN_REGISTRATION
        );

        Tournament created = createTournamentUseCase.createTournament(tournament);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Torneo actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede actualizar torneos"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado")
    })
    public ResponseEntity<TournamentResponseDTO> updateTournament(@PathVariable String id,
                                                                  @RequestBody UpdateTournamentRequestDTO request) {
        Tournament updatedTournament = new Tournament(
                null,
                request.getName(),
                request.getLocation(),
                request.getStartDate(),
                request.getEndDate(),
                null,
                request.getMaxParticipants(),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        Tournament updated = updateTournamentUseCase.updateTournament(id, updatedTournament);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PatchMapping("/{id}/matches/{mId}")
    @Operation(summary = "Registrar marcador de un partido")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Marcador actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede introducir marcadores"),
            @ApiResponse(responseCode = "404", description = "Torneo o partido no encontrado")
    })
    public ResponseEntity<TournamentResponseDTO> updateMatch(@PathVariable String id,
                                                             @PathVariable String mId,
                                                             @RequestBody UpdateMatchRequestDTO request) {
        Tournament updated = updateMatchUseCase.updateMatch(
                id,
                mId,
                request.getScorePlayer1(),
                request.getScorePlayer2()
        );
        return ResponseEntity.ok(toResponse(updated));
    }

    /*  Este endpoint muestra la clasificación de un torneo. El torneo se busca mediante la id, obtiene los partidos del torneo
        recorre todos los partidos calculando las estadísticas de cada jugador, generando así una clasificación

     */

    @GetMapping("/{id}/standings")
    @Operation(summary = "Obtener clasificación del torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Clasificación obtenida correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado")
    })
    public ResponseEntity<List<TournamentStanding>> getStandings(@PathVariable String id) {

        List<TournamentStanding> standings =
                getTournamentStandingsUseCase.getStandings(id);

        return ResponseEntity.ok(standings);
    }

    private TournamentType parseTournamentType(String type) {
        if (type == null || type.isBlank()) {
            return null;
        }

        String normalized = type.trim().toUpperCase();
        if ("ELIMINATORIA".equals(normalized)) {
            return TournamentType.ELIMINATORY;
        }

        return TournamentType.valueOf(normalized);
    }

    private TournamentResponseDTO toResponse(Tournament tournament) {
        List<Match> matches = tournament.getMatches();
        return new TournamentResponseDTO(
                tournament.getId(),
                tournament.getName(),
                tournament.getEmailParticipant(),
                tournament.getLocation(),
                tournament.getRegistrationDeadline(),
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getMinParticipants(),
                tournament.getMaxParticipants(),
                tournament.getAutoStartWhenMinReached(),
                tournament.getType() != null ? tournament.getType().name() : null,
                matches,
                tournament.getParticipants(),
                tournament.getPrizes(),
                tournament.getStatus() != null ? tournament.getStatus().name() : null
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Torneo eliminado"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede eliminar torneos"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado")
    })
    public ResponseEntity<Void> deleteTournament(@PathVariable String id) {
        deleteTournamentUseCase.deleteTournament(id);
        return ResponseEntity.noContent().build();
    }
}