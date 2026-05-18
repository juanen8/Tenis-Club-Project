package com.zaitec.tenisclub.application.usecases;


import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.zaitec.tenisclub.dominio.exception.LoginUserException;
import com.zaitec.tenisclub.dominio.model.User;
import com.zaitec.tenisclub.dominio.ports.in.LoginUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;
import com.zaitec.tenisclub.infrastructure.security.JwtService;

@Service
public class LoginUserUseCaseImpl implements LoginUserUseCase {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public LoginUserUseCaseImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtService = new JwtService(); // Inicializamos el servicio de JWT para generar tokens
        this.passwordEncoder = passwordEncoder;
    }

    // Comprobación de si el email existe o no en la base de datos
    //comprobando si así si ese usuario esta registrado o no
    @Override
    public User loginUser(String email, String password){
        //Buscamos el usuario por email, si no existe lanzamos una excepción de credenciales inválidas
        User user = userRepository.buscarPorEmail(email)
        .orElseThrow(() -> new LoginUserException("Credenciales inválidas"));
        //Si el usuario existe, comprobamos si la contraseña es correcta, si no lo es lanzamos una excepción de credenciales inválidas
        if (!passwordEncoder.matches(password, user.getPassword())) {
        throw new LoginUserException("Credenciales inválidas");
        }
        //Si el email y la contraseña son correctos, devolvemos el usuario
        return user;
    }
    public String generateToken(User user) {
        //Generamos un token JWT para el usuario autenticado utilizando el servicio de JWT
        return jwtService.generateToken(user.getEmail(), user.getRole()); // Incluimos el rol del usuario en el token para futuras autorizaciones
    }
}
