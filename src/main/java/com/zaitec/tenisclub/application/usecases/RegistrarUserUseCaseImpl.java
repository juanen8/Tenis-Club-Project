package com.zaitec.tenisclub.application.usecases;

//import com.zaitec.tenisclub.dominio.exception.UserAlreadyExistsException;
import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import org.springframework.stereotype.Service;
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

    @Override
    public User crearUser(User user) {
        if (userRepository.buscarPorEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con el email: " + user.getEmail());
        }

        return userRepository.guardar(user);
    }
}
