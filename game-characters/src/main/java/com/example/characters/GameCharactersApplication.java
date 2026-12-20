package com.example.characters;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа в приложение.
 * @SpringBootApplication включает автонастройку Spring Boot и поиск
 * всех компонентов (@Controller, @Service, @Repository) в этом пакете.
 */
@SpringBootApplication
public class GameCharactersApplication {

    public static void main(String[] args) {
        SpringApplication.run(GameCharactersApplication.class, args);
    }
}
