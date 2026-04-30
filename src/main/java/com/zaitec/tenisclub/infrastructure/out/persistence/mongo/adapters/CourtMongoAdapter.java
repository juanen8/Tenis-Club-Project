package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.zaitec.tenisclub.dominio.model.Court;
import com.zaitec.tenisclub.dominio.ports.out.CourtRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.CourtDocument;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.CourtMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.CourtMongoRepository;

//Paso 9: Adapter (implementacion del puerto de salida)

//aqui se implementa la interfaz del infrastructure/mongo/ de dominio usando el repositorio de mongo/repository/UserMongoRepository
// y el mapper para convertir entre el dominio y el documento de mongo
//desde mongo/repository/UserMongoRepository se obtiene el documento de mongo y
// se convierte a dominio usando el mapper, y desde el dominio se convierte a
// mongo/document/Userdocument para guardarlo en mongo.

@Component
public class CourtMongoAdapter implements CourtRepository {

    private final CourtMongoRepository mongoRepository;
    private final CourtMapper mapper;

    public CourtMongoAdapter(CourtMongoRepository mongoRepository, CourtMapper mapper) {
        this.mongoRepository = mongoRepository;
        this.mapper = mapper;
    }

    @Override
    public Court guardar(Court court) {
        CourtDocument doc = mapper.toDocument(court);       // Dominio -> Documento
        CourtDocument savedDoc = mongoRepository.save(doc); // Guardar en MongoDB
        return mapper.toDomain(savedDoc);                  // Documento -> Dominio
    }

    @Override
    public Optional<Court> buscarPorNombre(String name) {
        return mongoRepository.findByName(name)
                .map(mapper::toDomain);                    // Documento -> Dominio (si existe)
    }

    @Override
    public List<Court> findAll() {
        return mongoRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Court> findById(String id) {
        // Buscamos por id en Mongo y convertimos a dominio si existe
        return mongoRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public void eliminar(String id) {
        // Eliminamos directamente por id en Mongo
        mongoRepository.deleteById(id);
    }
}
