package com.zaitec.tenisclub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

// Clase principal de arranque de la aplicación Spring Boot.
@SpringBootApplication
@EnableScheduling
public class TenisclubApplication {

	// Punto de entrada de la aplicación.
	public static void main(String[] args) {
		SpringApplication.run(TenisclubApplication.class, args);
	}

}
