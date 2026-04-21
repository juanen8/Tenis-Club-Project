package com.zaitec.tenisclub.application.usecases;


import com.zaitec.tenisclub.dominio.exception.LoginUserException;
import com.zaitec.tenisclub.dominio.ports.in.LoginUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.dominio.model.User;
import org.springframework.stereotype.Service;

@Service
public class LoginUserUseCaseImpl implements LoginUserUseCase {

    private final UserRepository userRepository;

    public LoginUserUseCaseImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Comprobación de si el email existe o no en la base de datos
    //comprobando si así si ese usuario esta registrado o no
    @Override
    public User loginUser(String email, String password){
        //Buscamos el usuario por email, si no existe lanzamos una excepción de credenciales inválidas
        User user = userRepository.buscarPorEmail(email)
        .orElseThrow(() -> new LoginUserException("Credenciales inválidas"));
        //Si el usuario existe, comprobamos si la contraseña es correcta, si no lo es lanzamos una excepción de credenciales inválidas
        if (!user.getPassword().equals(password)) {
        throw new LoginUserException("Credenciales inválidas");
        }
        //Si el email y la contraseña son correctos, devolvemos el usuario
        return user;
    }

}
