package com.zaitec.tenisclub.application.usecases;

//import com.zaitec.tenisclub.dominio.exception.UserAlreadyExistsException;
import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
//Paso 4 - Implementacion del caso de uso
//El service dice a Spring que cree un objeto de esta clase al arrancar la aplicacíon
//Implementa el interfaz RegistrarUserUseCase
//para hacer el override de crearUser, haceos la implementación
//hacemos una variable UserRepository para poder comunicar lo que tenemos que
//utilizar en la base de datos, pero no el como, eso es en el
//UserMongoAdapter.
//En esta carpeta tendremos que crear todos los demás casos de uso
@Service
public class RegistrarUserUseCaseImpl implements RegistrarUserUseCase {

    private final UserRepository userRepository;

    public RegistrarUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /*Esta es nuestra logica de negocio
    Para respetar el contrato de APIS, el name, email, password y phone son obligatorios, el email debe tener un formato valido y no puede repetirse en la base de datos, el name solo puede contener letras
    */
    @Override
    public User crearUser(User user) {
        
        if (user.getName() == null || user.getName().isBlank()) {
            throw new RuntimeException("El nombre es obligatorio");
        }
     
        if (!user.getName().matches ("^[A-Za-zÁÉÍÓÚáéíóúÑñ]+$")) {
            throw new RuntimeException("El nombre solo puede contener letras");
        }

        if (user.getEmail() == null || user.getEmail().isBlank()) {
                throw new RuntimeException("El email es obligatorio");
            }

        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                throw new RuntimeException("El email no tiene un formato válido");
            }

        if (user.getPassword() == null || user.getPassword().isBlank()) {
                throw new RuntimeException("La contraseña es obligatoria");
            }
            
        if (!user.getPassword().matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,20}$")) {
                throw new RuntimeException("La contraseña debe tener al menos 8 caracteres, incluyendo letras y números");
            }

        if (user.getPhone() == null || user.getPhone().isBlank()) {
                throw new RuntimeException("El teléfono es obligatorio");
            }

        if (!user.getPhone().matches("^[0-9]{9}$")) {
                throw new RuntimeException("El teléfono debe tener 9 dígitos ");
            }

        if (userRepository.buscarPorEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con el email: " + user.getEmail());
        }
       
        return userRepository.guardar(user);
    }
}
