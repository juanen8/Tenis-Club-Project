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
        if (userRepository.buscarPorEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Ya existe un usuario con el email: " + user.getEmail());
        }

        return userRepository.guardar(user);
    }
}
