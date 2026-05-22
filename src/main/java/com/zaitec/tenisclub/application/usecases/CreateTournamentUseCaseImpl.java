package com.zaitec.tenisclub.application.usecases;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentAlreadyExistsException;
import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.CreateTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor // Sustituye el constructor manual de forma limpia
public class CreateTournamentUseCaseImpl implements CreateTournamentUseCase {

    private final TournamentRepository tournamentRepository;

    @Override
    public Tournament createTournament(Tournament tournament) {
        // Validaciones base de identidad y tipo.
        if (tournament.getName() == null || tournament.getName().isBlank()) {
            throw new TournamentBadRequestException("El nombre del torneo es obligatorio.");
        }

        // Normalización del nombre para evitar duplicados por diferencias de mayúsculas o espacios.
        String normalizedName = tournament.getName()
                .trim()
                .toLowerCase();

        tournament.setName(normalizedName);

        // No se pueden crear torneos con el mismo nombre.
        if (tournamentRepository.existsByName(tournament.getName())) {
            throw new TournamentAlreadyExistsException("Ya existe un torneo con ese nombre.");
        }

        if (tournament.getType() == null) {
                    throw new TournamentBadRequestException("El tipo de torneo es obligatorio.");
                }
        if (tournament.getLocation() == null || tournament.getLocation().isBlank()) {
            throw new TournamentBadRequestException("La ubicación del torneo es obligatoria.");
        }

        if (tournament.getStartDate() == null) {
            throw new TournamentBadRequestException("La fecha de inicio es obligatoria.");
        }

        if (tournament.getEndDate() == null) {
            throw new TournamentBadRequestException("La fecha de fin es obligatoria.");
        }

        if (tournament.getRegistrationDeadline() == null) {
            throw new TournamentBadRequestException("La fecha límite de inscripción es obligatoria.");
        }

        // AC2: La fecha de inicio debe ser al menos 48 horas posterior a la creación
        LocalDateTime minimum48h = LocalDateTime.now().plusHours(48);
        if (tournament.getStartDate().isBefore(minimum48h)) {
            throw new TournamentBadRequestException(
                "La fecha de inicio debe ser al menos 48 horas posterior a la fecha actual.");
        }

        if (tournament.getRegistrationDeadline().isAfter(tournament.getStartDate())) {
            throw new TournamentBadRequestException("La fecha límite de inscripción debe ser igual o anterior al inicio del torneo.");
        }

        // Consistencia temporal de las fechas del torneo.
        if (tournament.getStartDate().isAfter(tournament.getEndDate())) {
            throw new TournamentBadRequestException("La fecha de inicio debe ser anterior a la fecha de fin.");
        }

        // CORREGIDO: Rangos coherentes de participantes (permitiendo lógica de brackets de tenis comunes: 8, 16, 32, 64)
        if (tournament.getMaxParticipants() == null || tournament.getMaxParticipants() < 8 || tournament.getMaxParticipants() > 64) {
            throw new TournamentBadRequestException("El número máximo de participantes debe estar entre 8 y 64.");
        }

        if (tournament.getMinParticipants() == null || tournament.getMinParticipants() < 4) {
            throw new TournamentBadRequestException("El número mínimo de participantes debe ser al menos 4.");
        }

        if (tournament.getMinParticipants() > tournament.getMaxParticipants()) {
            throw new TournamentBadRequestException("El mínimo de participantes no puede ser mayor que el máximo.");
        }

        // AC3: Para torneos ELIMINATORY el cupo debe ser potencia de 2 (Lógica delegada al modelo de Dominio)
        if (!tournament.hasValidParticipantCount()) {
            throw new TournamentBadRequestException(
                "Para torneos ELIMINATORY el número máximo de participantes debe ser potencia de 2 (8, 16, 32 o 64).");
        }

        if (tournament.getAutoStartWhenMinReached() == null) {
            tournament.setAutoStartWhenMinReached(Boolean.FALSE);
        }

        // AC4: El estado inicial siempre es OPEN_REGISTRATION
        tournament.setStatus(TournamentStatus.OPEN_REGISTRATION);

        return tournamentRepository.save(tournament);
    }
}