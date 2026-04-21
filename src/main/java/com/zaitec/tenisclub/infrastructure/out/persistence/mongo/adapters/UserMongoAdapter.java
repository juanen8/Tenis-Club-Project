package com.zaitec.tenisclub.infrastructure.out.persistence.mongo.adapters;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.document.UserDocument;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.mappers.UserMapper;
import com.zaitec.tenisclub.infrastructure.out.persistence.mongo.repository.UserMongoRepository;

//Paso 9: Adapter (implementacion del puerto de salida)

//aqui se implementa la interfaz del infrastructure/mongo/ de dominio usando el repositorio de mongo/repository/UserMongoRepository
// y el mapper para convertir entre el dominio y el documento de mongo
//desde mongo/repository/UserMongoRepository se obtiene el documento de mongo y
// se convierte a dominio usando el mapper, y desde el dominio se convierte a
// mongo/document/Userdocument para guardarlo en mongo.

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
        UserDocument doc = mapper.toDocument(user);       // Dominio -> Documento
        UserDocument savedDoc = mongoRepository.save(doc); // Guardar en MongoDB
        return mapper.toDomain(savedDoc);                  // Documento -> Dominio
    }

    @Override
    public Optional<User> buscarPorEmail(String email) {
        return mongoRepository.findByEmail(email)
                .map(mapper::toDomain);                    // Documento -> Dominio (si existe)
    }
    @Override
    public boolean comprobarPassword(String email, String password){
        //Obtenemos de la base de datos el userDocmente con ese email
        Optional<UserDocument> doc = mongoRepository.findByEmail(email);
        //Obtenemos el password del userDoment lo compramos con la contraseña
        //proporcionada y devolvemos si coincide o no
        return (doc.get().getPassword().equals(password));
    }
    @Override
    public User loginOk(String email, String password){

        Optional<UserDocument> doc = mongoRepository.findByEmail(email);
        return mapper.toDomain(doc.get());

    }
}

