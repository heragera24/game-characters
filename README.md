Game Character Management System

A small web app for managing RPG characters. Visitors can browse characters and create their own; an admin panel lets you manage characters, classes and skills.

This is my final project for the Spring Boot course (OOP, Spring Data JPA, relational DB, layered architecture).

https://github.com/heragera24/game-characters

What it does

The domain is simple: a game has character classes (Warrior, Mage, ...), each character belongs to one class and can learn several skills.

Customer side - view the list of characters, open a character's page with its skills, create a new character.
Admin side - table of all characters with create / edit / delete, plus separate pages for managing classes and skills.
Entities and relationships
GameClass - id, name, description
GameCharacter - id, name, level, health, strength
Skill - id, name, description

GameClass to GameCharacter is one-to-many (a class has many characters, a character has exactly one class). GameCharacter to Skill is many-to-many through the character_skill join table.

Business rules

All of these live in the service layer, not in controllers:

level must be from 1 to 100, health and strength must be positive
character name can't be blank and must be unique (case-insensitive)
class and skill names can't be blank or duplicated
a class that still has characters can't be deleted
deleting a skill removes its links to characters (ON DELETE CASCADE)

Errors are handled with two custom exceptions: ValidationException (the form is shown again with an error message) and NotFoundException (a 404 page via @ControllerAdvice).

Tech stack
Java 17
Spring Boot 3.3 (Web, Data JPA, Thymeleaf)
H2 in-memory database
Maven
Thymeleaf templates + Bootstrap 5 (CDN)
Project layout
src/main/java/com/example/characters/
    GameCharactersApplication.java
    model/         entities (GameCharacter, GameClass, Skill)
    repository/    Spring Data JPA repositories
    service/       business logic and validation
    exception/     custom exceptions + global handler
    controller/    CustomerController, AdminController

src/main/resources/
    application.properties
    schema.sql     tables
    data.sql       seed data
    templates/     Thymeleaf pages

Request flow is Controller -> Service -> Repository -> DB. Everything is wired with constructor injection, controllers never touch repositories directly.

Running it

You need JDK 17+ and Maven.

git clone https://github.com/YOUR-USERNAME/game-characters.git
cd game-characters
mvn spring-boot:run

Then open http://localhost:8080 (the customer page). The admin panel is at http://localhost:8080/admin.

You can also just run GameCharactersApplication from IntelliJ.

Database

H2 runs in memory, so the data is reset on every restart. Tables are created from schema.sql and filled from data.sql (4 classes, 5 skills, 6 characters).

To look at the tables, open http://localhost:8080/h2-console and use:

JDBC URL: jdbc:h2:mem:gamedb
user: sa
password: (empty)
Endpoints
Customer
Method	URL	What it does
GET	/	redirects to /characters
GET	/characters	list of characters
GET	/characters/{id}	character details with skills
GET	/characters/new	creation form
POST	/characters	create a character
Admin
Method	URL	What it does
GET	/admin	table of all characters
GET	/admin/characters/new	creation form
GET	/admin/characters/{id}/edit	edit form
POST	/admin/characters/save	create or update a character
POST	/admin/characters/{id}/delete	delete a character
GET	/admin/classes	list of classes and a form to add one
POST	/admin/classes	create a class
POST	/admin/classes/{id}/delete	delete a class
GET	/admin/skills	list of skills and a form to add one
POST	/admin/skills	create a skill
POST	/admin/skills/{id}/delete	delete a skill
