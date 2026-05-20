package com.zaitec.tenisclub.application.usecases;

import com.zaitec.tenisclub.dominio.exception.TournamentNotFoundException;
import com.zaitec.tenisclub.dominio.model.BracketMatch;
import com.zaitec.tenisclub.dominio.model.BracketPlayer;
import com.zaitec.tenisclub.dominio.model.Match;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.model.TournamentBracket;
import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.GetTournamentBracketUseCase;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GetTournamentBracketUseCaseImpl implements GetTournamentBracketUseCase {

    private static final String TBD = "TBD";

    private final TournamentRepository tournamentRepository;
    private final UserRepository userRepository;

    public GetTournamentBracketUseCaseImpl(TournamentRepository tournamentRepository,
                                           UserRepository userRepository) {
        this.tournamentRepository = tournamentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public TournamentBracket getTournamentBracket(String tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId);

        if (tournament == null) {
            throw new TournamentNotFoundException("Torneo con id '" + tournamentId + "' no encontrado.");
        }

        List<Match> matches = tournament.getMatches() == null
                ? Collections.emptyList()
                : tournament.getMatches()
                        .stream()
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

        Map<String, List<Match>> previousMatchesByNextId = matches.stream()
                .filter(match -> !isBlank(match.getNextMatchId()))
                .collect(Collectors.groupingBy(Match::getNextMatchId));

        List<Match> rootMatches = findRootMatches(matches);

        Map<String, BracketPlayer> playerCache = new HashMap<>();

        List<BracketMatch> bracket = rootMatches.stream()
                .map(match -> buildBracketTree(
                        match,
                        previousMatchesByNextId,
                        new HashSet<>(),
                        playerCache
                ))
                .collect(Collectors.toList());

        return new TournamentBracket(
                tournament.getId(),
                tournament.getName(),
                tournament.getStatus() != null ? tournament.getStatus().name() : null,
                bracket
        );
    }

    private List<Match> findRootMatches(List<Match> matches) {
        if (matches.isEmpty()) {
            return Collections.emptyList();
        }

        List<Match> roots = matches.stream()
                .filter(match -> match.isFinal() || isBlank(match.getNextMatchId()))
                .sorted(Comparator
                        .comparingInt(Match::getRound)
                        .reversed()
                        .thenComparing(match -> safeString(match.getId())))
                .collect(Collectors.toList());

        if (!roots.isEmpty()) {
            return roots;
        }

        int highestRound = matches.stream()
                .mapToInt(Match::getRound)
                .max()
                .orElse(0);

        return matches.stream()
                .filter(match -> match.getRound() == highestRound)
                .sorted(Comparator.comparing(match -> safeString(match.getId())))
                .collect(Collectors.toList());
    }

    private BracketMatch buildBracketTree(Match match,
                                          Map<String, List<Match>> previousMatchesByNextId,
                                          Set<String> visiting,
                                          Map<String, BracketPlayer> playerCache) {
        String matchId = match.getId();

        if (!isBlank(matchId) && visiting.contains(matchId)) {
            return toBracketMatch(match, Collections.emptyList(), playerCache);
        }

        if (!isBlank(matchId)) {
            visiting.add(matchId);
        }

        List<BracketMatch> children = Collections.emptyList();

        if (!isBlank(matchId)) {
            children = previousMatchesByNextId
                    .getOrDefault(matchId, Collections.emptyList())
                    .stream()
                    .sorted(Comparator
                            .comparingInt(Match::getRound)
                            .thenComparing(child -> safeString(child.getId())))
                    .map(child -> buildBracketTree(
                            child,
                            previousMatchesByNextId,
                            visiting,
                            playerCache
                    ))
                    .collect(Collectors.toList());
        }

        if (!isBlank(matchId)) {
            visiting.remove(matchId);
        }

        return toBracketMatch(match, children, playerCache);
    }

    private BracketMatch toBracketMatch(Match match,
                                        List<BracketMatch> children,
                                        Map<String, BracketPlayer> playerCache) {
        return new BracketMatch(
                match.getId(),
                match.getRound(),
                match.isFinal(),
                resolvePlayer(match.getPlayer1(), playerCache),
                resolvePlayer(match.getPlayer2(), playerCache),
                match.getScorePlayer1(),
                match.getScorePlayer2(),
                resolvePlayer(match.getWinner(), playerCache),
                children
        );
    }

    private BracketPlayer resolvePlayer(String rawValue, Map<String, BracketPlayer> playerCache) {
        if (isBlank(rawValue) || TBD.equalsIgnoreCase(rawValue.trim())) {
            return new BracketPlayer(null, TBD);
        }

        String value = rawValue.trim();

        if (playerCache.containsKey(value)) {
            return playerCache.get(value);
        }

        Optional<User> user = userRepository.buscarPorId(value);

        if (user.isEmpty()) {
            user = userRepository.buscarPorEmail(value);
        }

        BracketPlayer player = user
                .map(foundUser -> new BracketPlayer(
                        foundUser.getId(),
                        buildFullName(foundUser, value)
                ))
                .orElseGet(() -> new BracketPlayer(value, value));

        playerCache.put(value, player);
        return player;
    }

    private String buildFullName(User user, String fallback) {
        String name = user.getName() != null ? user.getName().trim() : "";
        String surname = user.getSurname() != null ? user.getSurname().trim() : "";
        String fullName = (name + " " + surname).trim();

        if (!fullName.isBlank()) {
            return fullName;
        }

        if (!isBlank(user.getEmail())) {
            return user.getEmail().trim();
        }

        return fallback;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isBlank();
    }

    private String safeString(String value) {
        return value == null ? "" : value;
    }
}