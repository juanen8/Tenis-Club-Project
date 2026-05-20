package com.zaitec.tenisclub.infrastructure.in.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.model.TournamentType;
import com.zaitec.tenisclub.dominio.ports.in.CloseTournamentRegistrationUseCase;
import com.zaitec.tenisclub.dominio.ports.in.CreateTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.in.DeleteTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.in.GenerateTournamentBracketUseCase;
import com.zaitec.tenisclub.dominio.ports.in.StartTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.in.UpdateMatchUseCase;
import com.zaitec.tenisclub.dominio.ports.in.UpdateTournamentUseCase;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.TournamentRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateMatchRequestDTO;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateTournamentRequestDTO;
import com.zaitec.tenisclub.infrastructure.out.persistence.dto.TournamentResponseDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/tournaments")
@Tag(name = "Tournament")
@SecurityRequirement(name = "bearerAuth")
// Controlador HTTP de administracion de torneos.
public class TournamentController {

    private final CreateTournamentUseCase createTournamentUseCase;
    private final UpdateTournamentUseCase updateTournamentUseCase;
    private final UpdateMatchUseCase updateMatchUseCase;
    private final CloseTournamentRegistrationUseCase closeTournamentRegistrationUseCase;
    private final StartTournamentUseCase startTournamentUseCase;
    private final GenerateTournamentBracketUseCase generateTournamentBracketUseCase;
    private final DeleteTournamentUseCase deleteTournamentUseCase;

    public TournamentController(CreateTournamentUseCase createTournamentUseCase,
                                UpdateTournamentUseCase updateTournamentUseCase,
                                UpdateMatchUseCase updateMatchUseCase,
                                CloseTournamentRegistrationUseCase closeTournamentRegistrationUseCase,
                                StartTournamentUseCase startTournamentUseCase,
                                GenerateTournamentBracketUseCase generateTournamentBracketUseCase,
                                DeleteTournamentUseCase deleteTournamentUseCase) {
        this.createTournamentUseCase = createTournamentUseCase;
        this.updateTournamentUseCase = updateTournamentUseCase;
        this.updateMatchUseCase = updateMatchUseCase;
        this.closeTournamentRegistrationUseCase = closeTournamentRegistrationUseCase;
        this.startTournamentUseCase = startTournamentUseCase;
        this.generateTournamentBracketUseCase = generateTournamentBracketUseCase;
        this.deleteTournamentUseCase = deleteTournamentUseCase;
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
        // Construimos el agregado de dominio desde el DTO para centralizar validaciones en caso de uso.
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

        // El caso de uso aplica todas las reglas de negocio del alta.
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
        // Update parcial: solo se aplican campos informados desde el DTO.
        Tournament updatedTournament = new Tournament(
                null,
                request.getName(),
                request.getLocation(),
                request.getStartDate(),
                request.getEndDate(),
                request.getRegistrationDeadline(),
                request.getMaxParticipants(),
                request.getMinParticipants(),
                request.getAutoStartWhenMinReached(),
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
        // Se delega al caso de uso para validar estado, jugadores y promocion del ganador.
        Tournament updated = updateMatchUseCase.updateMatch(
                id,
                mId,
                request.getScorePlayer1(),
                request.getScorePlayer2()
        );
        return ResponseEntity.ok(toResponse(updated));
    }

    @PostMapping("/{id}/registration/close")
    @Operation(summary = "Cerrar inscripciones de un torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inscripciones cerradas"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede cerrar inscripciones"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado"),
            @ApiResponse(responseCode = "409", description = "Estado no valido para cerrar inscripcion")
    })
    public ResponseEntity<TournamentResponseDTO> closeRegistration(@PathVariable String id) {
        Tournament updated = closeTournamentRegistrationUseCase.closeRegistration(id);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Iniciar torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Torneo iniciado"),
            @ApiResponse(responseCode = "400", description = "No cumple reglas de inicio"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede iniciar torneos"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado"),
            @ApiResponse(responseCode = "409", description = "Estado no valido para iniciar")
    })
    public ResponseEntity<TournamentResponseDTO> startTournament(@PathVariable String id) {
        Tournament updated = startTournamentUseCase.startTournament(id);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PostMapping("/{id}/bracket/generate")
    @Operation(summary = "Generar emparejamientos del torneo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Emparejamientos generados"),
            @ApiResponse(responseCode = "400", description = "Datos de participantes no validos"),
            @ApiResponse(responseCode = "401", description = "No autenticado"),
            @ApiResponse(responseCode = "403", description = "Solo ADMIN puede generar emparejamientos"),
            @ApiResponse(responseCode = "404", description = "Torneo no encontrado"),
            @ApiResponse(responseCode = "409", description = "Estado no valido para generar cuadro")
    })
    public ResponseEntity<TournamentResponseDTO> generateBracket(@PathVariable String id) {
        Tournament updated = generateTournamentBracketUseCase.generateBracket(id);
        return ResponseEntity.ok(toResponse(updated));
    }

    private TournamentType parseTournamentType(String type) {
        // Normalizamos alias en castellano para mantener compatibilidad con clientes existentes.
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
        // Mapeo explicito de dominio a DTO de salida para no exponer entidad interna.
        List<Match> matches = tournament.getMatches();
        return new TournamentResponseDTO(
                tournament.getId(),
                tournament.getName(),
                tournament.getEmailParticipant(),
                tournament.getLocation(),
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getRegistrationDeadline(),
                tournament.getMaxParticipants(),
                tournament.getMinParticipants(),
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