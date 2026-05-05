package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;

//Paso 7 - Repositorio MongoDB (Spring Data)
//Interfaz.Hereda los métodos automaticamente de MongoBD. Crea los métodos sin implemntarlos
//la implementación se realiza en UserMongoAdapter

public interface UserMongoRepository extends MongoRepository<UserDocument, String> {
    Optional<UserDocument> findByEmail(String email);
    boolean existsByEmail(String email);
    //Interfaz para ver si coinciden email y password
    void deleteById(String id);
}
