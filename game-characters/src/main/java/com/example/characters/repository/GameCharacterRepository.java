package com.example.characters.repository;

import com.example.characters.model.GameCharacter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Репозиторий персонажей.
 * JpaRepository уже содержит готовые CRUD-методы:
 * findAll(), findById(), save(), deleteById(), count()...
 * Spring сам создаёт реализацию этого интерфейса.
 */
public interface GameCharacterRepository extends JpaRepository<GameCharacter, Long> {

    // Spring сам пишет SQL по имени метода: WHERE LOWER(name) = LOWER(?)
    Optional<GameCharacter> findByNameIgnoreCase(String name);
}
