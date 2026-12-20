# ⚔️ Game Character Management System

A simple RPG web platform where users can browse and create game characters, and an administrator manages all characters, character classes, and skills.

Final project: Java, Spring Boot, Spring Data JPA, H2, Thymeleaf, Bootstrap.

## Domain description

| Entity | Fields | Relationship |
|---|---|---|
| **GameClass** | id, name, description | **1:N** — one class (Warrior, Mage...) has many characters |
| **GameCharacter** | id, name, level, health, strength | belongs to one GameClass; has many Skills |
| **Skill** | id, name, description | **N:M** — a character has many skills, a skill belongs to many characters (join table `character_skill`) |

Business rules (in the service layer):
- level must be between 1 and 100; health and strength must be greater than 0;
- character name must not be empty and must be unique;
- a class that still has characters cannot be deleted;
- custom exceptions: `NotFoundException` (404 page) and `ValidationException` (error message on the form).

## Tech stack

- Java 17+
- Spring Boot 3 (Web, Thymeleaf, Data JPA)
- H2 in-memory database
- Maven
- Bootstrap 5 (via CDN)

## Project structure

```
src/main/java/com/example/characters/
├── GameCharactersApplication.java   # entry point
├── model/        # entities: GameCharacter, GameClass, Skill
├── repository/   # Spring Data JPA interfaces (CRUD)
├── service/      # business logic + validation
├── exception/    # custom exceptions + global handler
└── controller/   # CustomerController (Customer UI), AdminController (Admin Panel)

src/main/resources/
├── application.properties
├── schema.sql    # table definitions
├── data.sql      # seed data
└── templates/    # Thymeleaf pages
```

Layers: **Controller → Service → Repository → Database**. All dependencies are injected through constructors (Constructor Injection).

## How to build and run

Requirements: JDK 17 or newer, Maven.

```bash
mvn spring-boot:run
```

Then open http://localhost:8080

Alternatively, open the project in IntelliJ IDEA and run `GameCharactersApplication`.

### H2 console

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:gamedb`
- User: `sa`, password: empty

The database lives in memory: it is recreated from `schema.sql` and `data.sql` on every start.

## Endpoints

### Customer UI

| Method | URL | Description |
|---|---|---|
| GET | `/` | redirect to `/characters` |
| GET | `/characters` | list of all characters (cards) |
| GET | `/characters/{id}` | character details with skills |
| GET | `/characters/new` | form to create a character |
| POST | `/characters` | save a new character |

### Admin Panel

| Method | URL | Description |
|---|---|---|
| GET | `/admin` | table of all characters |
| GET | `/admin/characters/new` | form to create a character |
| GET | `/admin/characters/{id}/edit` | form to edit a character |
| POST | `/admin/characters/save` | create or update a character |
| POST | `/admin/characters/{id}/delete` | delete a character |
| GET | `/admin/classes` | list of classes + add form |
| POST | `/admin/classes` | create a class |
| POST | `/admin/classes/{id}/delete` | delete a class |
| GET | `/admin/skills` | list of skills + add form |
| POST | `/admin/skills` | create a skill |
| POST | `/admin/skills/{id}/delete` | delete a skill |

## GitHub repository

Link: https://github.com/heragera24/Final-Project.git
