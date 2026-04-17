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
        UserDocument doc = mapper.toDocument(user); // convierte el dominio a documento de mongo
        UserDocument savedDoc = mongoRepository.save(doc); // guarda el documento en mongo y obtiene el documento guardado (con id generado)
        return mapper.toDomain(savedDoc); // convierte el documento guardado (con id) a dominio y lo retorna
    } //Recorrido completo: User (dominio) → mapper → UserDocument → MongoDB (save) → UserDocument guardado → mapper → User (dominio con ID)
        /*Dominio → Persistencia
        Persistencia → Base de datos
        Base de datos → Persistencia
        Persistencia → Dominio*/

    @Override
    public Optional<User> buscarPorEmail(String email) {
        return mongoRepository.findByEmail(email)
                .map(mapper::toDomain);
    }
}
