package com.zaitec.tenisclub.dominio.ports.out;

import java.util.Optional;

import com.zaitec.tenisclub.dominio.model.User;
//Paso 3. Puerto de salida (Repository)
//Un **puerto de salida** define _que necesita_ el dominio del mundo exterior (en este caso, persistencia).
//Comunica nuestro dominio con la parte de base de datos
//tienes que realizar estas acciones, el como se implementa en el adaptador de salida
// en este caso el UserMongoAdapter, si utilizaramos otro tipo de base de datos
// si implementaría en el adaptador correspondiente a esa BD

public interface UserRepository {
    User guardar(User user);
    Optional<User> buscarPorEmail(String email);
    Optional<User> buscarPorId(String id);
    void eliminarPorId(String id);
}

//SOLO acceso a datos
// Debe hacer:
// guardar
// buscar
// eliminar