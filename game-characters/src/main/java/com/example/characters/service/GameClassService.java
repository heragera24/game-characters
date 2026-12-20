package com.example.characters.service;

import com.example.characters.exception.NotFoundException;
import com.example.characters.exception.ValidationException;
import com.example.characters.model.GameClass;
import com.example.characters.repository.GameClassRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Бизнес-логика для классов героев.
 */
@Service
public class GameClassService {

    private final GameClassRepository gameClassRepository;

    // Dependency Injection через конструктор
    public GameClassService(GameClassRepository gameClassRepository) {
        this.gameClassRepository = gameClassRepository;
    }

    public List<GameClass> findAll() {
        return gameClassRepository.findAll();
    }

    public GameClass findById(Long id) {
        return gameClassRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Класс с id " + id + " не найден"));
    }

    public GameClass create(GameClass gameClass) {
        String name = gameClass.getName();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Название класса не может быть пустым");
        }
        if (gameClassRepository.existsByNameIgnoreCase(name.trim())) {
            throw new ValidationException("Класс '" + name + "' уже существует");
        }
        gameClass.setName(name.trim());
        return gameClassRepository.save(gameClass);
    }

    // Нельзя удалить класс, если у него есть персонажи (связь 1:N)
    // @Transactional: держит соединение с базой открытым, чтобы загрузить список characters
    @Transactional
    public void deleteById(Long id) {
        GameClass gameClass = findById(id);
        if (!gameClass.getCharacters().isEmpty()) {
            throw new ValidationException("Нельзя удалить класс '" + gameClass.getName()
                    + "': у него есть персонажи");
        }
        gameClassRepository.delete(gameClass);
    }
}
