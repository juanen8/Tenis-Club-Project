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
    private final StartTournamentUseCaseImpl startTournamentUseCase;

    public TournamentLifecycleScheduler(TournamentRepository tournamentRepository,
                                        StartTournamentUseCaseImpl startTournamentUseCase) {
        this.tournamentRepository = tournamentRepository;
        this.startTournamentUseCase = startTournamentUseCase;
    }

    @Scheduled(fixedDelay = 60000)
    public void processTournamentLifecycle() {
        // Se revisa periodicamente cada torneo para aplicar reglas automaticas.
        List<Tournament> tournaments = tournamentRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        for (Tournament tournament : tournaments) {
            // Solo procesamos torneos que aun no han arrancado definitivamente.
            if (tournament.getStatus() != TournamentStatus.OPEN_REGISTRATION
                    && tournament.getStatus() != TournamentStatus.REGISTRATION_CLOSED) {
                continue;
            }

            int minParticipants = tournament.getMinParticipants() != null
                    ? tournament.getMinParticipants()
                    : tournament.getMaxParticipants();
            boolean autoStart = Boolean.TRUE.equals(tournament.getAutoStartWhenMinReached());
            int currentParticipants = tournament.getParticipantCount();

            // Si el torneo llega al minimo y se configuro autoarranque, se inicia inmediatamente.
            if (autoStart && currentParticipants >= minParticipants) {
                startTournamentUseCase.startTournament(tournament.getId());
                continue;
            }

            LocalDateTime deadline = tournament.getRegistrationDeadline();
            if (deadline != null && now.isAfter(deadline)) {
                // Al superar la fecha limite, se cancela si no alcanza el minimo.
                if (currentParticipants < minParticipants) {
                    tournament.setStatus(TournamentStatus.CANCELLED);
                    tournamentRepository.update(tournament);
                    continue;
                }

                // Si alcanza el minimo al cierre, se inicia automaticamente.
                startTournamentUseCase.startTournament(tournament.getId());
            }
        }
    }
}
