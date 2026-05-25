package com.zaitec.tenisclub.application.usecases;

import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.in.AutofillTournamentUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Service
public class AutofillTournamentUseCaseImpl implements AutofillTournamentUseCase {

    private final TournamentRepository tournamentRepository;

    public AutofillTournamentUseCaseImpl(
            TournamentRepository tournamentRepository) {

        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public Tournament autofill(
            String tournamentId,
            int targetParticipants) {

        Tournament tournament =
                tournamentRepository.findById(tournamentId);

        if (tournament == null) {
            throw new TournamentNotFoundException(
                    "Torneo no encontrado");
        }

        if (tournament.getStatus() != null
                && tournament.getStatus()
                != TournamentStatus.OPEN_REGISTRATION) {

            throw new TournamentBadRequestException(
                    "Solo se puede rellenar un torneo con inscripciones abiertas");
        }

        if (tournament.getParticipants() == null) {
            tournament.setParticipants(
                    new ArrayList<>());
        }

        int currentParticipants =
                tournament.getParticipants().size();

        if (targetParticipants <= currentParticipants) {
            throw new TournamentBadRequestException(
                    "El numero objetivo debe ser mayor que los participantes actuales");
        }

        if (targetParticipants > tournament.getMaxParticipants()) {
            throw new TournamentBadRequestException(
                    "No se puede superar el maximo de participantes del torneo");
        }

        for (int i = currentParticipants; i < targetParticipants; i++) {

            String generatedName =
                    "CPU_" + (i + 1);

            tournament.getParticipants()
                    .add(generatedName);
        }

        if (tournament.getParticipants().size()
                >= tournament.getMaxParticipants()) {

            tournament.setStatus(
                    TournamentStatus.REGISTRATION_CLOSED);
        }

        tournamentRepository.update(tournament);

        return tournament;
    }
}