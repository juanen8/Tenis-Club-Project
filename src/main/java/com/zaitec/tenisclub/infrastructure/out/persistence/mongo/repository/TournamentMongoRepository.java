package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.TournamentDocument;

public interface TournamentMongoRepository extends MongoRepository<TournamentDocument, String> {
    Optional<TournamentDocument> findByEmailParticipant(String emailParticipant);
    void deleteByEmailParticipant(String emailParticipant);
    boolean existsByEmailParticipant(String emailParticipant);

    // Devuelve todos los torneos donde el email esté dentro de la lista 'participants'
    List<TournamentDocument> findByParticipantsContaining(String email);

    @Override
        List<TournamentDocument> findAll();

    boolean existsByName(String name);
}