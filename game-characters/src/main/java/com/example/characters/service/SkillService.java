package com.example.characters.service;

import com.example.characters.exception.NotFoundException;
import com.example.characters.exception.ValidationException;
import com.example.characters.model.Skill;
import com.example.characters.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Бизнес-логика для умений.
 */
@Service
public class SkillService {

    private final SkillRepository skillRepository;

    // Dependency Injection через конструктор
    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> findAll() {
        return skillRepository.findAll();
    }

    public Skill create(Skill skill) {
        String name = skill.getName();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Название умения не может быть пустым");
        }
        if (skillRepository.existsByNameIgnoreCase(name.trim())) {
            throw new ValidationException("Умение '" + name + "' уже существует");
        }
        skill.setName(name.trim());
        return skillRepository.save(skill);
    }

    // При удалении умения связи с персонажами удаляет база (ON DELETE CASCADE)
    public void deleteById(Long id) {
        if (!skillRepository.existsById(id)) {
            throw new NotFoundException("Умение с id " + id + " не найдено");
        }
        skillRepository.deleteById(id);
    }
}
