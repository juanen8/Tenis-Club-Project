package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import com.zaitec.tenisclub.dominio.exception.TournamentAlreadyExistsException;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.TournamentMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.TournamentMongoRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.TournamentDocument;




@Component
// Adaptador hexagonal: traduce dominio <-> documento Mongo para torneos.
public class TournamentAdapter implements TournamentRepository {
    private final TournamentMongoRepository tournamentMongoRepository;
    private final TournamentMapper mapper;

    public TournamentAdapter(TournamentMongoRepository tournamentMongoRepository, TournamentMapper mapper) {
        this.tournamentMongoRepository = tournamentMongoRepository;
        this.mapper = mapper;
    }

    @Override
    // Guarda un torneo aplicando mapeo de dominio a documento y maneja excepciones de duplicados.
    public Tournament save(Tournament tournament) {
        try {
            TournamentDocument document = mapper.toDocument(tournament);// Mapeo de dominio a documento.

            TournamentDocument saved = tournamentMongoRepository.save(document);// Persistencia en MongoDB.

            return mapper.toDomain(saved);
        } catch (DuplicateKeyException e) {
            throw new TournamentAlreadyExistsException("Ya existe un torneo con ese nombre.");
        }
    }

    @Override
    // Busca un torneo por su ID y lo devuelve como objeto de dominio.
    public Tournament findById(String id) {
        return tournamentMongoRepository.findById(id)
                .map(mapper::toDomain)
                .orElse(null);
    }

    @Override
    // Elimina un torneo por su ID
    public void deleteById(String id) {
        tournamentMongoRepository.deleteById(id);
    }
   @Override
   // Busca un torneo por el email del participante
    public Optional<Tournament> findByEmailParticipant(String emailParticipant) {
        return tournamentMongoRepository.findByEmailParticipant(emailParticipant)
                .map(mapper::toDomain);
    }

    @Override
    // Elimina un torneo por el email del participante
    public void deleteByEmailParticipant(String emailParticipant) {
        tournamentMongoRepository.deleteByEmailParticipant(emailParticipant);
    }

    @Override
    // Verifica si existe un torneo por el email del participante
    public boolean existsByEmailParticipant(String emailParticipant) {
        return tournamentMongoRepository.existsByEmailParticipant(emailParticipant);
    }

    @Override
    // Update completo del torneo (incluye partidos embebidos).
    public void update(Tournament tournament) {
        tournamentMongoRepository.save(mapper.toDocument(tournament));
    }

    @Override
    // Consulta global para procesos automáticos como el scheduler.
    public List<Tournament> findAll() {
        return tournamentMongoRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Tournament> findByParticipantEmail(String email) {
        return tournamentMongoRepository.findByParticipantsContaining(email)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByName(String name) {
        return tournamentMongoRepository.existsByName(name);
    }

}