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
        //Lógica de negocio, comprobaciones para guardar el user en la base de datos
        //si no las cumple se avisa de cada caso con su excepcion
        if (user.getName() == null || user.getName().isBlank()) {
            throw new RuntimeException("El nombre es obligatorio");
        }
        if (!user.getName().matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ]+$")) {
            throw new RuntimeException("El nombre no puede contener números ni caracteres especiales");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new RuntimeException("El email es obligatorio");
        }
        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new RuntimeException("El email no es válido");
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new RuntimeException("La contraseña es obligatoria");
        }
        if (!user.getPassword().matches("^(?=.*[A-Za-z])(?=.*\\d).{8,20}$")) {
            throw new RuntimeException("La contraseña debe tener al menos 8 caracteres, incluyendo letras y números");
        }
        if (user.getPhone() == null || user.getPhone().isBlank()) {
            throw new RuntimeException("El teléfono es obligatorio");
        }
        if (!user.getPhone().matches("^[0-9]{9}$")) {
            throw new RuntimeException("El teléfono debe tener 9 dígitos");
        }
        if (userRepository.buscarPorEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con el email: " + user.getEmail());
        }

        return userRepository.guardar(user);
    }
}
//e