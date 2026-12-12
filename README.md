<div align="center">

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:312E81,50:6366F1,100:8B5CF6&height=230&section=header&text=SurveyHub&fontSize=75&fontColor=FFFFFF&animation=fadeIn&fontAlignY=38&desc=Create.%20Share.%20Analyze.&descAlignY=62&descSize=20"/>

### Платформа для створення та аналізу онлайн-опитувань

*Від запитання до результату — в одному застосунку.*

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Apache_Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)

![Tests](https://img.shields.io/badge/Tests-222%2F222-22C55E?style=flat-square)
![Architecture](https://img.shields.io/badge/Architecture-Layered-6366F1?style=flat-square)
![Framework](https://img.shields.io/badge/Backend-Pure_Java-8B5CF6?style=flat-square)
![Status](https://img.shields.io/badge/Core_Features-Completed-22C55E?style=flat-square)

[Про проєкт](#-про-проєкт) •
[Можливості](#-функціональні-можливості) •
[Архітектура](#-архітектура) •
[API](#-http-api) •
[Тестування](#-тестування) •
[Запуск](#-локальний-запуск)

</div>

---

## 📖 Про проєкт

**SurveyHub** — вебзастосунок, призначений для створення, проведення та аналізу онлайн-опитувань.

Платформа дозволяє користувачам самостійно створювати опитування, налаштовувати запитання, поширювати посилання серед респондентів, переглядати статистику та експортувати результати для подальшого аналізу.

Респондентам не потрібно створювати обліковий запис. Для проходження опитування достатньо отримати унікальне посилання.

Проєкт розроблено в межах навчального курсу **Java Professional**.

> Особливістю SurveyHub є реалізація серверної частини на чистій Java без використання Spring Framework. Це дозволило самостійно реалізувати обробку HTTP-запитів, бізнес-логіку, автентифікацію, керування сесіями та взаємодію з базою даних.

### Проєкт у цифрах

<div align="center">

| Автоматизовані тести | Таблиці БД | Типи запитань | Основні ролі |
|:---:|:---:|:---:|:---:|
| **222** | **6** | **3** | **2** |
| Успішно пройдено | PostgreSQL | Гнучкий конструктор | Автор і респондент |

</div>

---

## ✨ Функціональні можливості

<table>
<tr>
<td width="50%" valign="top">

### 👤 Обліковий запис

- Реєстрація користувачів
- Вхід за електронною поштою
- Особистий кабінет
- Керування сесіями
- Безпечне збереження паролів
- Вихід з облікового запису

</td>
<td width="50%" valign="top">

### 📝 Конструктор опитувань

- Створення опитувань
- Редагування назви та опису
- Додавання запитань
- Налаштування варіантів відповідей
- Обов'язкові та необов'язкові запитання
- Видалення опитувань

</td>
</tr>
<tr>
<td width="50%" valign="top">

### 🔗 Публікація

- Генерація унікального посилання
- Публікація опитування
- Зняття з публікації
- Копіювання посилання
- Анонімне проходження
- Перевірка коректності відповідей

</td>
<td width="50%" valign="top">

### 📊 Аналітика

- Підрахунок проходжень
- Статистика за запитаннями
- Розрахунок відсотків голосування
- Візуалізація результатів
- Перегляд текстових відповідей
- Експорт статистики у CSV

</td>
</tr>
</table>

### Підтримувані типи запитань

| Тип | Формат | Приклад |
|---|---|---|
| `SINGLE_CHOICE` | Один варіант | Яка ваша улюблена мова програмування? |
| `MULTIPLE_CHOICE` | Декілька варіантів | Які технології ви використовуєте? |
| `TEXT` | Довільний текст | Що б ви запропонували покращити? |

---

## 🔄 Сценарій використання

```mermaid
flowchart LR
    A["👤 Реєстрація"] --> B["📝 Створення"]
    B --> C["❓ Запитання"]
    C --> D["🔗 Публікація"]
    D --> E["📥 Відповіді"]
    E --> F["📊 Статистика"]
    F --> G["📄 CSV"]

    classDef primary fill:#6366f1,stroke:#4338ca,color:#fff
    classDef secondary fill:#8b5cf6,stroke:#7c3aed,color:#fff
    classDef result fill:#16a34a,stroke:#15803d,color:#fff

    class A,B,C primary
    class D,E secondary
    class F,G result
```

Автор опитування керує його вмістом через особистий кабінет. Після публікації респонденти можуть заповнювати форму за посиланням, а отримані відповіді стають доступними для аналізу власнику опитування.

---

## 🛠 Технологічний стек

<div align="center">

<img src="https://skillicons.dev/icons?i=java,maven,postgres,html,css,js,idea,git,github&perline=9"/>

</div>

| Напрям | Технології | Призначення |
|---|---|---|
| Backend | Java 21, HttpServer | Серверна частина та HTTP API |
| Database | PostgreSQL 18, SQL, JDBC | Збереження та обробка даних |
| Frontend | HTML5, CSS3, JavaScript | Інтерфейс користувача |
| Serialization | Gson | Обробка JSON |
| Security | JCA, PBKDF2, SecureRandom | Захист облікових даних |
| Testing | JUnit 5, Mockito | Автоматизоване тестування |
| Build | Apache Maven | Збірка та керування залежностями |
| Development | IntelliJ IDEA, pgAdmin 4 | Розробка та робота з БД |
| Version Control | Git, GitHub | Контроль версій |

### Чому Pure Java?

Відмова від використання готового backend-фреймворку дозволила детальніше розібратися з принципами роботи вебзастосунків:

- Обробкою HTTP-запитів та маршрутизацією.
- Передачею даних між клієнтом і сервером.
- Організацією багатошарової архітектури.
- Роботою з JDBC та SQL-транзакціями.
- Реалізацією автентифікації та користувацьких сесій.
- Обробкою винятків та тестуванням компонентів.

---

## 🏗 Архітектура

SurveyHub побудовано за принципами багатошарової архітектури. Кожен шар має окрему відповідальність, що спрощує підтримку, тестування та подальше розширення застосунку.

```mermaid
flowchart TD
    A["Web Browser<br/>HTML · CSS · JavaScript"]
    B["Java HTTP Server"]
    C["Controller Layer"]
    D["Service Layer"]
    E["Repository Layer"]
    F[("PostgreSQL")]

    G["DTO"]
    H["Domain Models"]
    I["Validation"]
    J["Security & Sessions"]

    A <-->|HTTP / JSON| B
    B <--> C
    C <--> D
    D <--> E
    E <-->|JDBC / SQL| F

    C --- G
    D --- H
    D --- I
    C --- J

    classDef frontend fill:#8b5cf6,stroke:#7c3aed,color:#fff
    classDef backend fill:#6366f1,stroke:#4338ca,color:#fff
    classDef database fill:#2563eb,stroke:#1d4ed8,color:#fff
    classDef support fill:#475569,stroke:#334155,color:#fff

    class A frontend
    class B,C,D,E backend
    class F database
    class G,H,I,J support
```

### Розподіл відповідальності

| Шар | Відповідальність |
|---|---|
| `controller` | Маршрутизація, HTTP-запити, JSON та статуси відповідей |
| `service` | Бізнес-логіка, перевірка доступу, керування опитуваннями |
| `repository` | SQL-запити, CRUD-операції та транзакції |
| `model` | Сутності предметної області |
| `dto` | Передача даних між компонентами |
| `config` | Налаштування HTTP-сервера та PostgreSQL |
| `util` | Валідація, хешування та допоміжні HTTP-методи |
| `exception` | Власні винятки застосунку |

### Структура проєкту

```text
SurveyHub/
│
├── src/
│   ├── main/
│   │   ├── java/com/surveyhub/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   ├── util/
│   │   │   └── Main.java
│   │   │
│   │   └── resources/
│   │       ├── db/
│   │       │   └── schema.sql
│   │       └── static/
│   │           ├── index.html
│   │           ├── register.html
│   │           ├── login.html
│   │           ├── dashboard.html
│   │           ├── editor.html
│   │           ├── statistics.html
│   │           └── style.css
│   │
│   └── test/
│       └── java/com/surveyhub/
│           ├── controller/
│           ├── repository/
│           ├── service/
│           └── util/
│
├── pom.xml
├── README.md
├── SDLC.md
├── SDD.md
└── .gitignore
```

*Наведено основну структуру проєкту без переліку всіх допоміжних класів та ресурсів.*

<details>
<summary><b>Основні сервісні компоненти</b></summary>

<br>

| Компонент | Призначення |
|---|---|
| `AuthService` | Реєстрація та автентифікація |
| `SessionService` | Керування користувацькими сесіями |
| `SurveyService` | Створення, редагування та публікація опитувань |
| `QuestionService` | Керування запитаннями |
| `PublicSurveyService` | Публічний доступ та проходження опитувань |
| `StatisticsService` | Отримання статистики |
| `CsvExportService` | Формування CSV-файлів |

</details>

<details>
<summary><b>Компоненти доступу до даних</b></summary>

<br>

| Репозиторій | Призначення |
|---|---|
| `UserRepository` | Облікові записи |
| `SurveyRepository` | Опитування |
| `QuestionRepository` | Запитання |
| `QuestionOptionRepository` | Варіанти відповідей |
| `ResponseRepository` | Проходження опитувань |
| `AnswerRepository` | Відповіді респондентів |
| `SubmissionRepository` | Транзакційне збереження відповідей |
| `QuestionEditorRepository` | Транзакційне редагування запитань |
| `StatisticsRepository` | Агрегація та аналіз даних |

</details>

---

## 🗄 База даних

Для збереження інформації використовується PostgreSQL. Структура бази даних складається із шести взаємопов'язаних таблиць.

### Entity Relationship Diagram

```mermaid
erDiagram
    USERS ||--o{ SURVEYS : creates
    SURVEYS ||--o{ QUESTIONS : contains
    QUESTIONS ||--o{ QUESTION_OPTIONS : provides
    SURVEYS ||--o{ RESPONSES : receives
    RESPONSES ||--o{ ANSWERS : includes
    QUESTIONS ||--o{ ANSWERS : receives
    QUESTION_OPTIONS o|--o{ ANSWERS : selected

    USERS {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password_hash
        timestamp created_at
    }

    SURVEYS {
        bigint id PK
        bigint user_id FK
        varchar title
        text description
        varchar share_token UK
        boolean published
        timestamp created_at
    }

    QUESTIONS {
        bigint id PK
        bigint survey_id FK
        text question_text
        varchar question_type
        boolean required
        integer position
    }

    QUESTION_OPTIONS {
        bigint id PK
        bigint question_id FK
        text option_text
        integer position
    }

    RESPONSES {
        bigint id PK
        bigint survey_id FK
        timestamp submitted_at
    }

    ANSWERS {
        bigint id PK
        bigint response_id FK
        bigint question_id FK
        bigint option_id FK
        text answer_text
    }
```

### Принципи організації даних

- Первинні та зовнішні ключі забезпечують зв'язки між сутностями.
- Обмеження `UNIQUE` запобігають дублюванню облікових даних і токенів.
- Обмеження `CHECK` контролюють допустимі значення.
- Каскадне видалення забезпечує очищення залежних записів.
- Позиції запитань і варіантів визначають порядок відображення.
- Відповіді респондентів не прив'язуються до облікових записів.

Повна SQL-схема доступна у файлі [`schema.sql`](src/main/resources/db/schema.sql).

### Транзакційне збереження відповідей

Проходження опитування та всі пов'язані відповіді зберігаються в межах однієї транзакції.

```mermaid
flowchart TD
    A["Отримання відповідей"] --> B["Валідація"]
    B --> C{"Дані коректні?"}
    C -->|Ні| D["Відхилення запиту"]
    C -->|Так| E["BEGIN TRANSACTION"]
    E --> F["Збереження проходження"]
    F --> G["Пакетне збереження відповідей"]
    G --> H{"Операція успішна?"}
    H -->|Так| I["COMMIT"]
    H -->|Ні| J["ROLLBACK"]
    F -->|Помилка| J

    classDef success fill:#16a34a,stroke:#15803d,color:#fff
    classDef error fill:#dc2626,stroke:#b91c1c,color:#fff

    class I success
    class D,J error
```

У разі помилки транзакція скасовується, що запобігає частковому збереженню результатів.

---

## 🔐 Безпека

Безпека реалізована на рівні автентифікації, доступу до ресурсів, валідації та роботи з базою даних.

### Захист паролів

![PBKDF2](https://img.shields.io/badge/PBKDF2-HMAC_SHA256-8B5CF6?style=flat-square)
![Iterations](https://img.shields.io/badge/Iterations-600000-6366F1?style=flat-square)

| Параметр | Значення |
|---|---|
| Алгоритм | `PBKDF2WithHmacSHA256` |
| Кількість ітерацій | 600 000 |
| Розмір salt | 128 біт |
| Розмір хешу | 256 біт |
| Генератор випадкових значень | `SecureRandom` |
| Порівняння хешів | `MessageDigest.isEqual` |

Формат збереження хешу:

```text
iterations$salt$hash
```

Паролі користувачів не зберігаються у відкритому вигляді та не передаються у відповідях API.

### Автентифікація та сесії

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as AuthController
    participant S as AuthService
    participant R as UserRepository
    participant T as SessionService

    B->>C: POST /api/auth/login
    C->>S: Validate credentials
    S->>R: Find user by email
    R-->>S: User data
    S->>S: Verify password
    S-->>C: UserResponse
    C->>T: Create session
    T-->>C: Session token
    C-->>B: Set-Cookie + JSON

    B->>C: GET /api/auth/me
    C->>T: Validate session
    T-->>C: User ID
    C-->>B: Current user

    B->>C: POST /api/auth/logout
    C->>T: Invalidate session
    C-->>B: Clear cookie
```

Сесії зберігаються в оперативній пам'яті сервера та мають обмежений термін дії. Для передачі токена використовується cookie `surveyhub_session` з параметрами `HttpOnly` та `SameSite=Lax`.

### Реалізовані механізми захисту

| Механізм | Призначення |
|---|---|
| PreparedStatement | Захист параметризованих SQL-запитів від SQL Injection |
| Password Hashing | Безпечне збереження паролів |
| Session Validation | Перевірка автентифікації |
| Ownership Validation | Обмеження доступу до чужих опитувань |
| Input Validation | Перевірка вхідних даних |
| Request Size Limits | Обмеження розміру окремих HTTP-запитів |
| CSV Escaping | Екранування спеціальних символів |
| CSV Formula Protection | Зниження ризику виконання формул при відкритті CSV |
| Environment Variables | Збереження пароля БД поза вихідним кодом |

---

## 🌐 HTTP API

Взаємодія клієнтської та серверної частин здійснюється через HTTP API. Основним форматом обміну даними є JSON.

**Base URL**

```text
http://localhost:8080
```

### Authentication API

| Метод | Endpoint | Призначення |
|---|---|---|
| `POST` | `/api/auth/register` | Реєстрація |
| `POST` | `/api/auth/login` | Вхід |
| `POST` | `/api/auth/logout` | Вихід |
| `GET` | `/api/auth/me` | Поточний користувач |

### Survey API

| Метод | Endpoint | Призначення |
|---|---|---|
| `GET` | `/api/surveys` | Список власних опитувань |
| `POST` | `/api/surveys` | Створення опитування |
| `GET` | `/api/surveys/{id}` | Отримання опитування |
| `PUT` | `/api/surveys/{id}` | Редагування |
| `DELETE` | `/api/surveys/{id}` | Видалення |
| `POST` | `/api/surveys/{id}/publish` | Публікація |
| `POST` | `/api/surveys/{id}/unpublish` | Зняття з публікації |

### Question API

| Метод | Endpoint | Призначення |
|---|---|---|
| `GET` | `/api/questions/{surveyId}` | Список запитань |
| `POST` | `/api/questions/{surveyId}` | Створення запитання |
| `GET` | `/api/questions/{surveyId}/{questionId}` | Отримання запитання |
| `PUT` | `/api/questions/{surveyId}/{questionId}` | Редагування |
| `DELETE` | `/api/questions/{surveyId}/{questionId}` | Видалення |

### Public Survey API

| Метод | Endpoint | Призначення |
|---|---|---|
| `GET` | `/api/public/surveys/{token}` | Отримання опублікованого опитування |

Публічний API також підтримує надсилання відповідей без автентифікації респондента.

### Statistics API

| Метод | Endpoint | Призначення |
|---|---|---|
| `GET` | `/api/statistics/{surveyId}` | Статистика опитування |
| `GET` | `/api/statistics/{surveyId}/export` | Завантаження CSV |

### System API

| Метод | Endpoint | Призначення |
|---|---|---|
| `GET` | `/api/health` | Перевірка доступності сервера |

<details>
<summary><b>Приклад створення опитування</b></summary>

<br>

**POST /api/surveys**

```json
{
  "title": "Опитування студентів",
  "description": "Дослідження якості навчального процесу"
}
```

Приклад відповіді:

```json
{
  "id": 1,
  "title": "Опитування студентів",
  "description": "Дослідження якості навчального процесу",
  "shareToken": "a1b2c3d4e5f678901234567890abcdef",
  "published": false,
  "createdAt": "2026-12-12T12:00:00",
  "responseCount": 0
}
```

</details>

<details>
<summary><b>Приклад створення запитання</b></summary>

<br>

**POST /api/questions/1**

```json
{
  "questionText": "Які мови програмування ви вивчаєте?",
  "questionType": "MULTIPLE_CHOICE",
  "required": true,
  "options": [
    "Java",
    "Python",
    "JavaScript",
    "C++"
  ]
}
```

</details>

<details>
<summary><b>HTTP-коди відповідей</b></summary>

<br>

| Код | Значення |
|---|---|
| `200 OK` | Успішне виконання |
| `201 Created` | Ресурс створено |
| `400 Bad Request` | Некоректні вхідні дані |
| `401 Unauthorized` | Необхідна автентифікація |
| `404 Not Found` | Ресурс не знайдено або недоступний |
| `405 Method Not Allowed` | Метод не підтримується |
| `409 Conflict` | Конфлікт облікових даних |
| `413 Payload Too Large` | Перевищено допустимий розмір запиту |
| `500 Internal Server Error` | Внутрішня помилка сервера |

Приклад повідомлення про помилку:

```json
{
  "error": "Authentication required"
}
```

</details>

---

## 📊 Статистика та експорт

Після отримання відповідей власник опитування може переглянути результати безпосередньо в особистому кабінеті.

Система відображає:

- Загальну кількість проходжень опитування.
- Кількість запитань.
- Кількість респондентів, які відповіли на кожне запитання.
- Кількість пропущених запитань.
- Кількість голосів за кожен варіант.
- Відсотковий розподіл відповідей.
- Текстові відповіді респондентів.

### Розрахунок відсотків

Відсоток голосів за варіант визначається відносно кількості респондентів, які відповіли на відповідне запитання.

```text
Percentage = (Option votes / Answered respondents) × 100
```

Для запитань з множинним вибором сума відсотків може перевищувати 100%, оскільки один респондент може обрати декілька варіантів.

```mermaid
pie showData
    title Приклад результатів запитання
    "Java" : 50
    "Python" : 25
    "JavaScript" : 15
    "C++" : 10
```

*Діаграма наведена для демонстрації принципу представлення результатів запитання з одним варіантом відповіді.*

### CSV Export

Результати можна завантажити у форматі CSV для подальшого аналізу в Microsoft Excel або інших табличних редакторах.

Особливості експорту:

- Кодування UTF-8 з BOM.
- Підтримка українських символів.
- Розділення значень комами.
- Екранування лапок та спеціальних символів.
- Експорт текстових відповідей і статистики голосування.
- Перевірка прав доступу власника опитування.

---

## 🧪 Тестування

<div align="center">

![Total](https://img.shields.io/badge/Total_Tests-222-6366F1?style=for-the-badge)
![Passed](https://img.shields.io/badge/Passed-222-22C55E?style=for-the-badge)
![Failed](https://img.shields.io/badge/Failed-0-22C55E?style=for-the-badge)

### 100% Test Success Rate

![Progress](https://progress-bar.xyz/100/?title=Tests%20Passed&width=500&color=22C55E)

![JUnit](https://img.shields.io/badge/JUnit_5-25A162?style=flat-square&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-78A641?style=flat-square)
![Integration](https://img.shields.io/badge/PostgreSQL-Integration_Tests-4169E1?style=flat-square)

</div>

### Результат комплексного запуску

| Показник | Результат |
|---|---:|
| Загальна кількість тестів | 222 |
| Успішно пройдено | 222 |
| Провалено | 0 |
| Успішність | 100% |
| Час виконання | 54,04 с |
| Код завершення | 0 |

Останній комплексний запуск виконано через JUnit в IntelliJ IDEA **12 грудня 2026 року**.

### Стратегія тестування

```mermaid
flowchart TD
    A["SurveyHub Test Suite"]

    A --> B["Unit Tests"]
    A --> C["Integration Tests"]
    A --> D["HTTP API Tests"]

    B --> E["Business Logic"]
    B --> F["Validation"]
    B --> G["Security & CSV"]

    C --> H["PostgreSQL"]
    C --> I["Transactions"]
    C --> J["Statistics"]

    D --> K["Controllers"]
    D --> L["HTTP Status Codes"]
    D --> M["JSON & Cookies"]

    classDef root fill:#6366f1,stroke:#4338ca,color:#fff
    classDef category fill:#8b5cf6,stroke:#7c3aed,color:#fff
    classDef leaf fill:#475569,stroke:#334155,color:#fff

    class A root
    class B,C,D category
    class E,F,G,H,I,J,K,L,M leaf
```

| Категорія | Що перевіряється |
|---|---|
| Repository Tests | CRUD, зв'язки, SQL-запити та цілісність даних |
| Transaction Tests | Атомарність збереження та rollback |
| Authentication Tests | Реєстрація, вхід та обробка винятків |
| Session Tests | Створення, перевірка та завершення сесій |
| Validation Tests | Коректність запитань та відповідей |
| HTTP API Tests | HTTP-статуси, маршрути, JSON та cookie |
| Statistics Tests | Підрахунок відповідей, відсотків і пропущених запитань |
| CSV Export Tests | Формат, кодування, екранування та захист від формул |

### Запуск тестів

Перед запуском інтеграційних тестів необхідно налаштувати PostgreSQL, виконати SQL-схему та встановити змінну середовища `DB_PASSWORD`.

```bash
mvn test
```

Запуск окремих тестових класів:

```bash
mvn -Dtest=AuthServiceTest test
mvn -Dtest=SubmissionValidatorTest test
mvn -Dtest=StatisticsRepositoryTest test
mvn -Dtest=CsvExportServiceTest test
```

Також усі тести можна запустити через IntelliJ IDEA, створивши JUnit-конфігурацію для пакета `com.surveyhub`.

> 100% успішність означає, що всі наявні автоматизовані тести пройдено. Цей показник не є відсотком покриття вихідного коду.

---

## 💻 Локальний запуск

### Системні вимоги

| Компонент | Версія |
|---|---|
| Java JDK | 21 |
| PostgreSQL | 18 |
| Apache Maven | 3.x |
| IDE | IntelliJ IDEA або інше середовище розробки |

### 1. Клонування репозиторію

```bash
git clone https://github.com/pentasloww/SurveyHub.git
cd SurveyHub
```

### 2. Створення бази даних

Відкрити pgAdmin або PostgreSQL CLI та виконати:

```sql
CREATE DATABASE surveyhub;
```

Підключитися до створеної бази даних і виконати SQL-скрипт:

```text
src/main/resources/db/schema.sql
```

### 3. Налаштування підключення

За замовчуванням використовуються такі параметри:

| Параметр | Значення |
|---|---|
| Host | localhost |
| Port | 5432 |
| Database | surveyhub |
| Username | postgres |
| Password | Environment variable |

Встановити змінну середовища `DB_PASSWORD`.

**Windows PowerShell**

```powershell
$env:DB_PASSWORD = "your_database_password"
```

**Linux / macOS**

```bash
export DB_PASSWORD="your_database_password"
```

При запуску через IntelliJ IDEA змінну необхідно додати до Environment variables відповідної Run Configuration.

> Не додавайте справжній пароль бази даних до вихідного коду, README або Git-репозиторію.

### 4. Збірка

```bash
mvn clean compile
```

Якщо Maven не встановлено окремо, можна використати Bundled Maven в IntelliJ IDEA.

### 5. Запуск сервера

Відкрити клас:

```text
src/main/java/com/surveyhub/Main.java
```

Запустити метод `main()` через IntelliJ IDEA.

Очікуваний результат у консолі:

```text
Database connection successful!
SurveyHub server started
http://localhost:8080
```

### 6. Відкрити застосунок

<div align="center">

[![Open SurveyHub](https://img.shields.io/badge/Open-SurveyHub-6366F1?style=for-the-badge&logo=googlechrome&logoColor=white)](http://localhost:8080)

</div>

| Сторінка | Адреса |
|---|---|
| Головна | [localhost:8080](http://localhost:8080) |
| Реєстрація | [Register](http://localhost:8080/static/register.html) |
| Вхід | [Login](http://localhost:8080/static/login.html) |
| Особистий кабінет | [Dashboard](http://localhost:8080/static/dashboard.html) |
| Стан сервера | [Health Check](http://localhost:8080/api/health) |

Посилання доступні після запуску застосунку на локальному комп'ютері.

---

## 📈 Етапи розробки

Розробка виконувалася поступово, з розподілом функціоналу на окремі логічні етапи та використанням Git для контролю версій.

```mermaid
flowchart LR
    A["01<br/>Planning"]
    B["02<br/>Infrastructure"]
    C["03<br/>Database"]
    D["04<br/>Authentication"]
    E["05<br/>Survey Management"]
    F["06<br/>Frontend"]
    G["07<br/>Analytics"]
    H["08<br/>Testing"]

    A --> B --> C --> D --> E --> F --> G --> H

    classDef done fill:#6366f1,stroke:#4338ca,color:#fff
    classDef final fill:#16a34a,stroke:#15803d,color:#fff

    class A,B,C,D,E,F,G done
    class H final
```

| Етап | Результат | Статус |
|---|---|:---:|
| Планування | Визначення вимог та архітектури | ✅ |
| Інфраструктура | Maven, HTTP-сервер, конфігурація | ✅ |
| База даних | SQL-схема, моделі та репозиторії | ✅ |
| Автентифікація | Реєстрація, вхід та сесії | ✅ |
| Опитування | CRUD, конструктор та публікація | ✅ |
| Frontend | Вебінтерфейс користувача | ✅ |
| Аналітика | Статистика та CSV | ✅ |
| Автоматизоване тестування | 222 успішні тести | ✅ |

---

## 🔮 Подальший розвиток

Основний функціонал навчального проєкту реалізовано. Архітектура дозволяє розширювати систему без повної переробки застосунку.

Можливі напрями розвитку:

- [ ] Розгортання застосунку на віддаленому сервері.
- [ ] Використання HTTPS та Secure cookie.
- [ ] Додатковий захист від CSRF.
- [ ] Обмеження кількості спроб входу.
- [ ] Окрема база даних для інтеграційних тестів.
- [ ] Налаштування CI/CD через GitHub Actions.
- [ ] Шаблони опитувань.
- [ ] Додаткові типи запитань.
- [ ] Фільтрація результатів за періодом.
- [ ] Розширена візуалізація статистики.

Поточна версія призначена для локального використання та демонстрації в межах навчального курсу. Для публічного розгортання необхідні додаткові заходи безпеки.

---

## 📚 Документація

| Документ | Зміст |
|---|---|
| [SDLC.md](SDLC.md) | Життєвий цикл розробки програмного забезпечення |
| [SDD.md](SDD.md) | Архітектура та технічне проєктування |
| [schema.sql](src/main/resources/db/schema.sql) | Структура бази даних |
| [pom.xml](pom.xml) | Конфігурація Maven та залежності |
| [Commit History](https://github.com/pentasloww/SurveyHub/commits/main/) | Історія розробки проєкту |

---

## 👨‍💻 Автор

<div align="center">

<img src="https://github.com/pentasloww.png?size=120" width="100" alt="Author avatar"/>

### Герасименко Ярослав

**Java Professional Student**

Java Development · Backend · Databases · Software Engineering

[![GitHub](https://img.shields.io/badge/GitHub-pentasloww-181717?style=for-the-badge&logo=github)](https://github.com/pentasloww)

</div>

SurveyHub створено як навчальний проєкт для практичного застосування знань з Java, баз даних, веброзробки, архітектури програмного забезпечення та автоматизованого тестування.

---

<div align="center">

### SurveyHub

*Every answer matters.*

**Designed, developed and tested with Java.**

© 2026 SurveyHub

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:312E81,50:6366F1,100:8B5CF6&height=120&section=footer"/>

</div>