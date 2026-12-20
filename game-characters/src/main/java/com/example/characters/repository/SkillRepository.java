package com.example.characters.repository;

import com.example.characters.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий умений. CRUD-методы наследуются от JpaRepository.
 */
public interface SkillRepository extends JpaRepository<Skill, Long> {

    boolean existsByNameIgnoreCase(String name);
}
