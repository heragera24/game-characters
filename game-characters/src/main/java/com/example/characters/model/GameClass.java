package com.example.characters.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Класс героя (Warrior, Mage...).
 * Связь 1:N — у одного класса может быть много персонажей.
 */
@Entity
@Table(name = "game_class")
public class GameClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    // Сторона "много" связи 1:N. mappedBy = поле gameClass в GameCharacter
    @OneToMany(mappedBy = "gameClass")
    private List<GameCharacter> characters = new ArrayList<>();

    // Пустой конструктор обязателен для JPA
    public GameClass() {
    }

    public GameClass(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // ===== Геттеры и сеттеры (инкапсуляция) =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<GameCharacter> getCharacters() {
        return characters;
    }

    // ===== Стандартные методы Object =====

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GameClass)) return false;
        GameClass other = (GameClass) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        // Не выводим characters, иначе будет бесконечная рекурсия
        return "GameClass{id=" + id + ", name='" + name + "'}";
    }
}
