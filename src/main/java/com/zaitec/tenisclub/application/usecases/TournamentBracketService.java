package com.zaitec.tenisclub.application.usecases;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.zaitec.tenisclub.dominio.exception.TournamentBadRequestException;
import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentType;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;

@Component
public class TournamentBracketService {

    private static final String DEFAULT_COURT_NAME = "Pista por asignar";

    // BYE SOLO EXISTE PARA GENERAR EL CUADRO
    private static final String BYE = "BYE";

    private final CourtRepository courtRepository;

    public TournamentBracketService(CourtRepository courtRepository) {
        this.courtRepository = courtRepository;
    }

    // Esta regla define los tipos que usan arbol de eliminacion directa.
    public boolean supportsBracket(TournamentType type) {
        return type == TournamentType.ELIMINATORY
                || type == TournamentType.SINGLE_ELIMINATION
                || type == TournamentType.KNOCKOUT;
    }

    // Genera un cuadro de eliminacion directa a partir de la lista de participantes del torneo.
    public List<Match> generateEliminationBracket(Tournament tournament) {

        // Validacion de compatibilidad de formato de torneo.
        if (!supportsBracket(tournament.getType())) {
            throw new TournamentBadRequestException(
                    "Este tipo de torneo no soporta cuadro de eliminacion automatica.");
        }

        // Validacion de participantes: se requiere una lista no nula con al menos 2 jugadores.
        List<String> participants = tournament.getParticipants();

        // Para generar cruces necesitamos al menos un partido.
        if (participants == null || participants.size() < 2) {
            throw new TournamentBadRequestException(
                    "Se necesitan al menos 2 participantes para generar emparejamientos.");
        }

        // CLONAMOS PARA NO MODIFICAR PARTICIPANTS REALES
        List<String> shuffled = new ArrayList<>(participants);

        Collections.shuffle(shuffled);

        // COMPLETAMOS HASTA LA SIGUIENTE POTENCIA DE 2 CON BYES
        int targetSize = 1;

        while (targetSize < shuffled.size()) {
            targetSize *= 2;
        }

        while (shuffled.size() < targetSize) {
            shuffled.add(BYE);
        }

        // EVITAMOS QUE HAYA BYE VS BYE
        moveByes(shuffled);

        List<String> availableCourtNames = courtRepository.findAll().stream()
                .map(Court::getName)
                .filter(name -> name != null && !name.isBlank())
                .collect(Collectors.toList());

        List<Match> allMatches = new ArrayList<>();
        List<Match> previousRound = new ArrayList<>();

        int round = 1;

        for (int i = 0; i < shuffled.size(); i += 2) {

            String player1 = shuffled.get(i);
            String player2 = shuffled.get(i + 1);

            Match match = new Match(
                    UUID.randomUUID().toString(),
                    player1,
                    player2,
                    resolveCourtName(allMatches.size(), availableCourtNames),
                    null,
                    null,
                    null,
                    round,
                    null,
                    shuffled.size() == 2
            );

            // SI HAY BYE, EL GANADOR PASA DIRECTAMENTE
            if (BYE.equals(player1)) {
                match.setWinner(player2);
            }

            if (BYE.equals(player2)) {
                match.setWinner(player1);
            }

            previousRound.add(match);
            allMatches.add(match);
        }

        round++;

        while (previousRound.size() > 1) {

            List<Match> currentRound = new ArrayList<>();

            for (int i = 0; i < previousRound.size(); i += 2) {

                Match nextMatch = new Match(
                        UUID.randomUUID().toString(),
                        previousRound.get(i).getWinner(),
                        previousRound.get(i + 1).getWinner(),
                        resolveCourtName(allMatches.size(), availableCourtNames),
                        null,
                        null,
                        null,
                        round,
                        null,
                        previousRound.size() == 2
                );

                currentRound.add(nextMatch);
                allMatches.add(nextMatch);

                previousRound.get(i)
                        .setNextMatchId(nextMatch.getId());

                previousRound.get(i + 1)
                        .setNextMatchId(nextMatch.getId());
            }

            previousRound = currentRound;
            round++;
        }

        return allMatches;
    }

    // REPARTE LOS BYE PARA QUE SIEMPRE CAIGAN CONTRA UN JUGADOR
    private void moveByes(List<String> players) {

        List<String> realPlayers = new ArrayList<>();
        int byeCount = 0;

        for (String player : players) {

            if (BYE.equals(player)) {
                byeCount++;
            } else {
                realPlayers.add(player);
            }
        }

        players.clear();

        int realIndex = 0;

        while (realIndex < realPlayers.size()) {

            players.add(realPlayers.get(realIndex));
            realIndex++;

            if (byeCount > 0) {
                players.add(BYE);
                byeCount--;
            } else if (realIndex < realPlayers.size()) {
                players.add(realPlayers.get(realIndex));
                realIndex++;
            }
        }

        while (byeCount > 0) {
            players.add(BYE);
            byeCount--;
        }
    }
    private String resolveCourtName(
            int matchIndex,
            List<String> availableCourtNames) {

        if (availableCourtNames.isEmpty()) {
            return DEFAULT_COURT_NAME;
        }

        // Repartimos partidos entre pistas en modo circular para no dejar partidos sin pista.
        return availableCourtNames.get(
                matchIndex % availableCourtNames.size());
    }
}