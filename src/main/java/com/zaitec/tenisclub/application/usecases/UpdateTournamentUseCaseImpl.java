package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.UpdateTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class UpdateTournamentUseCaseImpl implements UpdateTournamentUseCase {

    private final TournamentRepository tournamentRepository;

    public UpdateTournamentUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public Tournament updateTournament(String id, Tournament updated) {
        // 1) Cargamos torneo existente para aplicar update parcial.
        Tournament tournament = tournamentRepository.findById(id);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + id + "' no encontrado.");
        }

        // Evitamos cambios estructurales cuando el torneo ya esta en estados terminales.
        if (tournament.getStatus() == TournamentStatus.IN_PROGRESS
                || tournament.getStatus() == TournamentStatus.FINISHED
                || tournament.getStatus() == TournamentStatus.CANCELLED) {
            throw new TournamentBadRequestException("No se puede editar un torneo en curso, finalizado o cancelado.");
        }

        // Actualizar campos solo si no son null
        if (updated.getName() != null && !updated.getName().isBlank()) {
            tournament.setName(updated.getName());
        }
        if (updated.getLocation() != null && !updated.getLocation().isBlank()) {
            tournament.setLocation(updated.getLocation());
        }
        if (updated.getStartDate() != null) {
            tournament.setStartDate(updated.getStartDate());
        }
        if (updated.getEndDate() != null) {
            tournament.setEndDate(updated.getEndDate());
        }
        if (updated.getRegistrationDeadline() != null) {
            tournament.setRegistrationDeadline(updated.getRegistrationDeadline());
        }
        if (updated.getMaxParticipants() != null && updated.getMaxParticipants() >= 32 && updated.getMaxParticipants() <= 64) {
            tournament.setMaxParticipants(updated.getMaxParticipants());
        }
        if (updated.getMinParticipants() != null && updated.getMinParticipants() >= 32) {
            tournament.setMinParticipants(updated.getMinParticipants());
        }
        if (updated.getAutoStartWhenMinReached() != null) {
            tournament.setAutoStartWhenMinReached(updated.getAutoStartWhenMinReached());
        }

        // 2) Revalidamos invariantes despues de mezclar cambios.
        if (tournament.getMinParticipants() != null
                && tournament.getMaxParticipants() != null
                && tournament.getMinParticipants() > tournament.getMaxParticipants()) {
            throw new TournamentBadRequestException("El minimo de participantes no puede ser mayor que el maximo.");
        }

        if (tournament.getMinParticipants() != null && tournament.getMinParticipants() < 32) {
            throw new TournamentBadRequestException("El número minimo de participantes debe ser al menos 32.");
        }

        if (tournament.getMaxParticipants() != null && (tournament.getMaxParticipants() < 32 || tournament.getMaxParticipants() > 64)) {
            throw new TournamentBadRequestException("El número máximo de participantes debe estar entre 32 y 64.");
        }

        if (tournament.getRegistrationDeadline() != null
                && tournament.getStartDate() != null
                && tournament.getRegistrationDeadline().isAfter(tournament.getStartDate())) {
            throw new TournamentBadRequestException("La fecha limite de inscripcion debe ser anterior o igual al inicio.");
        }

        tournamentRepository.update(tournament);
        return tournament;
    }
}