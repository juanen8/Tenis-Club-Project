package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.TournamentDocument;
import org.springframework.stereotype.Component;
import com.zaitec.tenisclub.dominio.model.Tournament;
import com.zaitec.tenisclub.dominio.ports.out.TournamentRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.TournamentMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.TournamentMongoRepository;

import java.util.List;
import java.util.Optional;



@Component
public class TournamentAdapter implements TournamentRepository {
    private final TournamentMongoRepository tournamentMongoRepository;
    private final TournamentMapper mapper;

    public TournamentAdapter(TournamentMongoRepository tournamentMongoRepository, TournamentMapper mapper) {
        this.tournamentMongoRepository = tournamentMongoRepository;
        this.mapper = mapper;
    }

    @Override
    // Guarda un torneo en el repositorio
    public Tournament save(com.zaitec.tenisclub.dominio.model.Tournament tournament) {
        return mapper.toDomain(tournamentMongoRepository.save(mapper.toDocument(tournament)));
    }

    @Override
    // Busca un torneo por su ID
    public com.zaitec.tenisclub.dominio.model.Tournament findById(String id) {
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
    public void update(Tournament tournament) {
        tournamentMongoRepository.save(mapper.toDocument(tournament));
    }
    @Override
    public List<Tournament> findByParticipantEmail(String email) {
        // Buscamos los documentos técnicos en MongoDB donde el email esté dentro de la lista 'participants'
        //Los transformamos a objetos de Dominio usando tu mapper
        return tournamentMongoRepository.findByParticipantsContaining(email)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }



}