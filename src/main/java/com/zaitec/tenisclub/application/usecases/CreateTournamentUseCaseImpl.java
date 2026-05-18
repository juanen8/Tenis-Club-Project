package com.zaitec.tenisclub.application.usecases;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.CreateTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class CreateTournamentUseCaseImpl implements CreateTournamentUseCase {

    private final TournamentRepository tournamentRepository;

    public CreateTournamentUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public Tournament createTournament(Tournament tournament) {
        // Validaciones base de identidad y tipo.
        if (tournament.getName() == null || tournament.getName().isBlank()) {
            throw new TournamentBadRequestException("El nombre del torneo es obligatorio.");
        }

        if (tournament.getType() == null) {
            throw new TournamentBadRequestException("El tipo de torneo es obligatorio.");
        }

        if (tournament.getStartDate() == null) {
            throw new TournamentBadRequestException("La fecha de inicio es obligatoria.");
        }

        if (tournament.getRegistrationDeadline() == null) {
            throw new TournamentBadRequestException("La fecha limite de inscripcion es obligatoria.");
        }

        // AC2: La fecha de inicio debe ser al menos 48 horas posterior a la creación
        LocalDateTime minimum48h = LocalDateTime.now().plusHours(48);
        if (tournament.getStartDate().isBefore(minimum48h)) {
            throw new TournamentBadRequestException(
                "La fecha de inicio debe ser al menos 48 horas posterior a la fecha actual.");
        }

        if (tournament.getRegistrationDeadline().isAfter(tournament.getStartDate())) {
            throw new TournamentBadRequestException("La fecha limite de inscripcion debe ser igual o anterior al inicio del torneo.");
        }

        // Consistencia temporal de las fechas del torneo.
        if (tournament.getEndDate() != null && tournament.getStartDate().isAfter(tournament.getEndDate())) {
            throw new TournamentBadRequestException("La fecha de inicio debe ser anterior a la fecha de fin.");
        }

        if (tournament.getMaxParticipants() == null || tournament.getMaxParticipants() <= 0) {
            throw new TournamentBadRequestException("El número máximo de participantes debe ser positivo.");
        }

        if (tournament.getMinParticipants() == null || tournament.getMinParticipants() <= 0) {
            throw new TournamentBadRequestException("El número minimo de participantes debe ser positivo.");
        }

        if (tournament.getMinParticipants() > tournament.getMaxParticipants()) {
            throw new TournamentBadRequestException("El minimo de participantes no puede ser mayor que el maximo.");
        }

        // AC3: Para torneos ELIMINATORY el cupo debe ser potencia de 2
        if (!tournament.hasValidParticipantCount()) {
            throw new TournamentBadRequestException(
                "Para torneos ELIMINATORY el número de participantes debe ser potencia de 2 (8, 16, 32...).");
        }

        if (Boolean.TRUE.equals(tournament.getAutoStartWhenMinReached())) {
            // Para autoarranque inmediato usamos formato de cuadro valido sin byes.
            int min = tournament.getMinParticipants();
            if ((min & (min - 1)) != 0) {
                throw new TournamentBadRequestException(
                        "Si activas autoarranque por minimo, el minimo de participantes debe ser potencia de 2.");
            }
        }

        if (tournament.getAutoStartWhenMinReached() == null) {
            tournament.setAutoStartWhenMinReached(Boolean.TRUE);
        }

        // AC4: El estado inicial siempre es OPEN_REGISTRATION
        tournament.setStatus(TournamentStatus.OPEN_REGISTRATION);

        return tournamentRepository.save(tournament);
    }
}