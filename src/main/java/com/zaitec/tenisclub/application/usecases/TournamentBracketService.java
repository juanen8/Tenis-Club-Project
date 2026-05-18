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
            throw new TournamentBadRequestException("Este tipo de torneo no soporta cuadro de eliminacion automatica.");
        }
    // Validacion de participantes: se requiere una lista no nula con al menos 2 jugadores.
        List<String> participants = tournament.getParticipants();
        // Para generar cruces necesitamos al menos un partido.
        if (participants == null || participants.size() < 2) {
            throw new TournamentBadRequestException("Se necesitan al menos 2 participantes para generar emparejamientos.");
        }
    // Para evitar huecos en el cuadro, exigimos potencia de 2 de participantes.
        int size = participants.size();
        if ((size & (size - 1)) != 0) {
            throw new TournamentBadRequestException("Para cuadro eliminatorio, el numero de participantes debe ser potencia de 2.");
        }

        // Clonamos y mezclamos la lista para evitar modificar el estado original de participantes.
        List<String> shuffled = new ArrayList<>(participants);
        Collections.shuffle(shuffled);

        List<Match> allMatches = new ArrayList<>();
        List<Match> previousRound = new ArrayList<>();
        List<String> availableCourtNames = resolveCourtNames();
        int courtCursor = 0;

        // Primera ronda: se asignan jugadores directamente por pares.
        // El orden de asignacion es aleatorio por el shuffle previo, no se hace sorteo manual.
        int round = 1;
        // Se itera de 2 en 2 para crear cada partido con un par de jugadores.
        for (int i = 0; i < shuffled.size(); i += 2) {// Se crea el partido con los jugadores asignados y se agrega a la ronda actual y al total de partidos.
            String assignedCourtName = pickCourtName(availableCourtNames, courtCursor++);
            Match match = new Match(// Se genera un id unico para cada partido.
                    UUID.randomUUID().toString(),// Se asignan los jugadores del par actual.
                assignedCourtName,
                    shuffled.get(i),// El marcador y el ganador se dejan nulos porque aun no se han jugado los partidos.
                    shuffled.get(i + 1),// Se asigna la ronda actual.
                    null,// El id del siguiente partido se deja nulo porque se asignara en la siguiente iteracion de rondas.
                    null,// El flag de final se asigna segun si es la ultima ronda (final) o no.
                    null,// Se asigna la ronda actual.
                    round,// El flag de final se asigna segun si es la ultima ronda (final) o no.
                    null,// Se asigna la ronda actual.
                    shuffled.size() == 2
            );
            previousRound.add(match);
            allMatches.add(match);
        }

        // Rondas siguientes: se crean partidos vacios y se enlaza cada partido anterior al siguiente.
        round++;
        while (previousRound.size() > 1) {
            List<Match> currentRound = new ArrayList<>();

            // Cada par de partidos de la ronda previa alimenta un partido nuevo.
            for (int i = 0; i < previousRound.size(); i += 2) {
                String assignedCourtName = pickCourtName(availableCourtNames, courtCursor++);
                Match nextMatch = new Match(
                        UUID.randomUUID().toString(),
                    assignedCourtName,
                        null,
                        null,
                        null,
                        null,
                        null,
                        round,
                        null,
                        previousRound.size() == 2
                );
                currentRound.add(nextMatch);
                allMatches.add(nextMatch);

                previousRound.get(i).setNextMatchId(nextMatch.getId());
                previousRound.get(i + 1).setNextMatchId(nextMatch.getId());
            }

            // Avanzamos a la siguiente ronda hasta crear la final.
            previousRound = currentRound;
            round++;
        }

        return allMatches;
    }

    private List<String> resolveCourtNames() {
        List<Court> courts = courtRepository.findAll();
        if (courts == null || courts.isEmpty()) {
            return List.of(DEFAULT_COURT_NAME);
        }

        List<String> names = courts.stream()
                .sorted((a, b) -> Integer.compare(a.getCourtNumber(), b.getCourtNumber()))
                .map(Court::getName)
                .filter(name -> name != null && !name.isBlank())
                .collect(Collectors.toList());

        if (names.isEmpty()) {
            return List.of(DEFAULT_COURT_NAME);
        }

        return names;
    }

    private String pickCourtName(List<String> courtNames, int index) {
        if (courtNames == null || courtNames.isEmpty()) {
            return DEFAULT_COURT_NAME;
        }
        return courtNames.get(index % courtNames.size());
    }
}
