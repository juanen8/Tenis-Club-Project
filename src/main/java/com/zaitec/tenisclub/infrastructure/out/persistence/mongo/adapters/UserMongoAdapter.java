package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.UserMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.UserMongoRepository;

//Paso 7: Repositorio de MongoDB

//aqui se implementa la interfaz del repositorio de dominio usando el repositorio de mongo y el mapper para convertir entre el dominio y el documento de mongo
//desde UserMongoRepository se obtiene el documento de mongo y se convierte a dominio usando el mapper, y desde el dominio se convierte a documento para guardarlo en mongo

@Component
public class UserMongoAdapter implements UserRepository {

    private final UserMongoRepository mongoRepository;
    private final UserMapper mapper;

    public UserMongoAdapter(UserMongoRepository mongoRepository, UserMapper mapper) {
        this.mongoRepository = mongoRepository;
        this.mapper = mapper;
    }

    @Override
    public User guardar(User user) {
        UserDocument doc = mapper.toDocument(user);
        UserDocument savedDoc = mongoRepository.save(doc);
        return mapper.toDomain(savedDoc);
    }

    @Override
    public Optional<User> buscarPorEmail(String email) {
        return mongoRepository.findByEmail(email)
                .map(mapper::toDomain);
    }
}
