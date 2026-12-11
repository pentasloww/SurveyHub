# 📊 SurveyHub

<div align="center">

### Система онлайн-опитувань

**Створюй опитування. Збирай відповіді. Аналізуй результати.**

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-blue?style=for-the-badge&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Build-red?style=for-the-badge&logo=apachemaven)
![Tests](https://img.shields.io/badge/Tests-60%2F60_Passed-brightgreen?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-In_Development-yellow?style=for-the-badge)

</div>

---

## 📖 Про проєкт

**SurveyHub** — вебзастосунок для створення, проведення та аналізу онлайн-опитувань.

Система дозволятиме користувачам створювати власні опитування, додавати запитання різних типів, поширювати посилання серед респондентів та переглядати результати.

Проєкт розробляється в межах навчального курсу Java Professional без використання Spring Framework.

Основна мета проєкту — практичне застосування Java, JDBC, SQL, HTTP, багатошарової архітектури та автоматизованого тестування.

## 🚀 Функціональні можливості

| Можливість | Статус |
|---|---|
| Власний HTTP-сервер | ✅ Реалізовано |
| Підключення PostgreSQL | ✅ Реалізовано |
| Головна сторінка | ✅ Реалізовано |
| Моделі предметної області | ✅ Реалізовано |
| Збереження та пошук користувачів | ✅ Реалізовано |
| CRUD-операції з опитуваннями на рівні БД | ✅ Реалізовано |
| CRUD-операції із запитаннями на рівні БД | ✅ Реалізовано |
| CRUD-операції з варіантами відповідей на рівні БД | ✅ Реалізовано |
| Пошук опитування за унікальним токеном | ✅ Реалізовано |
| Керування статусом публікації на рівні БД | ✅ Реалізовано |
| Збереження проходжень опитувань на рівні БД | ✅ Реалізовано |
| Збереження відповідей респондентів на рівні БД | ✅ Реалізовано |
| Транзакційне збереження проходжень та відповідей | ✅ Реалізовано |
| Підрахунок вибраних варіантів на рівні БД | ✅ Реалізовано |
| Реєстрація та авторизація | 📋 Заплановано |
| Створення та редагування опитувань через сайт | 📋 Заплановано |
| Публікація за унікальним посиланням | 📋 Заплановано |
| Анонімне проходження опитувань | 📋 Заплановано |
| Статистика відповідей | 📋 Заплановано |
| Експорт результатів у CSV | 📋 Заплановано |

## 🛠 Технології

### Backend

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![JDBC](https://img.shields.io/badge/JDBC-007396?style=flat-square)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)
![Gson](https://img.shields.io/badge/Gson-4285F4?style=flat-square)

- Java 21
- Java HttpServer
- JDBC
- Gson
- Maven

### Frontend

![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=flat-square&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=flat-square&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black)

- HTML5
- CSS3
- JavaScript (заплановано)

### Database

![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white)

- PostgreSQL 18
- SQL

### Testing

![JUnit](https://img.shields.io/badge/JUnit_5-25A162?style=flat-square&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-78A641?style=flat-square)

- JUnit 5
- Mockito (підключено для подальшого тестування)

### Development tools

![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-000000?style=flat-square&logo=intellijidea&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?style=flat-square&logo=git&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white)

- IntelliJ IDEA
- Git
- GitHub
- pgAdmin 4

## 🏗 Архітектура застосунку

Проєкт розробляється з використанням багатошарової архітектури, яка дозволяє розділити обробку HTTP-запитів, бізнес-логіку та роботу з базою даних.

### Цільова архітектура

```mermaid
flowchart TD
    A[Web Browser] --> B[HTTP Server]
    B --> C[Controller Layer]
    C --> D[Service Layer]
    D --> E[Repository Layer]
    E --> F[(PostgreSQL)]
    D --> G[Domain Models]
    C --> H[DTO]
```

### Основні компоненти

| Компонент | Призначення |
|---|---|
| Controller | Обробка HTTP-запитів |
| Service | Бізнес-логіка застосунку |
| Repository | Виконання SQL-запитів |
| Model | Представлення сутностей системи |
| DTO | Передача даних між компонентами |
| Config | Налаштування сервера та бази даних |
| Util | Допоміжні методи |
| Exception | Обробка помилок застосунку |

Основний шар доступу до даних реалізовано. Окремий SubmissionRepository забезпечує атомарне збереження проходження та відповідей через одне JDBC-підключення.

Сервісний шар, DTO та власні винятки будуть реалізовані на наступних етапах.

## 📁 Структура проєкту

```text
SurveyHub/
├── src/
│   ├── main/
│   │   ├── java/com/surveyhub/
│   │   │   ├── config/
│   │   │   │   ├── DatabaseConfig.java
│   │   │   │   ├── DatabaseConnection.java
│   │   │   │   └── ServerConfig.java
│   │   │   ├── controller/
│   │   │   │   ├── HealthController.java
│   │   │   │   ├── HomeController.java
│   │   │   │   └── StaticFileController.java
│   │   │   ├── model/
│   │   │   │   ├── User.java
│   │   │   │   ├── Survey.java
│   │   │   │   ├── Question.java
│   │   │   │   ├── QuestionType.java
│   │   │   │   ├── QuestionOption.java
│   │   │   │   ├── Response.java
│   │   │   │   └── Answer.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── SurveyRepository.java
│   │   │   │   ├── QuestionRepository.java
│   │   │   │   ├── QuestionOptionRepository.java
│   │   │   │   ├── ResponseRepository.java
│   │   │   │   ├── AnswerRepository.java
│   │   │   │   └── SubmissionRepository.java
│   │   │   ├── util/
│   │   │   │   └── HttpUtils.java
│   │   │   └── Main.java
│   │   └── resources/
│   │       ├── db/
│   │       │   └── schema.sql
│   │       └── static/
│   │           ├── index.html
│   │           └── style.css
│   └── test/
│       └── java/com/surveyhub/repository/
│           ├── UserRepositoryTest.java
│           ├── SurveyRepositoryTest.java
│           ├── QuestionRepositoryTest.java
│           ├── QuestionOptionRepositoryTest.java
│           ├── ResponseRepositoryTest.java
│           ├── AnswerRepositoryTest.java
│           └── SubmissionRepositoryTest.java
├── pom.xml
├── README.md
├── SDLC.md
├── SDD.md
└── .gitignore
```

## 🗄 База даних

Для збереження інформації використовується реляційна база даних PostgreSQL.

### Основні таблиці

| Таблиця | Призначення |
|---|---|
| users | Облікові записи користувачів |
| surveys | Створені опитування |
| questions | Запитання опитувань |
| question_options | Варіанти відповідей |
| responses | Проходження опитувань |
| answers | Відповіді респондентів |

### Зв'язки між таблицями

```mermaid
erDiagram
    USERS ||--o{ SURVEYS : creates
    SURVEYS ||--o{ QUESTIONS : contains
    QUESTIONS ||--o{ QUESTION_OPTIONS : has
    SURVEYS ||--o{ RESPONSES : receives
    RESPONSES ||--o{ ANSWERS : contains
    QUESTIONS ||--o{ ANSWERS : receives
    QUESTION_OPTIONS o|--o{ ANSWERS : selected
```

У базі даних використовуються:

- Первинні та зовнішні ключі.
- Обмеження унікальності.
- Перевірки допустимих значень.
- Каскадне видалення залежних записів.
- Автоматична генерація ідентифікаторів.
- Автоматичне збереження дати створення записів.
- Контроль цілісності даних.

Структура бази даних описана у файлі `src/main/resources/db/schema.sql`.

## 📝 Типи запитань

| Тип | Опис |
|---|---|
| SINGLE_CHOICE | Вибір одного варіанта відповіді |
| MULTIPLE_CHOICE | Вибір декількох варіантів |
| TEXT | Введення текстової відповіді |

Типи запитань представлені за допомогою enum `QuestionType`.

Кожне запитання має власну позицію в опитуванні та ознаку обов'язковості.

Варіанти відповідей також мають визначену позицію, що дозволяє отримувати їх у правильному порядку.

## 📦 Repository Layer

Репозиторії забезпечують взаємодію Java-застосунку з PostgreSQL через JDBC.

### UserRepository

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| save() | Збереження користувача |
| findById() | Пошук за ідентифікатором |
| findByEmail() | Пошук за електронною поштою |
| findByUsername() | Пошук за іменем користувача |

### SurveyRepository

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| save() | Збереження нового опитування |
| findByUserId() | Отримання опитувань користувача |
| findById() | Пошук опитування за ідентифікатором |
| findByShareToken() | Пошук за унікальним токеном |
| update() | Оновлення назви та опису |
| updatePublishedStatus() | Зміна статусу публікації |
| delete() | Видалення опитування |

Операції редагування, публікації та видалення враховують ідентифікатор власника опитування.

### QuestionRepository

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| save() | Збереження нового запитання |
| findBySurveyId() | Отримання запитань опитування |
| findById() | Пошук запитання за ідентифікатором |
| update() | Оновлення тексту, типу та обов'язковості |
| delete() | Видалення запитання |

Запитання повертаються у порядку їхніх позицій.

### QuestionOptionRepository

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| save() | Збереження варіанта відповіді |
| findByQuestionId() | Отримання варіантів відповідей запитання |
| findById() | Пошук варіанта за ідентифікатором |
| update() | Оновлення тексту варіанта |
| delete() | Видалення варіанта відповіді |

Репозиторій забезпечує отримання варіантів відповідей у визначеному порядку та враховує їхню належність до конкретного запитання під час редагування і видалення.

### ResponseRepository

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| save() | Збереження проходження опитування |
| findById() | Пошук проходження за ідентифікатором |
| findBySurveyId() | Отримання проходжень конкретного опитування |
| countBySurveyId() | Підрахунок кількості проходжень |

Під час збереження PostgreSQL автоматично генерує ідентифікатор проходження та дату його створення.

Проходження повертаються у порядку від найновішого до найстарішого.

### AnswerRepository

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| save() | Збереження відповіді респондента |
| findByResponseId() | Отримання відповідей конкретного проходження |
| findByQuestionId() | Отримання відповідей на запитання |
| countByOptionId() | Підрахунок записів для вибраного варіанта |

Підтримується збереження текстових відповідей та вибраних варіантів. Для множинного вибору кожен варіант зберігається окремим записом. Значення NULL обробляються засобами JDBC.

### SubmissionRepository

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| saveSubmission() | Транзакційне збереження проходження та всіх відповідей |

Проходження та відповіді зберігаються в межах однієї транзакції. Для запису відповідей використовується пакетне виконання SQL-запитів (`addBatch()` та `executeBatch()`).

```mermaid
flowchart TD
    A[Початок транзакції] --> B[Збереження проходження]
    B --> C[Пакетне збереження відповідей]
    C --> D{Успішне виконання?}
    D -->|Так| E[COMMIT]
    D -->|Ні| F[ROLLBACK]
    B -->|Помилка| F
    E --> G[Повернення Response]
    F --> H[Передача винятку]
```

У разі помилки зміни транзакції скасовуються. Перевірка статусу публікації, обов'язкових запитань, належності варіантів та повторного вибору буде реалізована у сервісному шарі.

### Особливості реалізації

- Використання PreparedStatement.
- Параметризовані SQL-запити.
- Автоматичне закриття ресурсів через try-with-resources.
- Перетворення результатів SQL-запитів на Java-об'єкти.
- Використання Optional для пошуку окремих записів.
- Використання List для отримання колекцій записів.
- Перевірка належності записів під час редагування та видалення.

## 🌐 HTTP Endpoints

| Метод | Шлях | Призначення |
|---|---|---|
| GET | / | Головна сторінка |
| GET | /api/health | Перевірка доступності сервера |
| GET | /static/ | Статичні ресурси |

Перелік API буде розширюватися під час реалізації сервісного шару та основного функціоналу застосунку.

## 🧪 Тестування

Для перевірки роботи застосунку використовується JUnit 5.

Інтеграційні тести виконуються з використанням реальної бази даних PostgreSQL.

<div align="center">

![Tests](https://img.shields.io/badge/Total_Tests-60-blue?style=for-the-badge)
![Passed](https://img.shields.io/badge/Passed-60-brightgreen?style=for-the-badge)
![Failed](https://img.shields.io/badge/Failed-0-success?style=for-the-badge)
![Success](https://img.shields.io/badge/Success_Rate-100%25-brightgreen?style=for-the-badge)

</div>

### Поточні результати

| Тестовий клас | Кількість тестів | Результат |
|---|---:|---|
| UserRepositoryTest | 2/2 | ✅ Passed |
| SurveyRepositoryTest | 9/9 | ✅ Passed |
| QuestionRepositoryTest | 10/10 | ✅ Passed |
| QuestionOptionRepositoryTest | 10/10 | ✅ Passed |
| ResponseRepositoryTest | 10/10 | ✅ Passed |
| AnswerRepositoryTest | 12/12 | ✅ Passed |
| SubmissionRepositoryTest | 7/7 | ✅ Passed |
| **Всього** | **60/60** | **✅ Passed** |

### Покриття репозиторіїв інтеграційними тестами

```mermaid
pie showData
    title Integration Tests
    "UserRepository" : 2
    "SurveyRepository" : 9
    "QuestionRepository" : 10
    "QuestionOptionRepository" : 10
    "ResponseRepository" : 10
    "AnswerRepository" : 12
    "SubmissionRepository" : 7
```

### Що перевіряється

- Збереження записів у PostgreSQL.
- Пошук за ідентифікатором.
- Пошук користувачів за електронною поштою та іменем.
- Отримання опитувань конкретного користувача.
- Пошук опитувань за унікальним токеном.
- Редагування та видалення записів.
- Зміна статусу публікації опитувань.
- Підтримка різних типів запитань.
- Правильний порядок запитань і варіантів відповідей.
- Обробка пошуку неіснуючих записів.
- Перевірка належності записів.
- Обмеження унікальності позицій.
- Каскадне видалення варіантів відповідей, проходжень та відповідей.
- Збереження та підрахунок проходжень.
- Збереження відповідей усіх трьох типів.
- Підрахунок вибраних варіантів.
- Обмеження допустимих комбінацій тексту та варіанта відповіді.
- Атомарне збереження проходження та відповідей.
- Відкат транзакції при помилці та збереження попередніх успішних проходжень.

Тестові записи створюються під час виконання тестів та видаляються після завершення перевірки.

### Запуск тестів

Перед запуском необхідно налаштувати PostgreSQL, створити таблиці та встановити змінну середовища `DB_PASSWORD`.

Тести можна запускати через IntelliJ IDEA або Maven:

```bash
mvn test
```

На поточному етапі інтеграційні тести використовують локальну базу даних розробки. Надалі передбачається налаштування окремої тестової бази даних.

Інтеграційні тести охоплюють усі сім класів репозиторіїв. Тестування бізнес-логіки та HTTP API заплановано на наступні етапи.

## 🔐 Безпека

### Реалізовано

- Використання параметризованих SQL-запитів для захисту від SQL-ін'єкцій.
- Збереження пароля бази даних у змінній середовища.
- Обмеження цілісності даних на рівні PostgreSQL.
- Перевірка ідентифікатора власника під час операцій з опитуваннями.
- Перевірка належності запитань та варіантів під час їх редагування та видалення.
- Автоматичне закриття підключень до бази даних.
- Транзакційне збереження проходжень та відповідей.

### Заплановано

- Безпечне хешування паролів користувачів.
- Авторизація та керування сесіями.
- Валідація вхідних даних.
- Перевірка прав доступу на рівні сервісного шару.
- Перевірка коректності відповідей респондентів.
- Централізована обробка помилок.

## 📌 Етапи розробки

### Етап 1. Підготовка проєкту

- [x] Створення GitHub-репозиторію
- [x] Налаштування Maven
- [x] Підключення залежностей
- [x] Підготовка SDLC та SDD
- [x] Формування структури проєкту

### Етап 2. Сервер та база даних

- [x] Створення HTTP-сервера
- [x] Налаштування конфігурації сервера
- [x] Реалізація Health Endpoint
- [x] Налаштування PostgreSQL
- [x] Створення SQL-схеми
- [x] Реалізація JDBC-підключення
- [x] Налаштування змінних середовища

### Етап 3. Backend — Repository Layer

- [x] Створення моделей даних
- [x] Реалізація UserRepository
- [x] Інтеграційні тести UserRepository
- [x] Реалізація SurveyRepository
- [x] Інтеграційні тести SurveyRepository
- [x] Реалізація QuestionRepository
- [x] Інтеграційні тести QuestionRepository
- [x] Реалізація QuestionOptionRepository
- [x] Інтеграційні тести QuestionOptionRepository
- [x] Реалізація ResponseRepository
- [x] Інтеграційні тести ResponseRepository
- [x] Реалізація AnswerRepository
- [x] Інтеграційні тести AnswerRepository
- [x] Реалізація SubmissionRepository та транзакцій
- [x] Інтеграційні тести транзакцій

### Етап 4. Backend — Service Layer та API

- [ ] Створення DTO
- [ ] Реалізація власних винятків
- [ ] Валідація вхідних даних
- [ ] Хешування паролів
- [ ] Реєстрація користувачів
- [ ] Авторизація користувачів
- [ ] Керування сесіями
- [ ] Сервіс керування опитуваннями
- [ ] Сервіс керування запитаннями
- [ ] Сервіс проходження опитувань
- [ ] Інтеграція транзакційного збереження із сервісом проходження
- [ ] Сервіс статистики
- [ ] Експорт результатів у CSV
- [ ] Реалізація HTTP API
- [ ] Тестування бізнес-логіки

### Етап 5. Frontend

- [x] Створення головної сторінки
- [x] Базове оформлення CSS
- [x] Обробка статичних ресурсів
- [ ] Сторінка реєстрації
- [ ] Сторінка авторизації
- [ ] Особистий кабінет
- [ ] Конструктор опитувань
- [ ] Сторінка проходження опитування
- [ ] Сторінка результатів
- [ ] Інтеграція з HTTP API
- [ ] Адаптивне оформлення

### Етап 6. Завершення проєкту

- [ ] Комплексне тестування
- [ ] Виправлення помилок
- [ ] Рефакторинг
- [ ] Фінальне оновлення документації
- [ ] Підготовка демонстраційних даних
- [ ] Підготовка до захисту

## 💻 Локальний запуск

### Вимоги

- Java 21
- Maven
- PostgreSQL
- IntelliJ IDEA або інше середовище розробки

### 1. Клонування репозиторію

```bash
git clone https://github.com/pentasloww/SurveyHub.git
cd SurveyHub
```

### 2. Створення бази даних

```sql
CREATE DATABASE surveyhub;
```

### 3. Створення таблиць

Підключитися до бази даних `surveyhub` та виконати SQL-скрипт:

```text
src/main/resources/db/schema.sql
```

### 4. Налаштування підключення

```text
Host: localhost
Port: 5432
Database: surveyhub
Username: postgres
```

Встановити змінну середовища `DB_PASSWORD` зі своїм паролем PostgreSQL у Run Configuration.

Пароль бази даних не потрібно додавати до вихідного коду або GitHub-репозиторію.

### 5. Збірка проєкту

```bash
mvn clean compile
```

### 6. Запуск застосунку

Запустити клас `Main.java` через IntelliJ IDEA.

При успішному запуску в консолі з'явиться:

```text
Database connection successful!
SurveyHub server started
http://localhost:8080
```

Після запуску відкрити у браузері:

[http://localhost:8080](http://localhost:8080)

### 7. Перевірка доступності сервера

[http://localhost:8080/api/health](http://localhost:8080/api/health)

## 📚 Документація

| Документ | Опис |
|---|---|
| [README.md](README.md) | Загальна інформація про проєкт |
| [SDLC.md](SDLC.md) | Життєвий цикл розробки програмного забезпечення |
| [SDD.md](SDD.md) | Опис архітектури та проєктування системи |
| [schema.sql](src/main/resources/db/schema.sql) | Структура бази даних |
| [pom.xml](pom.xml) | Конфігурація Maven та залежності |

## 📈 Поточний стан розробки

На поточному етапі створено основу вебзастосунку, налаштовано HTTP-сервер, реалізовано структуру бази даних та основні операції доступу до даних.

Реалізовано шість репозиторіїв сутностей та окремий SubmissionRepository для транзакційного збереження проходжень. Основні операції доступу до даних завершено.

Усі 60 інтеграційних тестів успішно пройдено за результатами запусків окремих тестових класів.

Наступним етапом є реалізація сервісного шару, реєстрації, авторизації та основного HTTP API.

## 👨‍💻 Автор

**Герасименко Ярослав**

- Курс: Java Professional
- Рік розробки: 2026
- GitHub: [pentasloww](https://github.com/pentasloww)

---

<div align="center">

### 📊 SurveyHub

**Create. Share. Analyze.**

![Java](https://img.shields.io/badge/Made_with-Java-orange?style=flat-square&logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/Powered_by-PostgreSQL-blue?style=flat-square&logo=postgresql)

🚧 Project is under active development 🚧

© 2026 SurveyHub

</div>