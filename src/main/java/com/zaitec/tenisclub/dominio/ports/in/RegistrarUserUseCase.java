package com.zaitec.tenisclub.dominio.ports.in;

import com.zaitec.tenisclub.dominio.model.User;
//Paso 2. Puerto de entrada (Use case)
//Un **puerto de entrada** define _que puede hacer_ la aplicacion. Es una interfaz que vive en el dominio.
//Aquí tenemos que poner todas las acciones que vamos a recibir del usuario
//nombramos únicamente el metodo lo implementaremos en la capa de aplicación.
//En este caso se implementara en
// application.usecases/RegistrarUserUseCaseImpl
//En esta carpeta tendremos que crear el resto de interfaces
// de las acciones a realizar


public interface RegistrarUserUseCase {
    User crearUser(User user);
}
