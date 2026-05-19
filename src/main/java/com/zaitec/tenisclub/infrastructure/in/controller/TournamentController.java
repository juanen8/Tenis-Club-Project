package com.zaitec.tenisclub.infrastructure.in.controller;

import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.model.TournamentType;
import com.zaitec.tenisclub.dominio.ports.in.*;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.TournamentRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateMatchRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateTournamentRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.TournamentResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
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
    private final JoinTournamentUseCase joinTournamentUseCase;
    private final LeaveTournamentUseCase leaveTournamentUseCase;
    private final GetUserTournamentUseCase getUserTournamentUseCase;

    public TournamentController(CreateTournamentUseCase createTournamentUseCase,
                                UpdateTournamentUseCase updateTournamentUseCase,
                                UpdateMatchUseCase updateMatchUseCase,
                                DeleteTournamentUseCase deleteTournamentUseCase,
                                JoinTournamentUseCase joinTournamentUseCase,
                                LeaveTournamentUseCase leaveTournamentUseCase,
                                GetUserTournamentUseCase getUserTournamentUseCase) {
        this.createTournamentUseCase = createTournamentUseCase;
        this.updateTournamentUseCase = updateTournamentUseCase;
        this.updateMatchUseCase = updateMatchUseCase;
        this.deleteTournamentUseCase = deleteTournamentUseCase;
        this.joinTournamentUseCase = joinTournamentUseCase;
        this.leaveTournamentUseCase = leaveTournamentUseCase;
        this.getUserTournamentUseCase = getUserTournamentUseCase;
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
                request.getMaxParticipants(),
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
                request.getMaxParticipants(),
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
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getMaxParticipants(),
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

    @PostMapping("/{id}/join")
    @Operation(summary = "Inscribirse en un torneo (Socio)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inscripción realizada"),
            @ApiResponse(responseCode = "401", description = "No autentificado"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado"),
            @ApiResponse(responseCode = "409", description = "Torneo lleno")

    })
    public ResponseEntity<TournamentResponseDTO> joinTournament(@PathVariable String id, Principal principal) {
        // El email del usuario se obtiene del token de autenticación
        String userEmail = principal.getName();
        //Ejecutamos la lógica para comprobar la posible inscripción
        Tournament tournament = joinTournamentUseCase.join(id, userEmail);

        return ResponseEntity.ok(toResponse(tournament));
    }

    @DeleteMapping("/{id}/leave")
    @Operation(summary = "Darse de baja del torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Baja realizada"),
            @ApiResponse(responseCode = "401", description = "No autentificado"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado"),
            @ApiResponse(responseCode = "400", description = "El usuario no está inscrito en el torneo")
    })
    public ResponseEntity<TournamentResponseDTO> leaveTournament(@PathVariable String id, Principal principal) {
        // Sacamos el email del token de forma segura
        String userEmail = principal.getName();
        // Ejecutamos la lógica de baja del torneo, que validará que el usuario esté inscrito y que el torneo no haya comenzado
        Tournament tournament = leaveTournamentUseCase.leave(id, userEmail);
        // Devolvemos el torneo actualizado usando tu método toResponse
        return ResponseEntity.ok(toResponse(tournament));
    }

    @GetMapping("/my-history")
    @Operation(summary = "Ver historial de torneos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Historial obtenido correctamente"),
            @ApiResponse(responseCode = "401", description = "No autenticado")
    })
    public ResponseEntity<List<TournamentResponseDTO>> getUserTournamentHistory(Principal principal) {
        // 1. Obtenemos el email del token (Seguridad)
        String userEmail = principal.getName();
        // 2. Obtenemos los torneos del dominio
        List<Tournament> history = getUserTournamentUseCase.getUserTournaments(userEmail);
        // 3. Convertimos a DTO usando
        List<TournamentResponseDTO> response = history.stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(response);
    }

}
