package com.example.characters.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Игровой персонаж — главная сущность проекта.
 * N:1 — много персонажей принадлежат одному классу (GameClass).
 * N:M — у персонажа много умений, одно умение есть у многих персонажей.
 */
@Entity
@Table(name = "game_character")
public class GameCharacter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // Колонка называется char_level, а поле в Java — level
    @Column(name = "char_level")
    private int level;

    private int health;

    private int strength;

    // Много персонажей -> один класс. Колонка game_class_id в таблице
    @ManyToOne
    @JoinColumn(name = "game_class_id")
    private GameClass gameClass;

    // Много персонажей <-> много умений через таблицу character_skill
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "character_skill",
            joinColumns = @JoinColumn(name = "character_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skill> skills = new HashSet<>();

    // Пустой конструктор нужен JPA. Значения по умолчанию — для новой формы
    public GameCharacter() {
        this.level = 1;
        this.health = 100;
        this.strength = 10;
    }

    public GameCharacter(String name, int level, int health, int strength) {
        this.name = name;
        this.level = level;
        this.health = health;
        this.strength = strength;
    }

    // ===== Геттеры и сеттеры =====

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

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

    public GameClass getGameClass() {
        return gameClass;
    }

    public void setGameClass(GameClass gameClass) {
        this.gameClass = gameClass;
    }

    public Set<Skill> getSkills() {
        return skills;
    }

    public void setSkills(Set<Skill> skills) {
        this.skills = skills;
    }

    // ===== Стандартные методы Object =====

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GameCharacter)) return false;
        GameCharacter other = (GameCharacter) o;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "GameCharacter{id=" + id
                + ", name='" + name + "'"
                + ", level=" + level
                + ", health=" + health
                + ", strength=" + strength + "}";
    }
}
