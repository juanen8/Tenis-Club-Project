package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.UserMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.UserMongoRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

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
