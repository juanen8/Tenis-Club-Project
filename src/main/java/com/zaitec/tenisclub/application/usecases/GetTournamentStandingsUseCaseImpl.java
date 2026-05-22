package com.zaitec.tenisclub.application.usecases;

import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentStanding;
import com.zaitec.tenisclub.dominio.ports.in.GetTournamentStandingsUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* Esta es la clase en la que se cogen los partidos, calculamos las estadisticas y creamos la clasificación del torneo
 */

@Service
public class GetTournamentStandingsUseCaseImpl implements GetTournamentStandingsUseCase {

    private final TournamentRepository tournamentRepository;

    public GetTournamentStandingsUseCaseImpl(TournamentRepository tournamentRepository) {
        this.tournamentRepository = tournamentRepository;
    }

    @Override
    public List<TournamentStanding> getStandings(String tournamentId) {

        Tournament tournament = tournamentRepository.findById(tournamentId);        //Buscamos el torneo pasandole la id, comprobando si existe

        if (tournament == null) {
            throw new TournamentNotFoundException(
                    "Torneo con id '" + tournamentId + "' no encontrado.");
        }

        List<Match> matches = tournament.getMatches();                              //Cogemos la lista de partidos que hay en ese torneo, en caso de que no haya, devuelve vacío

        if (matches == null || matches.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, TournamentStanding> standingsMap = new HashMap<>();             //Creamos el mapa de la clasificación, para guardar las estadísticas de cada jugador

        for (Match match : matches) {                                               //Recorrer todos los partidos

            if (match.getPlayer1() == null || match.getPlayer2() == null) {
                continue;
            }

            if (match.getScorePlayer1() == null || match.getScorePlayer2() == null) {   //No contamos partidos que aun no hayan empezado
                continue;
            }

            TournamentStanding player1 = standingsMap.computeIfAbsent(              //Si el jugador no está en nuestra clasificación, lo creamos y lo añadimos partiendo de cero
                    match.getPlayer1(),
                    name -> new TournamentStanding(0, name, 0, 0, 0, 0, 0, 0)
            );

            TournamentStanding player2 = standingsMap.computeIfAbsent(
                    match.getPlayer2(),
                    name -> new TournamentStanding(0, name, 0, 0, 0, 0, 0, 0)
            );

            player1.setPlayed(player1.getPlayed() + 1);                             //Sumamos uno al número de partidos jugados, tanto al "local" como el "visitante"
            player2.setPlayed(player2.getPlayed() + 1);

            int score1 = match.getScorePlayer1();
            int score2 = match.getScorePlayer2();

            player1.setPointsScored(player1.getPointsScored() + score1);            //Sumamos los puntos anotados y recibidos por cada uno de los jugadores, los que mete uno los recibe el otro
            player1.setPointsAgainst(player1.getPointsAgainst() + score2);

            player2.setPointsScored(player2.getPointsScored() + score2);
            player2.setPointsAgainst(player2.getPointsAgainst() + score1);

            if (score1 > score2) {                                                  //Calcula quién ha ganado
                player1.setWins(player1.getWins() + 1);
                player2.setLosses(player2.getLosses() + 1);
            } else if (score2 > score1) {
                player2.setWins(player2.getWins() + 1);
                player1.setLosses(player1.getLosses() + 1);
            }

            player1.setPointDifference(                                             //Calcula la diferencia de puntos
                    player1.getPointsScored() - player1.getPointsAgainst()
            );

            player2.setPointDifference(
                    player2.getPointsScored() - player2.getPointsAgainst()
            );
        }

        List<TournamentStanding> standings = new ArrayList<>(standingsMap.values());

        standings.sort(                                                              //Ordena la clasificación tomando 1.-Victorias 2.-Diferencia de puntos (en caso de empate de victorias) 3.-Puntos anotados
                Comparator.comparingInt(TournamentStanding::getWins).reversed()
                        .thenComparingInt(TournamentStanding::getPointDifference).reversed()
                        .thenComparingInt(TournamentStanding::getPointsScored).reversed()
        );
        for (int i = 0; i < standings.size(); i++) {               //Vamos a añadir la posición de la clasificación
            standings.get(i).setPosition(i + 1);
        }

        return standings;
    }
}