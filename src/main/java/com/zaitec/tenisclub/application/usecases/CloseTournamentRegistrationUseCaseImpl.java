package com.zaitec.tenisclub.application.usecases;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentConflictException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.CloseTournamentRegistrationUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class CloseTournamentRegistrationUseCaseImpl implements CloseTournamentRegistrationUseCase {

    private final TournamentRepository tournamentRepository;

    public CloseTournamentRegistrationUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public Tournament closeRegistration(String tournamentId) {
        // Recuperamos el torneo y validamos su existencia.
        Tournament tournament = tournamentRepository.findById(tournamentId);
        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + tournamentId + "' no encontrado.");
        }

        // Solo se puede cerrar la inscripcion desde el estado de apertura o, si ya estaba cerrada, no hacemos nada.
        if (tournament.getStatus() == TournamentStatus.REGISTRATION_CLOSED) {
            return tournament;
        }

        if (tournament.getStatus() != TournamentStatus.OPEN_REGISTRATION) {
            throw new TournamentConflictException("Solo se puede cerrar la inscripcion cuando el torneo esta en OPEN_REGISTRATION.");
        }

        // Persistimos el nuevo estado para bloquear nuevas altas.
        tournament.setStatus(TournamentStatus.REGISTRATION_CLOSED);
        tournamentRepository.update(tournament);
        return tournament;
    }
}
