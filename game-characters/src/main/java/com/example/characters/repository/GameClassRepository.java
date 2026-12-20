package com.example.characters.repository;

import com.example.characters.model.GameClass;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий классов героев. CRUD-методы наследуются от JpaRepository.
 */
public interface GameClassRepository extends JpaRepository<GameClass, Long> {

    boolean existsByNameIgnoreCase(String name);
}
