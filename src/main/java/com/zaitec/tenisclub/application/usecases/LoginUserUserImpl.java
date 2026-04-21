package com.zaitec.tenisclub.application.usecases;


import com.zaitec.tenisclub.dominio.exception.LoginUserException;
import com.zaitec.tenisclub.dominio.ports.in.LoginUserUseCase;
import com.zaitec.tenisclub.dominio.ports.out.UserRepository;

public class LoginUserUserImpl implements LoginUserUseCase {

    private final UserRepository userRepository;

    public LoginUserUserImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Comprobación de si el email existe o no en la base de datos
    //comprobando si así si ese usuario esta registrado o no
    @Override
    public void loginUser(String email, String password){
      if(userRepository.buscarPorEmail(email).isPresent()){
            //Comprobar contraseña
          if(comprobarPassword(email, password)){

          }

      }
      else{
          // Lanza excepción de que ese email no esta registrado o contraseña incorrecta
          throw new LoginUserException("Usuario o contraseña incorrecta");
        }
    }

}
