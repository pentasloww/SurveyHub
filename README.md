
# 📊 SurveyHub

<div align="center">

### Система онлайн-опитувань

**Створюй опитування. Збирай відповіді. Аналізуй результати.**

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-blue?style=for-the-badge&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Build-red?style=for-the-badge&logo=apachemaven)
![Tests](https://img.shields.io/badge/Tests-129%2F129_Passed-brightgreen?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-In_Development-yellow?style=for-the-badge)

![Security](https://img.shields.io/badge/Security-PBKDF2-blueviolet?style=flat-square)
![Architecture](https://img.shields.io/badge/Architecture-Layered-blue?style=flat-square)
![Framework](https://img.shields.io/badge/Framework-Pure_Java-orange?style=flat-square)
![API](https://img.shields.io/badge/Auth_API-Ready-brightgreen?style=flat-square)

</div>

---

## 📖 Про проєкт

**SurveyHub** — вебзастосунок для створення, проведення та аналізу онлайн-опитувань.

Система призначена для створення власних опитувань, додавання запитань різних типів, поширення унікальних посилань серед респондентів та аналізу отриманих відповідей.

Проєкт розробляється в межах навчального курсу **Java Professional** без використання Spring Framework.

Основна мета — практичне застосування Java, JDBC, SQL, HTTP, багатошарової архітектури, принципів безпеки та автоматизованого тестування.

---

## 🚀 Функціональні можливості

| Можливість | Статус |
|---|---|
| Власний HTTP-сервер | ✅ Реалізовано |
| Підключення PostgreSQL | ✅ Реалізовано |
| Головна сторінка | ✅ Реалізовано |
| Моделі предметної області | ✅ Реалізовано |
| Репозиторії та CRUD-операції | ✅ Реалізовано |
| Транзакційне збереження відповідей | ✅ Реалізовано |
| Безпечне хешування паролів | ✅ Реалізовано |
| Валідація облікових даних | ✅ Реалізовано |
| Реєстрація користувачів через API | ✅ Реалізовано |
| Вхід в обліковий запис через API | ✅ Реалізовано |
| Керування користувацькими сесіями | ✅ Реалізовано |
| Завершення користувацької сесії | ✅ Реалізовано |
| Отримання поточного користувача | ✅ Реалізовано |
| Автоматизоване тестування Authentication API | ✅ Реалізовано |
| Інтерфейс реєстрації та входу | 📋 Заплановано |
| Особистий кабінет | 📋 Заплановано |
| Конструктор опитувань | 📋 Заплановано |
| Публікація за унікальним посиланням | 📋 Заплановано |
| Анонімне проходження опитувань | 📋 Заплановано |
| Статистика та аналіз результатів | 📋 Заплановано |
| Експорт результатів у CSV | 📋 Заплановано |

---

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
- Java Cryptography Architecture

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
- Mockito
- Unit Testing
- Integration Testing
- HTTP API Testing

### Development tools

![IntelliJ IDEA](https://img.shields.io/badge/IntelliJ_IDEA-000000?style=flat-square&logo=intellijidea&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?style=flat-square&logo=git&logoColor=white)
![GitHub](https://img.shields.io/badge/GitHub-181717?style=flat-square&logo=github&logoColor=white)

- IntelliJ IDEA
- Git та GitHub
- pgAdmin 4

---

## 🏗 Архітектура застосунку

SurveyHub використовує багатошарову архітектуру з розділенням обробки HTTP-запитів, бізнес-логіки та доступу до даних.

```mermaid
flowchart TD
    A[Web Browser] --> B[Java HTTP Server]
    B --> C[Controller Layer]
    C --> D[Service Layer]
    D --> E[Repository Layer]
    E --> F[(PostgreSQL)]
    C --> G[DTO]
    D --> H[Domain Models]
    D --> I[Validation]
    D --> J[Security Utilities]
    C --> K[SessionService]
    K --> L[(Session Storage)]
```

| Компонент | Призначення |
|---|---|
| Controller | Обробка HTTP-запитів та формування відповідей |
| Service | Бізнес-логіка застосунку |
| Repository | Взаємодія з PostgreSQL через JDBC |
| Model | Представлення сутностей системи |
| DTO | Передача даних між компонентами |
| Config | Налаштування сервера та бази даних |
| Util | Допоміжні методи, валідація та хешування |
| Exception | Представлення помилок застосунку |

Поточна реалізація включає повноцінний шар доступу до даних та сервісні компоненти автентифікації. Сервіси керування опитуваннями будуть додані на наступних етапах.

---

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
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── HealthController.java
│   │   │   │   ├── HomeController.java
│   │   │   │   └── StaticFileController.java
│   │   │   ├── dto/
│   │   │   │   ├── RegisterRequest.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   └── UserResponse.java
│   │   │   ├── exception/
│   │   │   │   ├── ValidationException.java
│   │   │   │   ├── DuplicateUserException.java
│   │   │   │   └── AuthenticationException.java
│   │   │   ├── model/
│   │   │   │   ├── User.java
│   │   │   │   ├── Survey.java
│   │   │   │   ├── Question.java
│   │   │   │   ├── QuestionType.java
│   │   │   │   ├── QuestionOption.java
│   │   │   │   ├── Response.java
│   │   │   │   ├── Answer.java
│   │   │   │   └── Session.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── SurveyRepository.java
│   │   │   │   ├── QuestionRepository.java
│   │   │   │   ├── QuestionOptionRepository.java
│   │   │   │   ├── ResponseRepository.java
│   │   │   │   ├── AnswerRepository.java
│   │   │   │   └── SubmissionRepository.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   └── SessionService.java
│   │   │   ├── util/
│   │   │   │   ├── HttpUtils.java
│   │   │   │   ├── PasswordUtils.java
│   │   │   │   └── AuthValidator.java
│   │   │   └── Main.java
│   │   └── resources/
│   │       ├── db/
│   │       │   └── schema.sql
│   │       └── static/
│   │           ├── index.html
│   │           └── style.css
│   └── test/
│       └── java/com/surveyhub/
│           ├── controller/
│           │   └── AuthControllerTest.java
│           ├── repository/
│           │   ├── UserRepositoryTest.java
│           │   ├── SurveyRepositoryTest.java
│           │   ├── QuestionRepositoryTest.java
│           │   ├── QuestionOptionRepositoryTest.java
│           │   ├── ResponseRepositoryTest.java
│           │   ├── AnswerRepositoryTest.java
│           │   └── SubmissionRepositoryTest.java
│           ├── service/
│           │   ├── AuthServiceTest.java
│           │   └── SessionServiceTest.java
│           └── util/
│               └── PasswordUtilsTest.java
├── pom.xml
├── README.md
├── SDLC.md
├── SDD.md
└── .gitignore
```

---

## 🗄 База даних

Для збереження інформації використовується реляційна база даних PostgreSQL.

| Таблиця | Призначення |
|---|---|
| users | Облікові записи користувачів |
| surveys | Створені опитування |
| questions | Запитання опитувань |
| question_options | Варіанти відповідей |
| responses | Проходження опитувань |
| answers | Відповіді респондентів |

### ER Diagram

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

Особливості бази даних:

- Первинні та зовнішні ключі.
- Обмеження унікальності.
- Перевірки допустимих значень.
- Каскадне видалення залежних записів.
- Автоматична генерація ідентифікаторів.
- Контроль цілісності даних.
- Підтримка транзакцій.

SQL-схема: [schema.sql](src/main/resources/db/schema.sql).

### Типи запитань

| Тип | Опис |
|---|---|
| `SINGLE_CHOICE` | Вибір одного варіанта відповіді |
| `MULTIPLE_CHOICE` | Вибір декількох варіантів |
| `TEXT` | Введення текстової відповіді |

Типи запитань представлені через enum `QuestionType`.

Запитання та варіанти відповідей мають визначені позиції. Для запитань також передбачено ознаку обов'язковості.

---

## 📦 Repository Layer

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)
![Tests](https://img.shields.io/badge/Integration_Tests-60%2F60-brightgreen?style=flat-square)

| Репозиторій | Основні можливості |
|---|---|
| `UserRepository` | Збереження та пошук користувачів |
| `SurveyRepository` | CRUD, пошук за токеном, зміна статусу публікації |
| `QuestionRepository` | CRUD та отримання впорядкованих запитань |
| `QuestionOptionRepository` | CRUD варіантів відповідей |
| `ResponseRepository` | Збереження, пошук та підрахунок проходжень |
| `AnswerRepository` | Збереження, пошук та підрахунок відповідей |
| `SubmissionRepository` | Транзакційне збереження проходжень |

Усі репозиторії використовують JDBC, параметризовані SQL-запити, `PreparedStatement` та `try-with-resources`.

### Транзакційне збереження

`SubmissionRepository` забезпечує атомарне збереження проходження опитування та всіх відповідей респондента.

```mermaid
flowchart LR
    A[BEGIN] --> B[Save Response]
    B --> C[Save Answers]
    C --> D{Success?}
    D -->|Yes| E[COMMIT]
    D -->|No| F[ROLLBACK]
    B -->|Error| F
```

Для збереження відповідей використовується пакетне виконання SQL-запитів через `addBatch()` та `executeBatch()`.

Перевірка обов'язкових запитань, статусу публікації та належності варіантів відповідей буде реалізована у відповідному сервісі.

---

## 🔐 Authentication & Security

![Status](https://img.shields.io/badge/Authentication-Implemented-brightgreen?style=flat-square)
![Sessions](https://img.shields.io/badge/Sessions-Implemented-brightgreen?style=flat-square)
![PBKDF2](https://img.shields.io/badge/PBKDF2-HMAC_SHA256-blueviolet?style=flat-square)

Модуль автентифікації забезпечує реєстрацію користувачів, перевірку облікових даних, створення та завершення користувацьких сесій.

### Основні компоненти

| Компонент | Призначення |
|---|---|
| `AuthController` | Обробка HTTP-запитів автентифікації |
| `AuthService` | Реєстрація та перевірка облікових даних |
| `SessionService` | Керування користувацькими сесіями |
| `Session` | Представлення користувацької сесії |
| `PasswordUtils` | Хешування та перевірка паролів |
| `AuthValidator` | Валідація облікових даних |

### Data Transfer Objects

| DTO | Поля |
|---|---|
| `RegisterRequest` | username, email, password |
| `LoginRequest` | email, password |
| `UserResponse` | id, username, email |

`UserResponse` не містить пароля або його хешу.

### Валідація

| Поле | Вимоги |
|---|---|
| Username | 3–50 символів, латинські літери, цифри та підкреслення |
| Email | Коректний базовий формат, до 255 символів |
| Password | 8–128 символів при реєстрації |
| Login password | Непорожнє значення до 128 символів |

Електронна пошта нормалізується до нижнього регістру. Перед реєстрацією перевіряється унікальність імені користувача та email.

### Хешування паролів

| Параметр | Значення |
|---|---|
| Алгоритм | PBKDF2WithHmacSHA256 |
| Кількість ітерацій | 600 000 |
| Розмір salt | 128 біт |
| Розмір хешу | 256 біт |
| Генерація salt | SecureRandom |
| Кодування | Base64 |
| Порівняння хешів | MessageDigest.isEqual |

Формат збереження:

```text
iterations$salt$hash
```

Паролі не зберігаються у відкритому вигляді. Для кожного нового хешу генерується випадковий salt.

### Життєвий цикл сесії

```mermaid
sequenceDiagram
    participant C as Client
    participant A as AuthController
    participant S as AuthService
    participant D as PostgreSQL
    participant T as SessionService

    C->>A: POST /api/auth/login
    A->>S: Validate credentials
    S->>D: Find user
    D-->>S: User data
    S->>S: Verify password
    S-->>A: UserResponse
    A->>T: Create session
    T-->>A: Session token
    A-->>C: UserResponse + Set-Cookie

    C->>A: GET /api/auth/me
    A->>T: Validate session
    T-->>A: Session information
    A-->>C: Current user

    C->>A: POST /api/auth/logout
    A->>T: Invalidate session
    A-->>C: Clear cookie
```

Сесії зберігаються в оперативній пам'яті застосунку та мають обмежений термін дії.

Для передачі токена використовується cookie `surveyhub_session` з параметрами `HttpOnly` та `SameSite=Lax`.

Після виходу сесія стає недійсною, а cookie видаляється. Перезапуск сервера також призводить до втрати активних сесій.

### Реалізовані заходи безпеки

- Параметризовані SQL-запити.
- Збереження пароля PostgreSQL у змінній середовища.
- Хешування паролів за допомогою PBKDF2.
- Генерація випадкових токенів сесій.
- Обмеження терміну дії сесій.
- Валідація вхідних даних.
- Обмеження розміру запитів автентифікації.
- Обробка некоректного JSON.
- Використання HttpOnly cookie.
- Заборона кешування відповідей Authentication API.
- Відсутність паролів та їхніх хешів у відповідях API.
- Перевірка ідентифікатора власника на рівні репозиторіїв.

### Подальше вдосконалення

- Перевірка прав доступу на рівні бізнес-логіки.
- Обмеження кількості спроб входу.
- Зменшення різниці часу відповіді при невдалому вході.
- Захист від CSRF для операцій зміни даних.
- Використання HTTPS та Secure cookie при розгортанні.

---

## 🌐 HTTP API

### Основні маршрути

| Метод | Endpoint | Призначення |
|---|---|---|
| GET | `/` | Головна сторінка |
| GET | `/api/health` | Перевірка доступності сервера |
| GET | `/static/` | Статичні ресурси |

### Authentication API

| Метод | Endpoint | Призначення |
|---|---|---|
| POST | `/api/auth/register` | Реєстрація користувача |
| POST | `/api/auth/login` | Вхід та створення сесії |
| POST | `/api/auth/logout` | Завершення сесії |
| GET | `/api/auth/me` | Отримання поточного користувача |

### Приклад реєстрації

`POST /api/auth/register`

```json
{
  "username": "survey_user",
  "email": "user@example.com",
  "password": "ExamplePassword123!"
}
```

### Приклад входу

`POST /api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "ExamplePassword123!"
}
```

### Приклад відповіді

```json
{
  "id": 1,
  "username": "survey_user",
  "email": "user@example.com"
}
```

### Приклад помилки

```json
{
  "error": "Authentication required"
}
```

### HTTP Status Codes

| Код | Значення |
|---|---|
| 200 | Успішне виконання |
| 201 | Ресурс створено |
| 400 | Некоректні дані запиту |
| 401 | Необхідна автентифікація або неправильні облікові дані |
| 404 | Маршрут не знайдено |
| 405 | HTTP-метод не підтримується |
| 409 | Конфлікт облікових даних |
| 413 | Перевищено допустимий розмір запиту |
| 500 | Внутрішня помилка сервера |

Для неправильного пароля та неіснуючого email використовується однакове повідомлення:

```text
Invalid email or password
```

Authentication API перевірено автоматизованими тестами та ручними HTTP-запитами.

---

## 🧪 Тестування

<div align="center">

![Tests](https://img.shields.io/badge/Total_Tests-129-blue?style=for-the-badge)
![Passed](https://img.shields.io/badge/Passed-129-brightgreen?style=for-the-badge)
![Failed](https://img.shields.io/badge/Failed-0-success?style=for-the-badge)
![Success](https://img.shields.io/badge/Success_Rate-100%25-brightgreen?style=for-the-badge)

![Integration](https://img.shields.io/badge/Database_Tests-60-blue?style=flat-square)
![Unit](https://img.shields.io/badge/Unit_Tests-48-blueviolet?style=flat-square)
![HTTP](https://img.shields.io/badge/HTTP_API_Tests-21-orange?style=flat-square)
![Classes](https://img.shields.io/badge/Test_Classes-11-green?style=flat-square)

</div>

Для тестування використовуються JUnit 5 та Mockito.

Інтеграційні тести перевіряють роботу репозиторіїв з реальною базою даних PostgreSQL. Модульні тести та тести Authentication API не потребують підключення до реальної бази даних.

### Результати тестування

| Тестовий клас | Тип | Результат |
|---|---|---:|
| UserRepositoryTest | Integration | ✅ 2/2 |
| SurveyRepositoryTest | Integration | ✅ 9/9 |
| QuestionRepositoryTest | Integration | ✅ 10/10 |
| QuestionOptionRepositoryTest | Integration | ✅ 10/10 |
| ResponseRepositoryTest | Integration | ✅ 10/10 |
| AnswerRepositoryTest | Integration | ✅ 12/12 |
| SubmissionRepositoryTest | Integration | ✅ 7/7 |
| PasswordUtilsTest | Unit | ✅ 13/13 |
| AuthServiceTest | Unit | ✅ 17/17 |
| SessionServiceTest | Unit | ✅ 18/18 |
| AuthControllerTest | HTTP API | ✅ 21/21 |
| **Всього** | **All tests** | **129/129** |

Результати наведено за успішними запусками окремих тестових класів.

### Розподіл тестів

```mermaid
pie showData
    title SurveyHub Tests
    "Database Integration" : 60
    "PasswordUtils" : 13
    "AuthService" : 17
    "SessionService" : 18
    "Authentication API" : 21
```

### Основні сценарії тестування

| Категорія | Що перевіряється |
|---|---|
| Database | CRUD, обмеження, зв'язки та цілісність даних |
| Transactions | Атомарність збереження та rollback |
| Password Hashing | Хешування, перевірка паролів та некоректних хешів |
| Authentication | Реєстрація, вхід, валідація та обробка дублікатів |
| Sessions | Створення, перевірка та завершення сесій |
| HTTP API | Маршрути, HTTP-статуси, JSON, cookie та обробка помилок |

### Архітектура тестування API

```mermaid
flowchart LR
    A[JUnit 5] --> B[Java HttpClient]
    B --> C[Test HTTP Server]
    C --> D[AuthController]
    D --> E[Authentication Components]
    E --> F[Mocked Dependencies]
```

HTTP-тести використовують тестовий сервер та справжні HTTP-запити, що дозволяє перевіряти поведінку контролера без запуску основного застосунку.

### Запуск усіх тестів

```bash
mvn test
```

Перед запуском інтеграційних тестів необхідно налаштувати PostgreSQL, створити таблиці та встановити змінну середовища `DB_PASSWORD`.

### Запуск окремих тестів

```bash
mvn -Dtest=PasswordUtilsTest test
mvn -Dtest=AuthServiceTest test
mvn -Dtest=SessionServiceTest test
mvn -Dtest=AuthControllerTest test
```

На поточному етапі інтеграційні тести використовують локальну базу даних розробки. Надалі передбачається налаштування окремої тестової бази даних.

---

## 📌 Roadmap

### Етап 1. Підготовка проєкту

![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=flat-square)

- [x] Створення репозиторію
- [x] Налаштування Maven та залежностей
- [x] Підготовка SDLC та SDD
- [x] Формування структури проєкту

### Етап 2. Сервер та база даних

![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=flat-square)

- [x] Реалізація HTTP-сервера
- [x] Health Endpoint
- [x] Налаштування PostgreSQL
- [x] Створення SQL-схеми
- [x] Реалізація JDBC-підключення

### Етап 3. Repository Layer

![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=flat-square)

- [x] Моделі предметної області
- [x] Репозиторії сутностей
- [x] CRUD-операції
- [x] Транзакційне збереження відповідей
- [x] 60 інтеграційних тестів

### Етап 4. Authentication

![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=flat-square)

- [x] Хешування паролів
- [x] DTO та власні винятки
- [x] Валідація облікових даних
- [x] Сервіс реєстрації та входу
- [x] Керування користувацькими сесіями
- [x] HTTP API реєстрації
- [x] HTTP API входу
- [x] HTTP API виходу
- [x] Отримання поточного користувача
- [x] Автоматизоване тестування

### Етап 5. Survey Management

![Status](https://img.shields.io/badge/Status-Planned-lightgrey?style=flat-square)

- [ ] Сервіс керування опитуваннями
- [ ] Керування запитаннями та варіантами
- [ ] Перевірка прав доступу
- [ ] Публікація опитувань
- [ ] Анонімне проходження
- [ ] Валідація відповідей
- [ ] Статистика результатів
- [ ] Експорт у CSV
- [ ] Реалізація Survey API
- [ ] Тестування бізнес-логіки

### Етап 6. Frontend

![Status](https://img.shields.io/badge/Status-In_Progress-yellow?style=flat-square)

- [x] Головна сторінка
- [x] Базове оформлення CSS
- [x] Обробка статичних ресурсів
- [ ] Сторінка реєстрації
- [ ] Сторінка входу
- [ ] Особистий кабінет
- [ ] Конструктор опитувань
- [ ] Сторінка проходження
- [ ] Сторінка результатів
- [ ] Інтеграція з HTTP API
- [ ] Адаптивне оформлення

### Етап 7. Завершення проєкту

![Status](https://img.shields.io/badge/Status-Planned-lightgrey?style=flat-square)

- [ ] Комплексне тестування
- [ ] Виправлення помилок
- [ ] Рефакторинг
- [ ] Фінальне оновлення документації
- [ ] Підготовка демонстраційних даних
- [ ] Підготовка до захисту

---

## 💻 Локальний запуск

### Вимоги

- Java 21
- Maven
- PostgreSQL 18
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

Підключитися до бази даних `surveyhub` та виконати SQL-скрипт:

```text
src/main/resources/db/schema.sql
```

### 3. Налаштування підключення

```text
Host: localhost
Port: 5432
Database: surveyhub
Username: postgres
```

У Run Configuration необхідно встановити змінну середовища `DB_PASSWORD` зі своїм паролем PostgreSQL.

Для PowerShell:

```powershell
$env:DB_PASSWORD = "your_database_password"
```

Пароль бази даних не потрібно додавати до вихідного коду або GitHub-репозиторію.

### 4. Збірка проєкту

```bash
mvn clean compile
```

### 5. Запуск застосунку

Запустити клас `Main.java` через IntelliJ IDEA.

При успішному запуску в консолі з'явиться:

```text
Database connection successful!
SurveyHub server started
http://localhost:8080
```

### 6. Відкрити застосунок

| Ресурс | Посилання |
|---|---|
| SurveyHub | [localhost:8080](http://localhost:8080) |
| Health Check | [localhost:8080/api/health](http://localhost:8080/api/health) |

---

## 📚 Документація

| Документ | Опис |
|---|---|
| [README.md](README.md) | Загальна інформація про проєкт |
| [SDLC.md](SDLC.md) | Життєвий цикл розробки |
| [SDD.md](SDD.md) | Архітектура та проєктування системи |
| [schema.sql](src/main/resources/db/schema.sql) | Структура бази даних |
| [pom.xml](pom.xml) | Конфігурація Maven та залежності |

---

## 📈 Поточний стан розробки

<div align="center">

![Database](https://img.shields.io/badge/Database-Ready-brightgreen?style=for-the-badge)
![Repository](https://img.shields.io/badge/Repository_Layer-Ready-brightgreen?style=for-the-badge)
![Authentication](https://img.shields.io/badge/Authentication-Ready-brightgreen?style=for-the-badge)
![Frontend](https://img.shields.io/badge/Frontend-In_Development-yellow?style=for-the-badge)

</div>

| Показник | Кількість |
|---|---:|
| Таблиці бази даних | 6 |
| Репозиторії | 7 |
| Сервіси | 2 |
| HTTP-контролери | 4 |
| DTO | 3 |
| Власні винятки | 3 |
| Маршрути Authentication API | 4 |
| Тестові класи | 11 |
| Інтеграційні тести PostgreSQL | 60 |
| Модульні тести | 48 |
| HTTP API тести | 21 |
| Успішно пройдені тести | **129/129** |

На поточному етапі реалізовано фундамент вебзастосунку, шар доступу до даних та модуль автентифікації з підтримкою користувацьких сесій.

Наступні етапи розробки передбачають створення інтерфейсу реєстрації та входу, особистого кабінету, конструктора опитувань та основного Survey API.

---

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
![JUnit](https://img.shields.io/badge/Tested_with-JUnit_5-green?style=flat-square&logo=junit5)
![Mockito](https://img.shields.io/badge/Mocked_with-Mockito-brightgreen?style=flat-square)

🚧 Project is under active development 🚧

© 2026 SurveyHub

</div>
