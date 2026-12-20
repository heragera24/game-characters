package com.example.characters.service;

import com.example.characters.exception.NotFoundException;
import com.example.characters.exception.ValidationException;
import com.example.characters.model.GameCharacter;
import com.example.characters.model.GameClass;
import com.example.characters.model.Skill;
import com.example.characters.repository.GameCharacterRepository;
import com.example.characters.repository.GameClassRepository;
import com.example.characters.repository.SkillRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

/**
 * Бизнес-логика для персонажей: проверки правил и работа с репозиториями.
 * Контроллер не обращается к базе напрямую — только через этот сервис.
 */
@Service
public class GameCharacterService {

    // Бизнес-правила вынесены в константы, чтобы их легко было менять
    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 100;

    private final GameCharacterRepository characterRepository;
    private final GameClassRepository gameClassRepository;
    private final SkillRepository skillRepository;

    // Dependency Injection через конструктор: Spring сам передаёт сюда репозитории
    public GameCharacterService(GameCharacterRepository characterRepository,
                                GameClassRepository gameClassRepository,
                                SkillRepository skillRepository) {
        this.characterRepository = characterRepository;
        this.gameClassRepository = gameClassRepository;
        this.skillRepository = skillRepository;
    }

    // READ: все персонажи
    public List<GameCharacter> findAll() {
        return characterRepository.findAll();
    }

    // READ: один персонаж по id (или ошибка, если не найден)
    public GameCharacter findById(Long id) {
        return characterRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Персонаж с id " + id + " не найден"));
    }

    // CREATE и UPDATE: если id пустой — создаём, если есть — обновляем
    public GameCharacter save(GameCharacter character, Long gameClassId, List<Long> skillIds) {
        validate(character);

        GameClass gameClass = gameClassRepository.findById(gameClassId)
                .orElseThrow(() -> new ValidationException("Выберите класс персонажа"));
        character.setGameClass(gameClass);

        // Умения можно не выбирать — тогда список пустой
        if (skillIds == null) {
            character.setSkills(new HashSet<>());
        } else {
            List<Skill> skills = skillRepository.findAllById(skillIds);
            character.setSkills(new HashSet<>(skills));
        }

        return characterRepository.save(character);
    }

    // DELETE
    public void deleteById(Long id) {
        if (!characterRepository.existsById(id)) {
            throw new NotFoundException("Персонаж с id " + id + " не найден");
        }
        characterRepository.deleteById(id);
    }

    // Проверка бизнес-правил. Если что-то не так — выбрасываем своё исключение
    private void validate(GameCharacter character) {
        String name = character.getName();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Имя персонажа не может быть пустым");
        }
        if (character.getLevel() < MIN_LEVEL || character.getLevel() > MAX_LEVEL) {
            throw new ValidationException("Уровень должен быть от " + MIN_LEVEL + " до " + MAX_LEVEL);
        }
        if (character.getHealth() <= 0) {
            throw new ValidationException("Здоровье должно быть больше 0");
        }
        if (character.getStrength() <= 0) {
            throw new ValidationException("Сила должна быть больше 0");
        }

        // Имя должно быть уникальным (но при редактировании можно оставить своё же имя)
        Optional<GameCharacter> sameName = characterRepository.findByNameIgnoreCase(name.trim());
        if (sameName.isPresent() && !sameName.get().getId().equals(character.getId())) {
            throw new ValidationException("Персонаж с именем '" + name + "' уже существует");
        }
        character.setName(name.trim());
    }
}
