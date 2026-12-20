package com.example.characters.controller;

import com.example.characters.exception.ValidationException;
import com.example.characters.model.GameCharacter;
import com.example.characters.model.GameClass;
import com.example.characters.model.Skill;
import com.example.characters.service.GameCharacterService;
import com.example.characters.service.GameClassService;
import com.example.characters.service.SkillService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Admin Panel — управление всеми данными:
 * персонажи (полный CRUD), классы и умения (просмотр, добавление, удаление).
 * Все адреса начинаются с /admin.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final GameCharacterService characterService;
    private final GameClassService gameClassService;
    private final SkillService skillService;

    // Dependency Injection через конструктор
    public AdminController(GameCharacterService characterService,
                           GameClassService gameClassService,
                           SkillService skillService) {
        this.characterService = characterService;
        this.gameClassService = gameClassService;
        this.skillService = skillService;
    }

    // ===================== ПЕРСОНАЖИ =====================

    // READ: таблица всех персонажей
    @GetMapping
    public String listCharacters(Model model) {
        model.addAttribute("characters", characterService.findAll());
        return "admin/characters";
    }

    // CREATE: пустая форма
    @GetMapping("/characters/new")
    public String newCharacterForm(Model model) {
        fillForm(model, new GameCharacter());
        return "character-form";
    }

    // UPDATE: форма с данными существующего персонажа
    @GetMapping("/characters/{id}/edit")
    public String editCharacterForm(@PathVariable Long id, Model model) {
        fillForm(model, characterService.findById(id));
        return "character-form";
    }

    // CREATE / UPDATE: сохранение формы
    @PostMapping("/characters/save")
    public String saveCharacter(@ModelAttribute GameCharacter character,
                                @RequestParam Long gameClassId,
                                @RequestParam(required = false) List<Long> skillIds,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        try {
            characterService.save(character, gameClassId, skillIds);
            redirectAttributes.addFlashAttribute("success", "Персонаж сохранён");
            return "redirect:/admin";
        } catch (ValidationException e) {
            model.addAttribute("error", e.getMessage());
            fillForm(model, character);
            return "character-form";
        }
    }

    // DELETE
    @PostMapping("/characters/{id}/delete")
    public String deleteCharacter(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        characterService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Персонаж удалён");
        return "redirect:/admin";
    }

    // ===================== КЛАССЫ =====================

    @GetMapping("/classes")
    public String listClasses(Model model) {
        model.addAttribute("gameClasses", gameClassService.findAll());
        model.addAttribute("newClass", new GameClass());
        return "admin/classes";
    }

    @PostMapping("/classes")
    public String createClass(@ModelAttribute GameClass gameClass, RedirectAttributes redirectAttributes) {
        try {
            gameClassService.create(gameClass);
            redirectAttributes.addFlashAttribute("success", "Класс добавлен");
        } catch (ValidationException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/classes";
    }

    @PostMapping("/classes/{id}/delete")
    public String deleteClass(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            gameClassService.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Класс удалён");
        } catch (ValidationException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/classes";
    }

    // ===================== УМЕНИЯ =====================

    @GetMapping("/skills")
    public String listSkills(Model model) {
        model.addAttribute("skills", skillService.findAll());
        model.addAttribute("newSkill", new Skill());
        return "admin/skills";
    }

    @PostMapping("/skills")
    public String createSkill(@ModelAttribute Skill skill, RedirectAttributes redirectAttributes) {
        try {
            skillService.create(skill);
            redirectAttributes.addFlashAttribute("success", "Умение добавлено");
        } catch (ValidationException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/skills";
    }

    @PostMapping("/skills/{id}/delete")
    public String deleteSkill(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        skillService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Умение удалено");
        return "redirect:/admin/skills";
    }

    // Общие данные для формы персонажа
    private void fillForm(Model model, GameCharacter character) {
        model.addAttribute("character", character);
        model.addAttribute("gameClasses", gameClassService.findAll());
        model.addAttribute("skills", skillService.findAll());
        model.addAttribute("formAction", "/admin/characters/save");
        model.addAttribute("backUrl", "/admin");
        model.addAttribute("admin", true);
    }
}
