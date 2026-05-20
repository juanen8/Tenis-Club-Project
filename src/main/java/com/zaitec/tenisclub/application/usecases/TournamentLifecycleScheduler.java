package com.zaitec.tenisclub.application.usecases;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStatus;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

@Component
public class TournamentLifecycleScheduler {

    private final TournamentRepository tournamentRepository;

    public TournamentLifecycleScheduler(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Scheduled(fixedDelay = 60000)
    public void processTournamentLifecycle() {
        // Se revisa periodicamente cada torneo para aplicar reglas automaticas.
        List<Tournament> tournaments = tournamentRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        for (Tournament tournament : tournaments) {
            if (tournament.getStatus() != TournamentStatus.OPEN_REGISTRATION) {
                continue;
            }

            int currentParticipants = tournament.getParticipantCount();

            LocalDateTime deadline = tournament.getRegistrationDeadline();
            boolean deadlineReached = deadline != null && !now.isBefore(deadline);
            boolean capacityReached = currentParticipants >= 64;

            if (deadlineReached || capacityReached) {
                tournament.setStatus(TournamentStatus.REGISTRATION_CLOSED);
                tournamentRepository.update(tournament);
            }
        }
    }
}
