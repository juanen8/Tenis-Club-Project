package com.zaitec.tenisclub.application.usecases;

//import com.zaitec.tenisclub.dominio.exception.UserAlreadyExistsException;
import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.RegistrarUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class RegistrarUserUseCaseImpl implements RegistrarUserUseCase {

    private final UserRepository userRepository;

    public RegistrarUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User crearUser(User user) {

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

        if (!user.getPassword().matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,20}$")) {
            throw new RuntimeException("La contraseña debe tener al menos 8 caracteres y máximo 20, incluyendo letras y números");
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
