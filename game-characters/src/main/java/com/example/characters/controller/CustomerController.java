package com.example.characters.controller;

import com.example.characters.exception.ValidationException;
import com.example.characters.model.GameCharacter;
import com.example.characters.service.GameCharacterService;
import com.example.characters.service.GameClassService;
import com.example.characters.service.SkillService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Customer UI — страницы для обычного пользователя:
 * просмотр персонажей, карточка персонажа, создание своего персонажа.
 */
@Controller
public class CustomerController {

    private final GameCharacterService characterService;
    private final GameClassService gameClassService;
    private final SkillService skillService;

    // Dependency Injection через конструктор: Spring передаёт сюда сервисы
    public CustomerController(GameCharacterService characterService,
                              GameClassService gameClassService,
                              SkillService skillService) {
        this.characterService = characterService;
        this.gameClassService = gameClassService;
        this.skillService = skillService;
    }

    // Главная страница -> перенаправляем на список персонажей
    @GetMapping("/")
    public String home() {
        return "redirect:/characters";
    }

    // Список всех персонажей (карточки)
    @GetMapping("/characters")
    public String listCharacters(Model model) {
        model.addAttribute("characters", characterService.findAll());
        return "customer/characters";
    }

    // Страница одного персонажа
    @GetMapping("/characters/{id}")
    public String characterDetails(@PathVariable Long id, Model model) {
        model.addAttribute("character", characterService.findById(id));
        return "customer/character-details";
    }

    // Форма создания персонажа
    @GetMapping("/characters/new")
    public String newCharacterForm(Model model) {
        fillForm(model, new GameCharacter());
        return "character-form";
    }

    // Сохранение нового персонажа
    @PostMapping("/characters")
    public String createCharacter(@ModelAttribute GameCharacter character,
                                  @RequestParam Long gameClassId,
                                  @RequestParam(required = false) List<Long> skillIds,
                                  Model model) {
        character.setId(null); // пользователь может только создавать, не редактировать
        try {
            GameCharacter saved = characterService.save(character, gameClassId, skillIds);
            return "redirect:/characters/" + saved.getId();
        } catch (ValidationException e) {
            // Показываем ту же форму с текстом ошибки
            model.addAttribute("error", e.getMessage());
            fillForm(model, character);
            return "character-form";
        }
    }

    // Общие данные для формы
    private void fillForm(Model model, GameCharacter character) {
        model.addAttribute("character", character);
        model.addAttribute("gameClasses", gameClassService.findAll());
        model.addAttribute("skills", skillService.findAll());
        model.addAttribute("formAction", "/characters");
        model.addAttribute("backUrl", "/characters");
        model.addAttribute("admin", false);
    }
}
