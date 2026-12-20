# Шпаргалка для защиты проекта

## 1. Как запустить проект у себя

1. Установите **IntelliJ IDEA Community** (бесплатно).
2. Распакуйте архив `game-characters.zip`.
3. В IntelliJ: **File → Open** → выберите папку `game-characters` (там, где лежит `pom.xml`).
4. Если IntelliJ попросит JDK, выберите **Download JDK → версия 17 или 21**.
5. Подождите, пока внизу закончится загрузка библиотек Maven (1–3 минуты).
6. Откройте `GameCharactersApplication.java` и нажмите зелёную кнопку ▶ рядом с `main`.
7. В консоли появится `Started GameCharactersApplication` → откройте http://localhost:8080

Через терминал: `mvn spring-boot:run`

---

## 2. Сценарий демонстрации (2–3 минуты)

**Customer UI:**
1. `/characters` — показать карточки героев.
2. Нажать «Подробнее» → карточка персонажа с умениями (связь N:M).
3. «Создать героя» → заполнить форму → сохранить.
4. Показать проверку: ввести уровень 150 → появится ошибка «Уровень должен быть от 1 до 100».

**Admin Panel:**
1. `/admin` — таблица всех персонажей.
2. «Изменить» → поменять уровень → сохранить (UPDATE).
3. «Удалить» (DELETE).
4. «Классы» → попробовать удалить Warrior → ошибка «у него есть персонажи» (бизнес-правило 1:N).
5. «Умения» → добавить новое умение.

**База данных:** http://localhost:8080/h2-console → JDBC URL `jdbc:h2:mem:gamedb` → Connect → `SELECT * FROM GAME_CHARACTER;`

---

## 3. Как устроен проект (по слоям)

Запрос идёт так:

```
Браузер → Controller → Service → Repository → База H2
```

| Слой | Что делает | Классы |
|---|---|---|
| **Model** | Описывает данные (таблицы) | `GameCharacter`, `GameClass`, `Skill` |
| **Repository** | Работает с базой (CRUD) | `GameCharacterRepository`, `GameClassRepository`, `SkillRepository` |
| **Service** | Бизнес-логика и проверки | `GameCharacterService`, `GameClassService`, `SkillService` |
| **Controller** | Принимает запросы из браузера, отдаёт страницы | `CustomerController`, `AdminController` |
| **Exception** | Свои ошибки и их обработка | `NotFoundException`, `ValidationException`, `GlobalExceptionHandler` |

---

## 4. Каждый класс простыми словами

### GameCharactersApplication
Точка входа. Метод `main` запускает Spring Boot. Аннотация `@SpringBootApplication` говорит Spring: «найди все мои компоненты и настрой всё автоматически».

### model/GameCharacter
Персонаж. Поля: `name`, `level`, `health`, `strength`.
- `@Entity` — этот класс сохраняется в базу.
- `@Table(name = "game_character")` — имя таблицы.
- `@Id` + `@GeneratedValue` — id создаётся базой автоматически.
- `@Column(name = "char_level")` — в Java поле `level`, а в таблице колонка `char_level`.
- `@ManyToOne` — много персонажей → один класс.
- `@ManyToMany` + `@JoinTable` — связь с умениями через таблицу `character_skill`.

### model/GameClass
Класс героя. `@OneToMany(mappedBy = "gameClass")` — у класса список персонажей (связь 1:N).

### model/Skill
Умение. Обычная сущность с `id`, `name`, `description`.

### Методы Object во всех сущностях
- `equals()` — два объекта равны, если у них одинаковый `id`.
- `hashCode()` — считается по `id` (должен совпадать с `equals`).
- `toString()` — текстовое описание объекта. В `GameClass` не выводим список персонажей, иначе получится бесконечный цикл.

### repository/*Repository
Интерфейсы, которые наследуют `JpaRepository<Сущность, ТипId>`. Мы **не пишем** реализацию — Spring создаёт её сам. Готовые методы: `findAll()`, `findById()`, `save()`, `deleteById()`, `existsById()`.

Свои методы Spring понимает по имени:
- `findByNameIgnoreCase(String name)` → `SELECT ... WHERE LOWER(name) = LOWER(?)`
- `existsByNameIgnoreCase(String name)` → проверка, есть ли запись с таким именем.

### service/GameCharacterService
- `findAll()` — все персонажи.
- `findById(id)` — один персонаж или `NotFoundException`.
- `save(character, gameClassId, skillIds)` — проверяет данные (`validate`), находит класс и умения, сохраняет. Если `id == null` — создаёт, иначе — обновляет.
- `deleteById(id)` — удаляет.
- `validate(character)` — бизнес-правила: имя не пустое и уникальное, уровень 1–100, здоровье и сила > 0.

### service/GameClassService и SkillService
`findAll()`, `create()`, `deleteById()`. В `GameClassService.deleteById` правило: нельзя удалить класс, у которого есть персонажи. `@Transactional` держит соединение с базой открытым, чтобы загрузить список персонажей.

### controller/CustomerController
- `@Controller` — класс обрабатывает веб-запросы и возвращает имя HTML-страницы.
- `@GetMapping` — открыть страницу, `@PostMapping` — отправить форму.
- `@PathVariable` — берёт значение из адреса (`/characters/5` → `id = 5`).
- `@RequestParam` — берёт значение из формы (`gameClassId`, `skillIds`).
- `@ModelAttribute` — собирает объект `GameCharacter` из полей формы.
- `Model` — передаёт данные в HTML-страницу.
- `redirect:/...` — после сохранения перенаправляет на другую страницу.

### controller/AdminController
То же самое, но для админа. `@RequestMapping("/admin")` — все адреса начинаются с `/admin`. `RedirectAttributes.addFlashAttribute` — передать сообщение («Персонаж сохранён») на страницу после redirect.

### exception/*
- `NotFoundException`, `ValidationException` — свои исключения, наследуют `RuntimeException`.
- `GlobalExceptionHandler` с `@ControllerAdvice` — ловит `NotFoundException` во всех контроллерах и показывает страницу `not-found.html`.

### resources
- `application.properties` — настройки: порт, адрес базы H2, включение H2-консоли.
- `schema.sql` — создание таблиц (`CREATE TABLE`).
- `data.sql` — начальные данные (`INSERT`).
- `templates/` — HTML-страницы Thymeleaf. `th:text` — вывести значение, `th:each` — цикл, `th:if` — условие, `th:field` — связать поле формы с полем объекта, `th:replace` — вставить общий кусок (меню).

---

## 5. Вопросы по теории и ответы

**Что такое ООП? 4 принципа.**
1. **Инкапсуляция** — поля `private`, доступ через геттеры и сеттеры. Пример: все поля в `GameCharacter`.
2. **Наследование** — класс получает свойства другого. Пример: `NotFoundException extends RuntimeException`, `GameCharacterRepository extends JpaRepository`.
3. **Полиморфизм** — один метод, разное поведение. Пример: мы переопределяем (`@Override`) `equals`, `hashCode`, `toString`.
4. **Абстракция** — работаем через интерфейс, не зная реализации. Пример: сервис использует интерфейс `GameCharacterRepository`, а реализацию создаёт Spring.

**Что такое Dependency Injection?**
Объект не создаёт свои зависимости сам (`new`), а получает их извне. У нас Spring передаёт репозитории в конструктор сервиса, а сервисы — в конструктор контроллера.

**Что такое IoC (Inversion of Control)?**
Не мы создаём и управляем объектами, а Spring (IoC-контейнер). Он сам создаёт бины (`@Service`, `@Controller`, репозитории) и связывает их.

**Почему внедрение через конструктор, а не `@Autowired` на поле?**
Поля можно сделать `final`, зависимости видны сразу, класс легко тестировать, нельзя забыть зависимость.

**Что такое CRUD?**
Create (`save`), Read (`findAll`, `findById`), Update (`save` с существующим id), Delete (`deleteById`).

**Зачем нужен слой Service, почему не писать всё в контроллере?**
Разделение ответственности (Separation of Concerns): контроллер отвечает за веб, сервис — за правила, репозиторий — за базу. Так код проще менять и проверять.

**Чем `@Controller` отличается от `@RestController`?**
`@Controller` возвращает HTML-страницу, `@RestController` возвращает данные (JSON).

**Что такое JPA / Hibernate?**
JPA — стандарт, как сохранять Java-объекты в базу. Hibernate — его реализация. Spring Data JPA добавляет готовые репозитории.

**Как устроена связь N:M в базе?**
Через третью таблицу `character_skill` с двумя внешними ключами: `character_id` и `skill_id`.

**Почему `equals` и `hashCode` переопределяются вместе?**
Правило Java: если два объекта равны по `equals`, у них должен быть одинаковый `hashCode`. Иначе `HashSet` и `HashMap` работают неправильно (у нас умения хранятся в `HashSet`).

**Что такое H2?**
Встроенная база данных, работает в памяти, ничего не нужно устанавливать. После перезапуска данные загружаются заново из `data.sql`.

---

## 6. Примеры задач для Live Coding (с решениями)

### Задача 1: добавить поле `mana` (мана)

1. `schema.sql` — в таблицу `game_character` добавить строку:
   ```sql
   mana INT NOT NULL DEFAULT 50,
   ```
2. `GameCharacter.java` — добавить поле, геттер и сеттер:
   ```java
   private int mana;

   public int getMana() { return mana; }
   public void setMana(int mana) { this.mana = mana; }
   ```
3. `character-form.html` — добавить поле в форму:
   ```html
   <div class="col mb-3">
       <label class="form-label">Мана</label>
       <input type="number" class="form-control" th:field="*{mana}" required>
   </div>
   ```
4. `admin/characters.html` — добавить `<th>Мана</th>` и `<td th:text="${c.mana}"></td>`.
5. (по желанию) в `validate()` добавить проверку:
   ```java
   if (character.getMana() < 0) {
       throw new ValidationException("Мана не может быть отрицательной");
   }
   ```

### Задача 2: поиск персонажа по имени

1. `GameCharacterRepository`:
   ```java
   List<GameCharacter> findByNameContainingIgnoreCase(String name);
   ```
   (добавить `import java.util.List;`)
2. `GameCharacterService`:
   ```java
   public List<GameCharacter> search(String name) {
       return characterRepository.findByNameContainingIgnoreCase(name);
   }
   ```
3. `CustomerController.listCharacters`:
   ```java
   @GetMapping("/characters")
   public String listCharacters(@RequestParam(required = false) String search, Model model) {
       if (search == null || search.isBlank()) {
           model.addAttribute("characters", characterService.findAll());
       } else {
           model.addAttribute("characters", characterService.search(search));
       }
       return "customer/characters";
   }
   ```
4. `customer/characters.html` — форма поиска над карточками:
   ```html
   <form action="/characters" method="get" class="mb-4 d-flex gap-2">
       <input type="text" name="search" class="form-control" placeholder="Поиск по имени">
       <button class="btn btn-warning">Найти</button>
   </form>
   ```

### Задача 3: изменить максимальный уровень на 50
В `GameCharacterService` поменять `MAX_LEVEL = 100` на `MAX_LEVEL = 50`. Больше ничего менять не нужно — поэтому правило вынесено в константу.

### Задача 4: сортировка персонажей по уровню
В `GameCharacterService.findAll()`:
```java
return characterRepository.findAll(Sort.by(Sort.Direction.DESC, "level"));
```
(добавить `import org.springframework.data.domain.Sort;`)

### Задача 5: новое правило — сила не больше 200
В `validate()`:
```java
if (character.getStrength() > 200) {
    throw new ValidationException("Сила не может быть больше 200");
}
```

### Задача 6: добавить новый класс в начальные данные
В `data.sql` в `INSERT INTO game_class` добавить строку:
```sql
('Rogue', 'Ловкий разбойник')
```

**Совет:** после изменения `schema.sql` или `data.sql` просто перезапустите приложение — база создаётся заново.

---

## 7. Как загрузить проект на свой GitHub

1. Зарегистрируйтесь на https://github.com
2. Нажмите **+ → New repository** → имя `game-character-management` → **Public** → **Create repository**.
3. В IntelliJ: **VCS → Share Project on GitHub** (войдите в свой аккаунт) — IntelliJ сам загрузит проект.
   Или на странице репозитория: **uploading an existing file** → перетащите все файлы и папки проекта (без папки `target`) → **Commit changes**.
4. Вставьте ссылку на репозиторий в конец `README.md`.
