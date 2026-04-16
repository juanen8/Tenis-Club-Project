package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserMongoRepository extends MongoRepository<UserDocument, String> {
    Optional<UserDocument> findByEmail(String email);
    boolean existsByEmail(String email);
}
