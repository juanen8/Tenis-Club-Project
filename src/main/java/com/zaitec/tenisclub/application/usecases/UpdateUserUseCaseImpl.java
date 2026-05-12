package com.zaitec.tenisclub.application.usecases;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.UserBadRequest;
import com.zaitec.tenisclub.dominio.exception.UserNotFoundException;
import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.UpdateUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.infrastructure.in.controller.dto.UpdateUserRequestDTO;;

@Service
public class UpdateUserUseCaseImpl implements UpdateUserUseCase {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UpdateUserUseCaseImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User updateUser(String email, UpdateUserRequestDTO request) {
        User user = userRepository.buscarPorEmail(email)
                .orElseThrow(() -> new UserNotFoundException("No existe el usuario con email: " + email));

        if (request == null || (
                (request.getName() == null || request.getName().isBlank()) &&
                (request.getSurname() == null || request.getSurname().isBlank()) &&
                (request.getPassword() == null || request.getPassword().isBlank()) &&
                (request.getPhone() == null || request.getPhone().isBlank())
        )) {
            throw new UserBadRequest("No se proporcionaron campos para actualizar");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            if (!request.getName().matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ]+(?:[ -][A-Za-zÁÉÍÓÚáéíóúÑñ]+)*$")) {
                throw new UserBadRequest("El nombre solo puede contener letras y espacios entre palabras");
            }
            user.setName(request.getName());
        }

        if (request.getSurname() != null && !request.getSurname().isBlank()) {
            if (!request.getSurname().matches("^[A-Za-zÁÉÍÓÚáéíóúÑñ]+(?:[ -][A-Za-zÁÉÍÓÚáéíóúÑñ]+)*$")) {
                throw new UserBadRequest("El apellido solo puede contener letras, espacios entre palabras y guiones");
            }
            user.setSurname(request.getSurname());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            if (!request.getPassword().matches("^(?=.*[A-ZZa-z])(?=.*\\d)(?=.*[@$!%*?&.\\-]).{8,20}$")) {
                throw new UserBadRequest("La contraseña debe tener entre 8 y 20 caracteres e incluir al menos una letra, un número y un carácter especial");
            }
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            if (!request.getPhone().matches("^\\+?[0-9]{9,15}$")) {
                throw new UserBadRequest("El teléfono debe tener entre 9 y 15 dígitos y solo puede contener números y un prefijo opcional +");
            }
            user.setPhone(request.getPhone());
        }

        return userRepository.guardar(user);
    }

    @Override
    public User findUserByEmail(String email) {// Método para buscar un usuario por email, utilizado internamente para validar la existencia del usuario antes de actualizarlo.
        return userRepository.buscarPorEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado con email: " + email));
    }
    
}
