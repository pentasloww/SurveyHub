
# 📊 SurveyHub

<div align="center">

### Система онлайн-опитувань

**Створюй опитування. Збирай відповіді. Аналізуй результати.**

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-blue?style=for-the-badge&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Build-red?style=for-the-badge&logo=apachemaven)
![Tests](https://img.shields.io/badge/Tests-90%2F90_Passed-brightgreen?style=for-the-badge)
![Status](https://img.shields.io/badge/Status-In_Development-yellow?style=for-the-badge)

![Security](https://img.shields.io/badge/Security-PBKDF2-blueviolet?style=flat-square)
![Architecture](https://img.shields.io/badge/Architecture-Layered-blue?style=flat-square)
![Framework](https://img.shields.io/badge/Framework-Pure_Java-orange?style=flat-square)

</div>

---

## 📖 Про проєкт

**SurveyHub** — вебзастосунок для створення, проведення та аналізу онлайн-опитувань.

Система дозволятиме користувачам створювати власні опитування, додавати запитання різних типів, поширювати посилання серед респондентів та переглядати результати.

Проєкт розробляється в межах навчального курсу Java Professional без використання Spring Framework.

Основна мета проєкту — практичне застосування Java, JDBC, SQL, HTTP, багатошарової архітектури, принципів безпеки та автоматизованого тестування.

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
| Безпечне хешування паролів | ✅ Реалізовано |
| DTO для реєстрації та входу | ✅ Реалізовано |
| Валідація облікових даних | ✅ Реалізовано |
| Реєстрація на рівні сервісного шару | ✅ Реалізовано |
| Автентифікація на рівні сервісного шару | ✅ Реалізовано |
| Обробка помилок реєстрації та входу | ✅ Реалізовано |
| Керування користувацькими сесіями | 📋 Заплановано |
| HTTP API реєстрації та входу | 📋 Заплановано |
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

### Security

![PBKDF2](https://img.shields.io/badge/PBKDF2-HMAC_SHA256-blueviolet?style=flat-square)
![SecureRandom](https://img.shields.io/badge/Java-SecureRandom-green?style=flat-square)

- PBKDF2WithHmacSHA256
- SecureRandom
- MessageDigest
- Input Validation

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
    D --> H
    D --> I[Validation]
    D --> J[Security Utilities]
    D --> K[Custom Exceptions]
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
| Util | Допоміжні методи, валідація та хешування |
| Exception | Представлення помилок застосунку |

Основний шар доступу до даних реалізовано. Окремий `SubmissionRepository` забезпечує атомарне збереження проходження та відповідей через одне JDBC-підключення.

Розпочато реалізацію сервісного шару. Створено `AuthService`, DTO для реєстрації та входу, засоби валідації, хешування паролів і власні винятки.

Інтеграція сервісного шару з HTTP API буде виконана на наступних етапах.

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
│   │   │   │   └── Answer.java
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── SurveyRepository.java
│   │   │   │   ├── QuestionRepository.java
│   │   │   │   ├── QuestionOptionRepository.java
│   │   │   │   ├── ResponseRepository.java
│   │   │   │   ├── AnswerRepository.java
│   │   │   │   └── SubmissionRepository.java
│   │   │   ├── service/
│   │   │   │   └── AuthService.java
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
│           ├── repository/
│           │   ├── UserRepositoryTest.java
│           │   ├── SurveyRepositoryTest.java
│           │   ├── QuestionRepositoryTest.java
│           │   ├── QuestionOptionRepositoryTest.java
│           │   ├── ResponseRepositoryTest.java
│           │   ├── AnswerRepositoryTest.java
│           │   └── SubmissionRepositoryTest.java
│           ├── service/
│           │   └── AuthServiceTest.java
│           └── util/
│               └── PasswordUtilsTest.java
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

Репозиторій використовується сервісом автентифікації для реєстрації користувачів, перевірки унікальності облікових даних та пошуку облікових записів.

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

## ⚙️ Service Layer

Сервісний шар відповідає за бізнес-логіку застосунку та взаємодію між репозиторіями, моделями, DTO і допоміжними компонентами.

### AuthService

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)
![Tests](https://img.shields.io/badge/Unit_Tests-17%2F17-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| register() | Реєстрація нового користувача |
| login() | Перевірка облікових даних користувача |

Основні можливості:

- Перевірка вхідних даних.
- Перевірка унікальності імені користувача.
- Перевірка унікальності електронної пошти.
- Нормалізація email до нижнього регістру.
- Хешування пароля перед збереженням.
- Перевірка пароля під час входу.
- Обробка порушення обмеження унікальності PostgreSQL.
- Повернення даних користувача без пароля та його хешу.
- Передача помилок через власні винятки.

Для забезпечення можливості модульного тестування `UserRepository` може передаватися до `AuthService` через конструктор.

### Процес реєстрації

```mermaid
flowchart TD
    A[RegisterRequest] --> B[AuthValidator]
    B --> C{Дані коректні?}
    C -->|Ні| D[ValidationException]
    C -->|Так| E[Нормалізація email]
    E --> F[Перевірка унікальності]
    F --> G{Користувач існує?}
    G -->|Так| H[DuplicateUserException]
    G -->|Ні| I[PasswordUtils]
    I --> J[Хешування пароля]
    J --> K[UserRepository]
    K --> L[(PostgreSQL)]
    L --> M[UserResponse]
    K -->|Конфлікт унікальності| H
```

### Процес автентифікації

```mermaid
flowchart TD
    A[LoginRequest] --> B[AuthValidator]
    B --> C{Дані коректні?}
    C -->|Ні| D[ValidationException]
    C -->|Так| E[Нормалізація email]
    E --> F[UserRepository]
    F --> G{Користувача знайдено?}
    G -->|Ні| H[AuthenticationException]
    G -->|Так| I[PasswordUtils.verifyPassword]
    I --> J{Пароль правильний?}
    J -->|Ні| H
    J -->|Так| K[UserResponse]
```

На поточному етапі сервіс перевіряє облікові дані та повертає інформацію про користувача. Створення користувацьких сесій та інтеграція з HTTP API заплановані окремо.

## 📤 Data Transfer Objects

DTO використовуються для передачі даних між компонентами застосунку та відокремлення внутрішніх моделей від даних, які отримує клієнт.

| Клас | Поля | Призначення |
|---|---|---|
| RegisterRequest | username, email, password | Дані для реєстрації |
| LoginRequest | email, password | Дані для входу |
| UserResponse | id, username, email | Безпечне представлення користувача |

### Приклад даних реєстрації

```json
{
  "username": "survey_user",
  "email": "user@example.com",
  "password": "ExamplePassword123!"
}
```

### Приклад даних користувача

```json
{
  "id": 1,
  "username": "survey_user",
  "email": "user@example.com"
}
```

Наведені JSON-об'єкти демонструють структуру DTO для майбутнього HTTP API.

`UserResponse` не містить пароля або його хешу, що дозволяє уникнути передачі конфіденційних даних клієнту.

## 🛡 Input Validation

### AuthValidator

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)

| Метод | Призначення |
|---|---|
| validateRegistration() | Перевірка даних реєстрації |
| validateLogin() | Перевірка даних входу |

### Правила валідації

| Поле | Вимоги |
|---|---|
| Username | Від 3 до 50 символів |
| Username | Латинські літери, цифри та символ підкреслення |
| Email | Базова перевірка формату електронної пошти |
| Email | Не більше 255 символів |
| Password | Від 8 до 128 символів при реєстрації |
| Password | Непорожнє значення до 128 символів при вході |
| Request | Не може бути null |

Некоректні дані відхиляються до виконання операцій з базою даних.

Перевірка email визначає відповідність базовому формату, але не підтверджує існування поштової скриньки.

## ⚠️ Exception Handling

Для представлення помилок бізнес-логіки використовуються власні класи винятків.

| Виняток | Призначення |
|---|---|
| ValidationException | Некоректні вхідні дані |
| DuplicateUserException | Ім'я користувача або email вже використовується |
| AuthenticationException | Некоректні облікові дані |

Для неправильного пароля та неіснуючого email використовується однакове повідомлення:

```text
Invalid email or password
```

Це дозволяє не розкривати наявність облікового запису безпосередньо через текст помилки входу.

Помилка PostgreSQL з кодом SQLState `23505` під час збереження користувача перетворюється на `DuplicateUserException`.

Перетворення винятків на відповідні HTTP-статуси буде реалізовано під час створення API.

## 🔑 Password Hashing

### PasswordUtils

![Status](https://img.shields.io/badge/Status-Implemented-brightgreen?style=flat-square)
![Tests](https://img.shields.io/badge/Unit_Tests-13%2F13-brightgreen?style=flat-square)

Для захисту паролів користувачів використовується алгоритм PBKDF2 з HMAC-SHA256.

### Параметри хешування

| Параметр | Значення |
|---|---|
| Алгоритм | PBKDF2WithHmacSHA256 |
| Кількість ітерацій | 600 000 |
| Розмір salt | 128 біт |
| Розмір хешу | 256 біт |
| Генерація salt | SecureRandom |
| Кодування | Base64 |
| Порівняння хешів | MessageDigest.isEqual |

### Основні методи

| Метод | Призначення |
|---|---|
| hashPassword() | Створення хешу пароля |
| verifyPassword() | Перевірка пароля за збереженим хешем |

### Формат збереження

```text
iterations$salt$hash
```

Кількість ітерацій зберігається разом із salt та хешем, що дозволяє перевіряти паролі відповідно до параметрів, які використовувалися під час їх хешування.

### Процес хешування

```mermaid
flowchart LR
    A[Password] --> C[PBKDF2]
    B[Random Salt] --> C
    D[600000 Iterations] --> C
    C --> E[256-bit Hash]
    E --> F[Encoded Hash]
    F --> G[(PostgreSQL)]
```

Для кожного нового хешу генерується випадковий salt. Завдяки цьому однакові паролі зазвичай мають різні хеші.

Паролі користувачів, зареєстрованих через `AuthService`, не зберігаються у відкритому вигляді.

## 🌐 HTTP Endpoints

### Реалізовані маршрути

| Метод | Шлях | Призначення |
|---|---|---|
| GET | / | Головна сторінка |
| GET | /api/health | Перевірка доступності сервера |
| GET | /static/ | Статичні ресурси |

### Заплановані маршрути автентифікації

| Метод | Шлях | Призначення |
|---|---|---|
| POST | /api/auth/register | Реєстрація користувача |
| POST | /api/auth/login | Вхід в обліковий запис |
| POST | /api/auth/logout | Завершення користувацької сесії |
| GET | /api/auth/me | Отримання поточного користувача |

Заплановані маршрути ще не підключені до HTTP-сервера. Їхня остаточна структура може уточнюватися під час реалізації.

Перелік API буде розширюватися під час реалізації основного функціоналу застосунку.

## 🧪 Тестування

Для перевірки роботи застосунку використовуються JUnit 5 та Mockito.

Інтеграційні тести виконуються з використанням реальної бази даних PostgreSQL.

Модульні тести перевіряють окремі компоненти застосунку без необхідності підключення до бази даних.

<div align="center">

![Tests](https://img.shields.io/badge/Total_Tests-90-blue?style=for-the-badge)
![Passed](https://img.shields.io/badge/Passed-90-brightgreen?style=for-the-badge)
![Failed](https://img.shields.io/badge/Failed-0-success?style=for-the-badge)
![Success](https://img.shields.io/badge/Success_Rate-100%25-brightgreen?style=for-the-badge)

![Integration](https://img.shields.io/badge/Integration_Tests-60-blue?style=flat-square)
![Unit](https://img.shields.io/badge/Unit_Tests-30-blueviolet?style=flat-square)
![TestClasses](https://img.shields.io/badge/Test_Classes-9-orange?style=flat-square)

</div>

### Поточні результати

| Тестовий клас | Тип тестування | Кількість тестів | Результат |
|---|---|---:|---|
| UserRepositoryTest | Integration | 2/2 | ✅ Passed |
| SurveyRepositoryTest | Integration | 9/9 | ✅ Passed |
| QuestionRepositoryTest | Integration | 10/10 | ✅ Passed |
| QuestionOptionRepositoryTest | Integration | 10/10 | ✅ Passed |
| ResponseRepositoryTest | Integration | 10/10 | ✅ Passed |
| AnswerRepositoryTest | Integration | 12/12 | ✅ Passed |
| SubmissionRepositoryTest | Integration | 7/7 | ✅ Passed |
| PasswordUtilsTest | Unit | 13/13 | ✅ Passed |
| AuthServiceTest | Unit | 17/17 | ✅ Passed |
| **Всього** | **Integration + Unit** | **90/90** | **✅ Passed** |

Результати наведено за успішними запусками окремих тестових класів.

### Розподіл тестів

```mermaid
pie showData
    title SurveyHub Tests
    "Integration Tests" : 60
    "PasswordUtils Unit Tests" : 13
    "AuthService Unit Tests" : 17
```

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

### Integration Tests

Інтеграційні тести перевіряють:

- Збереження записів у PostgreSQL.
- Пошук за ідентифікатором.
- Пошук користувачів за електронною поштою та іменем.
- Отримання опитувань конкретного користувача.
- Пошук опитувань за унікальним токеном.
- Редагування та видалення записів.
- Зміну статусу публікації опитувань.
- Підтримку різних типів запитань.
- Правильний порядок запитань і варіантів відповідей.
- Обробку пошуку неіснуючих записів.
- Перевірку належності записів.
- Обмеження унікальності позицій.
- Каскадне видалення варіантів відповідей, проходжень та відповідей.
- Збереження та підрахунок проходжень.
- Збереження відповідей усіх трьох типів.
- Підрахунок вибраних варіантів.
- Обмеження допустимих комбінацій тексту та варіанта відповіді.
- Атомарне збереження проходження та відповідей.
- Відкат транзакції при помилці.
- Збереження попередніх успішних проходжень після відкату транзакції.

Тестові записи створюються під час виконання тестів та видаляються після завершення перевірки.

### PasswordUtils Unit Tests

Модульні тести хешування паролів перевіряють:

- Створення хешу пароля.
- Перевірку правильного пароля.
- Відхилення неправильного пароля.
- Генерацію різних хешів для однакових паролів.
- Обробку null під час хешування.
- Обробку порожнього пароля.
- Обробку пароля, що складається лише з пробілів.
- Обробку null під час перевірки пароля.
- Обробку відсутнього хешу.
- Обробку некоректного формату хешу.
- Перевірку допустимої кількості ітерацій.
- Обробку некоректного Base64.
- Підтримку Unicode у паролях.

### AuthService Unit Tests

| Категорія | Кількість тестів |
|---|---:|
| Реєстрація користувача | 1 |
| Хешування пароля перед збереженням | 1 |
| Нормалізація email | 2 |
| Обробка дублікатів | 3 |
| Валідація реєстрації | 4 |
| Успішна автентифікація | 1 |
| Некоректні облікові дані | 2 |
| Валідація входу | 2 |
| Обробка помилок бази даних | 1 |
| **Всього** | **17** |

Для тестування `AuthService` використовується Mockito, який дозволяє імітувати поведінку `UserRepository` та перевіряти взаємодію між компонентами.

```mermaid
flowchart LR
    A[JUnit 5] --> B[AuthServiceTest]
    B --> C[AuthService]
    C --> D[Mock UserRepository]
    C --> E[AuthValidator]
    C --> F[PasswordUtils]
```

Під час модульного тестування реальне підключення до PostgreSQL не використовується. Валідація та хешування паролів виконуються справжніми компонентами застосунку.

### Запуск усіх тестів

Перед запуском інтеграційних тестів необхідно налаштувати PostgreSQL, створити таблиці та встановити змінну середовища `DB_PASSWORD`.

Тести можна запускати через IntelliJ IDEA або Maven:

```bash
mvn test
```

### Запуск тестів хешування

```bash
mvn -Dtest=PasswordUtilsTest test
```

### Запуск тестів AuthService

```bash
mvn -Dtest=AuthServiceTest test
```

Для запуску `PasswordUtilsTest` та `AuthServiceTest` підключення до PostgreSQL і змінна середовища `DB_PASSWORD` не потрібні.

На поточному етапі інтеграційні тести використовують локальну базу даних розробки. Надалі передбачається налаштування окремої тестової бази даних.

Інтеграційні тести охоплюють усі сім класів репозиторіїв. Також реалізовано модульне тестування хешування паролів та сервісу автентифікації.

Тестування HTTP API заплановано на наступні етапи.

## 🔐 Безпека

### Реалізовано

- Використання параметризованих SQL-запитів для захисту від SQL-ін'єкцій.
- Збереження пароля бази даних у змінній середовища.
- Обмеження цілісності даних на рівні PostgreSQL.
- Перевірка ідентифікатора власника під час операцій з опитуваннями.
- Перевірка належності запитань та варіантів під час їх редагування та видалення.
- Автоматичне закриття підключень до бази даних.
- Транзакційне збереження проходжень та відповідей.
- Хешування паролів за допомогою PBKDF2WithHmacSHA256.
- Використання випадкового salt для кожного хешу.
- Використання 600 000 ітерацій хешування.
- Перевірка паролів через MessageDigest.isEqual.
- Валідація даних реєстрації та входу.
- Перевірка унікальності облікових даних.
- Обробка конфліктів унікальності на рівні сервісу.
- Використання DTO без конфіденційних полів у відповідях.
- Однакові повідомлення для неправильного пароля та неіснуючого email під час входу.

### Заплановано

- Генерація захищених токенів сесій.
- Керування користувацькими сесіями.
- Обмеження терміну дії сесій.
- Захищені параметри cookie.
- Перевірка прав доступу на рівні сервісного шару.
- Перевірка коректності відповідей респондентів.
- Централізована обробка HTTP-помилок.
- Обмеження кількості спроб входу.
- Зменшення різниці часу відповіді для невдалих спроб входу.
- Використання HTTPS у разі розгортання застосунку.

## 📌 Етапи розробки

### Етап 1. Підготовка проєкту

![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=flat-square)

- [x] Створення GitHub-репозиторію
- [x] Налаштування Maven
- [x] Підключення залежностей
- [x] Підготовка SDLC та SDD
- [x] Формування структури проєкту

### Етап 2. Сервер та база даних

![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=flat-square)

- [x] Створення HTTP-сервера
- [x] Налаштування конфігурації сервера
- [x] Реалізація Health Endpoint
- [x] Налаштування PostgreSQL
- [x] Створення SQL-схеми
- [x] Реалізація JDBC-підключення
- [x] Налаштування змінних середовища

### Етап 3. Backend — Repository Layer

![Status](https://img.shields.io/badge/Status-Completed-brightgreen?style=flat-square)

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

![Status](https://img.shields.io/badge/Status-In_Progress-yellow?style=flat-square)

- [x] Хешування паролів
- [x] Модульні тести PasswordUtils
- [x] Створення DTO для реєстрації та входу
- [x] Реалізація власних винятків автентифікації
- [x] Валідація облікових даних
- [x] Реєстрація користувачів на рівні сервісу
- [x] Автентифікація користувачів на рівні сервісу
- [x] Модульні тести AuthService
- [ ] Модель користувацької сесії
- [ ] Керування сесіями
- [ ] Тестування користувацьких сесій
- [ ] HTTP API реєстрації
- [ ] HTTP API входу
- [ ] HTTP API виходу
- [ ] Отримання поточного користувача
- [ ] Тестування Authentication API
- [ ] Сервіс керування опитуваннями
- [ ] Сервіс керування запитаннями
- [ ] Сервіс проходження опитувань
- [ ] Інтеграція транзакційного збереження із сервісом проходження
- [ ] Сервіс статистики
- [ ] Експорт результатів у CSV
- [ ] Реалізація основного HTTP API
- [ ] Тестування решти бізнес-логіки

### Етап 5. Frontend

![Status](https://img.shields.io/badge/Status-In_Progress-yellow?style=flat-square)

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

![Status](https://img.shields.io/badge/Status-Planned-lightgrey?style=flat-square)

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

<div align="center">

![Database](https://img.shields.io/badge/Database-Ready-brightgreen?style=for-the-badge)
![Repository](https://img.shields.io/badge/Repository_Layer-Ready-brightgreen?style=for-the-badge)
![Auth](https://img.shields.io/badge/Auth_Service-Ready-brightgreen?style=for-the-badge)
![API](https://img.shields.io/badge/HTTP_API-In_Development-yellow?style=for-the-badge)

</div>

### Поточні показники

| Показник | Кількість |
|---|---:|
| Таблиці бази даних | 6 |
| Класи моделей сутностей | 6 |
| Enum типів запитань | 1 |
| Репозиторії | 7 |
| Сервіси | 1 |
| DTO | 3 |
| Власні винятки | 3 |
| Допоміжні класи | 3 |
| HTTP-контролери | 3 |
| Тестові класи | 9 |
| Інтеграційні тести | 60 |
| Модульні тести | 30 |
| Успішно пройдені тести | 90/90 |

На поточному етапі створено основу вебзастосунку, налаштовано HTTP-сервер, реалізовано структуру бази даних та основні операції доступу до даних.

Реалізовано шість репозиторіїв сутностей та окремий `SubmissionRepository` для транзакційного збереження проходжень.

Розроблено сервіс реєстрації та автентифікації користувачів, засоби безпечного хешування паролів, DTO, валідацію облікових даних та обробку винятків.

Усі 90 тестів успішно пройдено за результатами запусків окремих тестових класів.

Наступним етапом є реалізація користувацьких сесій, інтеграція `AuthService` з HTTP API та створення інтерфейсу реєстрації й входу.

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
