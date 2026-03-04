package br.com.alura.codetickets;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal da aplicação Spring Boot.
 * Responsável por inicializar o contexto do Spring e executar a aplicação.
 */
@SpringBootApplication
public class CodeticketApplication {

	public static void main(String[] args) {
		SpringApplication.run(CodeticketApplication.class, args);
	}

}
