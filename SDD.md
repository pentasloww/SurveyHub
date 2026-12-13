<div align="center">

<img alt="SurveyHub SDD — header" width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:312E81,50:6366F1,100:8B5CF6&height=180&section=header&text=SurveyHub%20SDD&fontSize=45&fontColor=FFFFFF&animation=fadeIn"/>

# Software Design Document

### Технічна архітектура системи онлайн-опитувань і тестування

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Layered-6366F1?style=for-the-badge)
![Tests](https://img.shields.io/badge/Tests-289%2F289-22C55E?style=for-the-badge)
![Version](https://img.shields.io/badge/Version-2.0.0-6366F1?style=for-the-badge)

[README](README.md) • [SDLC](SDLC.md)

</div>

---

## Зміст

1. [Огляд системи](#1-огляд-системи)
2. [Функціональні вимоги](#2-функціональні-вимоги)
3. [Нефункціональні вимоги](#3-нефункціональні-вимоги)
4. [Архітектура](#4-архітектура)
5. [Модель даних](#5-модель-даних)
6. [Ключові сценарії](#6-ключові-сценарії)
7. [HTTP API](#7-http-api)
8. [Бізнес-логіка](#8-бізнес-логіка)
9. [Безпека](#9-безпека)
10. [Обробка помилок](#10-обробка-помилок)
11. [Вебінтерфейс](#11-вебінтерфейс)
12. [Тестування](#12-тестування)
13. [Ризики та альтернативи](#13-ризики-та-альтернативи)
14. [Обмеження системи](#14-обмеження-системи)
15. [Висновок](#15-висновок)

---

## 1. Огляд системи

### 1.1. Призначення

**SurveyHub** — вебзастосунок для створення, проведення та аналізу онлайн-опитувань і тестів.

Система дозволяє автору створювати власні опитування, налаштовувати запитання, публікувати форми за унікальними посиланнями та отримувати статистику відповідей.

Респонденти можуть проходити звичайні опитування без реєстрації. Тестування потребує автентифікації.

Версія 2.0 підтримує чотири типи запитань, CSV, мультимедіа, тестування знань та дві теми оформлення.

### 1.2. Межі системи

До поточної версії входять:

- Реєстрація та автентифікація.
- Керування користувацькими сесіями.
- Особистий кабінет.
- Створення, редагування та видалення опитувань.
- Візуальний редактор запитань.
- Чотири типи запитань.
- Вкладення: зображення, аудіо, відео, YouTube, PDF.
- Тести з балами, поясненнями, історією та обмеженням повторної спроби.
- Світла та темна теми.
- Публікація та зняття з публікації.
- Анонімне проходження.
- Автоматичний підрахунок результатів.
- Експорт статистики у CSV.

Застосунок не призначений для офіційних виборів, оскільки не здійснює підтвердження особи респондента та не гарантує унікальність анонімних проходжень або фізичних осіб за кількома акаунтами.

### 1.3. Глосарій

| Термін | Визначення |
|---|---|
| Автор | Зареєстрований користувач, який керує власними опитуваннями |
| Респондент | Учасник звичайного опитування, яке можна пройти анонімно |
| Учасник тесту | Авторизований користувач, який отримує оцінку |
| SurveyMode | Режим SURVEY або TEST |
| Survey | Опитування, що належить певному автору |
| Question | Окреме запитання опитування |
| Question Option | Варіант відповіді на запитання |
| Response | Одне завершене надсилання форми |
| Answer | Окрема текстова відповідь або вибраний варіант |
| Share Token | Унікальний ідентифікатор публічного посилання |
| Session | Стан автентифікації користувача |
| DTO | Об'єкт для передачі даних між компонентами |
| Repository | Компонент доступу до бази даних |
| CSV | Текстовий формат експорту табличних даних |

---

## 2. Функціональні вимоги

### 2.1. User Stories

| ID | User Story | Пріоритет | Стан |
|---|---|---|---|
| US-1 | Як автор, я хочу зареєструватися та увійти в систему, щоб керувати опитуваннями | Must | Реалізовано |
| US-2 | Як автор, я хочу створювати опитування та налаштовувати запитання | Must | Реалізовано |
| US-3 | Як автор, я хочу публікувати опитування за унікальним посиланням | Must | Реалізовано |
| US-4 | Як респондент, я хочу проходити опитування без реєстрації | Must | Реалізовано |
| US-5 | Як автор, я хочу переглядати статистику отриманих відповідей | Must | Реалізовано |
| US-6 | Як автор, я хочу переглядати список власних опитувань | Should | Реалізовано |
| US-7 | Як автор, я хочу припиняти приймання нових відповідей | Should | Реалізовано |
| US-8 | Як автор, я хочу експортувати результати у CSV | Could | Реалізовано |
| US-9 | Як автор, я хочу обмежувати повторне проходження однією людиною | Won't | Для анонімних опитувань відкладено; для тестів реалізовано на рівні акаунта |
| US-10 | Як автор, я хочу змінювати запитання після публікації | Won't | Не передбачено |
| US-11 | Як автор, я хочу створювати запитання з множинним вибором | Could | Реалізовано |
| US-12 | Як автор, я хочу отримувати текстові відповіді | Could | Реалізовано |
| US-13 | Як автор, я хочу визначати обов'язковість запитань | Could | Реалізовано |
| US-14 | Як автор, я хочу редагувати та видаляти власні опитування | Should | Реалізовано |
| US-15 | Як автор, я хочу створювати числову шкалу | Could | Реалізовано |
| US-16 | Як автор, я хочу додавати мультимедіа та PDF | Should | Реалізовано |
| US-17 | Як автор, я хочу створювати тести та задавати правильні відповіді й бали | Must для 2.0 | Реалізовано |
| US-18 | Як учасник, я хочу бачити результат, пояснення та історію тестів | Must для 2.0 | Реалізовано |
| US-19 | Як учасник, я хочу перемикати тему оформлення | Could | Реалізовано |

Початкові ідентифікатори US-1–US-10 збережено. Додаткові історії US-11–US-19 описують розширення функціональності під час розробки.

### 2.2. Ролі користувачів

```mermaid
flowchart LR
    Author["Автор"]
    Respondent["Респондент"]

    Author --> A["Реєстрація та вхід"]
    Author --> B["Керування опитуваннями"]
    Author --> C["Редактор запитань"]
    Author --> D["Публікація"]
    Author --> E["Статистика"]
    Author --> F["CSV Export"]

    Respondent --> G["Відкриття посилання"]
    Respondent --> H["Заповнення форми"]
    Respondent --> I["Надсилання відповідей"]

    classDef actor fill:#312e81,stroke:#4338ca,color:#fff
    classDef author fill:#6366f1,stroke:#4338ca,color:#fff
    classDef respondent fill:#16a34a,stroke:#15803d,color:#fff

    class Author,Respondent actor
    class A,B,C,D,E,F author
    class G,H,I respondent
```

### 2.3. Матриця доступу

| Операція | Гість | Автор | Власник опитування |
|---|:---:|:---:|:---:|
| Перегляд головної сторінки | ✓ | ✓ | ✓ |
| Проходження публічного опитування | ✓ | ✓ | ✓ |
| Створення опитування | — | ✓ | ✓ |
| Перегляд власних опитувань | — | ✓ | ✓ |
| Редагування конкретного опитування | — | — | ✓ |
| Керування запитаннями | — | — | ✓ |
| Публікація | — | — | ✓ |
| Видалення | — | — | ✓ |
| Перегляд статистики | — | — | ✓ |
| Експорт CSV | — | — | ✓ |
| Проходження тесту | — | ✓ | ✓ |
| Власна історія та результат тесту | — | ✓ | ✓ |

Доступ до редактора запитань додатково залежить від стану опитування та наявності отриманих відповідей.

---

## 3. Нефункціональні вимоги

| ID | Категорія | Вимога | Стан перевірки |
|---|---|---|---|
| NFR-1 | Продуктивність | p95 отримання публічної форми до 500 мс, надсилання до 800 мс, статистики до 700 мс при 20 паралельних користувачах | Не вимірювалося |
| NFR-2 | Масштабованість | Робота зі 100 опитуваннями та 10 000 надсилань із дотриманням NFR-1 | Не вимірювалося |
| NFR-3 | Безпека | PBKDF2, випадкова сіль, сесійна автентифікація, перевірка власника, HTTPS для публічного релізу | Частково перевірено; HTTPS не налаштовано |
| NFR-4 | Цілісність | Транзакційне збереження відповідей та редагування запитань без часткових записів | Перевірено відповідними тестами |
| NFR-5 | Сумісність | Робота в сучасних desktop-браузерах; наявні адаптивні стилі збережено | Повна перевірка не проводилася |
| NFR-6 | Зручність | Щонайменше 4 з 5 користувачів проходять форму з трьох запитань менш ніж за 3 хвилини без допомоги | Формальне дослідження не проводилося |

Цільові показники продуктивності та зручності збережено як вимоги для подальшої перевірки.

Наявність успішних автоматизованих тестів не означає автоматичного підтвердження всіх нефункціональних вимог.

---

## 4. Архітектура

### 4.1. Архітектурний підхід

SurveyHub реалізовано як **багатошаровий монолітний вебзастосунок**.

Усі серверні компоненти працюють в одному Java-процесі. Взаємодія з користувачем здійснюється через HTTP, а постійне збереження даних забезпечує PostgreSQL.

Для реалізації серверної частини використовується стандартний Java HttpServer без Spring Framework.

```mermaid
flowchart TB
    Browser["Browser / Web Client"]

    subgraph Frontend["Presentation Layer"]
        HTML["HTML"]
        CSS["CSS"]
        JS["JavaScript"]
    end

    subgraph Backend["Java Application"]
        HTTP["Java HttpServer"]

        subgraph Controllers["Controller Layer"]
            AuthC["AuthController"]
            SurveyC["SurveyController"]
            QuestionC["QuestionController"]
            PublicC["PublicSurveyController"]
            StatsC["StatisticsController"]
            MediaC["Media Controllers"]
        end

        subgraph Services["Service Layer"]
            AuthS["AuthService"]
            SessionS["SessionService"]
            SurveyS["SurveyService"]
            QuestionS["QuestionService"]
            PublicS["PublicSurveyService"]
            StatsS["StatisticsService"]
            CsvS["CsvExportService"]
            SubmitS["SubmissionService"]
            Grader["TestGrader"]
            MediaS["Media Services"]
        end

        Repository["Repository Layer"]
        JDBC["JDBC"]
    end

    DB[("PostgreSQL")]

    Browser <--> Frontend
    Frontend <--> HTTP

    HTTP --> Controllers

    AuthC --> AuthS
    AuthC --> SessionS
    SurveyC --> SurveyS
    QuestionC --> QuestionS
    PublicC --> PublicS
    PublicC --> SubmitS
    SubmitS --> Grader
    SubmitS --> Repository
    MediaC --> MediaS
    MediaS --> Repository
    StatsC --> StatsS
    StatsC --> CsvS
    CsvS --> StatsS

    AuthS --> Repository
    SurveyS --> Repository
    QuestionS --> Repository
    PublicS --> Repository
    StatsS --> Repository

    Repository --> JDBC
    JDBC <--> DB

    classDef client fill:#8b5cf6,stroke:#7c3aed,color:#fff
    classDef server fill:#6366f1,stroke:#4338ca,color:#fff
    classDef database fill:#2563eb,stroke:#1d4ed8,color:#fff

    class Browser,HTML,CSS,JS client
    class HTTP,AuthC,SurveyC,QuestionC,PublicC,StatsC server
    class AuthS,SessionS,SurveyS,QuestionS,PublicS,StatsS,CsvS server
    class Repository,JDBC,DB database
```

### 4.2. Технологічний стек

| Технологія | Призначення |
|---|---|
| Java 21 | Основна мова програмування |
| Java HttpServer | Обробка HTTP-запитів |
| Maven | Керування залежностями та збірка |
| PostgreSQL 18 | Реляційна база даних |
| JDBC | Виконання SQL-запитів |
| Gson | Серіалізація та десеріалізація JSON |
| HTML5 | Структура вебсторінок |
| CSS3 | Оформлення інтерфейсу |
| JavaScript | Взаємодія з користувачем та HTTP API |
| JUnit 5 | Автоматизоване тестування |
| Mockito | Ізольоване тестування компонентів |
| Git | Контроль версій |
| GitHub | Збереження репозиторію |
| IntelliJ IDEA | Середовище розробки |

### 4.3. Структура пакетів

```text
com.surveyhub
│
├── Main.java
│
├── config/
│   ├── DatabaseConfig
│   ├── DatabaseConnection
│   └── ServerConfig
│
├── controller/
│   ├── AuthController
│   ├── HomeController
│   ├── HealthController
│   ├── StaticFileController
│   ├── SurveyController
│   ├── QuestionController
│   ├── PublicSurveyController
│   ├── QuestionImageController / QuestionAudioController
│   ├── QuestionVideoController / QuestionPdfController
│   └── StatisticsController
│
├── service/
│   ├── AuthService
│   ├── SessionService
│   ├── SurveyService
│   ├── QuestionService
│   ├── PublicSurveyService
│   ├── StatisticsService
│   ├── SubmissionService
│   ├── QuestionImageService / QuestionAudioService
│   ├── QuestionVideoService / QuestionYoutubeService / QuestionPdfService
│   └── CsvExportService
│
├── repository/
│   ├── UserRepository
│   ├── SurveyRepository
│   ├── QuestionRepository
│   ├── QuestionOptionRepository
│   ├── ResponseRepository
│   ├── AnswerRepository
│   ├── SubmissionRepository
│   ├── QuestionEditorRepository
│   └── StatisticsRepository
│
├── model/
├── dto/
├── exception/
└── util/
```

### 4.4. Відповідальність шарів

| Шар | Відповідальність |
|---|---|
| Controller | Маршрутизація, HTTP-методи, отримання JSON, HTTP-відповіді |
| Service | Бізнес-логіка, перевірка доступу, координація операцій |
| Repository | SQL-запити, JDBC, транзакції |
| Model | Представлення сутностей предметної області |
| DTO | Передача даних через API |
| Utility | Валідація, хешування, допоміжні HTTP-операції |
| Configuration | Налаштування сервера та бази даних |
| Exception | Представлення помилкових ситуацій |

### 4.5. Обробка HTTP-запиту

```mermaid
flowchart TD
    A["HTTP Request"]
    B["Controller"]
    C{"Доступ дозволено?"}
    D["Request DTO"]
    E["Service / Validation"]
    F["Repository"]
    G[("PostgreSQL")]
    H["Response DTO"]
    I["JSON Response"]
    J["HTTP Error"]

    A --> B
    B --> C
    C -->|Так| D
    C -->|Ні| J
    D --> E
    E --> F
    F <--> G
    F --> H
    H --> I
    E -. Помилка .-> J

    classDef process fill:#6366f1,stroke:#4338ca,color:#fff
    classDef success fill:#16a34a,stroke:#15803d,color:#fff
    classDef error fill:#dc2626,stroke:#b91c1c,color:#fff

    class A,B,D,E,F,G,H process
    class I success
    class J error
```

---

## 5. Модель даних

### 5.1. ER-діаграма

База даних складається з 11 таблиць: шести основних та п’яти для вкладень.

```mermaid
erDiagram
    USERS ||--o{ SURVEYS : creates
    SURVEYS ||--o{ QUESTIONS : contains
    QUESTIONS ||--o{ QUESTION_OPTIONS : provides
    SURVEYS ||--o{ RESPONSES : receives
    RESPONSES ||--o{ ANSWERS : includes
    QUESTIONS ||--o{ ANSWERS : relates
    QUESTION_OPTIONS o|--o{ ANSWERS : selected
    USERS o|--o{ RESPONSES : participates
    QUESTIONS ||--o| QUESTION_IMAGES : attaches
    QUESTIONS ||--o| QUESTION_AUDIO : attaches
    QUESTIONS ||--o| QUESTION_VIDEO : attaches
    QUESTIONS ||--o| QUESTION_YOUTUBE : links
    QUESTIONS ||--o| QUESTION_PDF : attaches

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
        varchar survey_mode
        timestamp created_at
    }

    QUESTIONS {
        bigint id PK
        bigint survey_id FK
        text question_text
        varchar question_type
        boolean required
        integer position
        integer points
        text explanation
    }

    QUESTION_OPTIONS {
        bigint id PK
        bigint question_id FK
        text option_text
        integer position
        boolean is_correct
    }

    RESPONSES {
        bigint id PK
        bigint survey_id FK
        bigint participant_user_id FK
        integer earned_points
        integer max_points
        timestamp submitted_at
    }

    ANSWERS {
        bigint id PK
        bigint response_id FK
        bigint question_id FK
        bigint option_id FK
        text answer_text
    }

    QUESTION_IMAGES {
        bigint question_id PK, FK
        varchar file_name
        varchar content_type
        bytea image_data
        timestamp created_at
    }

    QUESTION_AUDIO {
        bigint question_id PK, FK
        varchar file_name
        varchar content_type
        bytea audio_data
        timestamp created_at
    }

    QUESTION_VIDEO {
        bigint question_id PK, FK
        varchar file_name
        varchar content_type
        bytea video_data
        timestamp created_at
    }

    QUESTION_PDF {
        bigint question_id PK, FK
        varchar file_name
        bytea pdf_data
        timestamp created_at
    }

    QUESTION_YOUTUBE {
        bigint question_id PK, FK
        varchar video_id
    }
```

### 5.2. Опис таблиць

#### users

Зберігає облікові записи авторів та учасників тестів.

| Поле | Тип | Обмеження |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| username | VARCHAR(50) | UNIQUE, NOT NULL |
| email | VARCHAR(255) | UNIQUE, NOT NULL |
| password_hash | VARCHAR(255) | NOT NULL |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |

Пароль у відкритому вигляді не зберігається.

Сіль, кількість ітерацій та результат хешування містяться в одному закодованому значенні password_hash.

#### surveys

Зберігає основну інформацію про опитування.

| Поле | Тип | Обмеження |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| user_id | BIGINT | FOREIGN KEY, NOT NULL |
| title | VARCHAR(255) | NOT NULL |
| description | TEXT | NULL дозволено |
| share_token | VARCHAR(100) | UNIQUE, NOT NULL |
| published | BOOLEAN | NOT NULL, DEFAULT FALSE |
| created_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| survey_mode | VARCHAR(20) | NOT NULL, DEFAULT SURVEY, CHECK SURVEY або TEST |

Поле published визначає доступність опитування для респондентів.

#### questions

Зберігає запитання опитувань.

| Поле | Тип | Обмеження |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| survey_id | BIGINT | FOREIGN KEY, NOT NULL |
| question_text | TEXT | NOT NULL |
| question_type | VARCHAR(30) | NOT NULL, CHECK |
| required | BOOLEAN | NOT NULL, DEFAULT TRUE |
| position | INTEGER | NOT NULL, CHECK |
| points | INTEGER | NOT NULL, DEFAULT 1, CHECK 1–100 |
| explanation | TEXT | NULL дозволено |

Комбінація survey_id та position є унікальною.

#### question_options

Зберігає варіанти відповідей.

| Поле | Тип | Обмеження |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| question_id | BIGINT | FOREIGN KEY, NOT NULL |
| option_text | TEXT | NOT NULL |
| position | INTEGER | NOT NULL, CHECK |
| is_correct | BOOLEAN | NOT NULL, DEFAULT FALSE |

Комбінація question_id та position є унікальною.

Для текстових запитань варіанти відповідей не створюються. Для числової шкали послідовні числові варіанти зберігаються в `question_options`.

#### responses

Зберігає інформацію про завершені надсилання форм.

| Поле | Тип | Обмеження |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| survey_id | BIGINT | FOREIGN KEY, NOT NULL |
| submitted_at | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP |
| participant_user_id | BIGINT | FOREIGN KEY users, NULL дозволено |
| earned_points | INTEGER | NULL або невід'ємне значення |
| max_points | INTEGER | NULL або додатне значення, не менше earned_points |

Для анонімних опитувань ці три поля залишаються NULL. Для тестів зберігаються акаунт і бали. Унікальний частковий індекс `uq_responses_survey_participant` на `(survey_id, participant_user_id)` діє для ненульових participant_user_id. Балові поля мають бути або обидва NULL, або коректною парою.

#### answers

Зберігає окремі відповіді респондентів.

| Поле | Тип | Обмеження |
|---|---|---|
| id | BIGSERIAL | PRIMARY KEY |
| response_id | BIGINT | FOREIGN KEY, NOT NULL |
| question_id | BIGINT | FOREIGN KEY, NOT NULL |
| option_id | BIGINT | FOREIGN KEY, NULL дозволено |
| answer_text | TEXT | NULL дозволено |

Для кожного запису використовується один із двох способів збереження:

- Ідентифікатор вибраного варіанта.
- Текстова відповідь.

Одночасне збереження обох значень не допускається обмеженням CHECK.

#### Таблиці вкладень

| Вкладення | Формат | Максимальний розмір | Таблиця |
|---|---|---:|---|
| Зображення | JPEG, PNG, WebP | 5 МіБ | `question_images` |
| Аудіо | MP3, WAV, OGG | 10 МіБ | `question_audio` |
| Відео | MP4, WebM | 25 МіБ | `question_video` |
| YouTube | Ідентифікатор відео (11 символів) | — | `question_youtube` |
| Документ | PDF | 10 МіБ | `question_pdf` |

Файли зберігаються у PostgreSQL як `BYTEA`, а для YouTube зберігається лише ідентифікатор. PDF доступний для скачування. Вкладення прив'язані до запитання; редагування доступне власнику лише до публікації та отримання відповідей. Для файлів перевіряються допустимий формат і розмір; це не антивірусна перевірка. Відтворення YouTube залежить від доступності зовнішнього сервісу.

Кожна таблиця має `question_id` як первинний і зовнішній ключ із `ON DELETE CASCADE`. Бінарні вкладення мають `file_name`, відповідне поле даних, `created_at`; зображення, аудіо та відео додатково мають `content_type`. У `question_youtube` зберігається `video_id`.

### 5.3. Типи запитань

```java
public enum QuestionType {
    SINGLE_CHOICE,
    MULTIPLE_CHOICE,
    TEXT,
    RATING
}
```

| Тип | Представлення | Збереження |
|---|---|---|
| SINGLE_CHOICE | Radio buttons | Один запис answer |
| MULTIPLE_CHOICE | Checkboxes | Окремий запис для кожного вибраного варіанта |
| TEXT | Текстове поле | Один запис із answer_text |
| RATING | Налаштовувана числова шкала в межах 1–20 | Один запис із option_id |

### 5.4. Цілісність даних

Для забезпечення цілісності використовуються:

- Первинні ключі.
- Зовнішні ключі.
- UNIQUE-обмеження.
- NOT NULL-обмеження.
- CHECK-обмеження.
- Каскадне видалення залежних записів.
- JDBC-транзакції.
- Серверна валідація.

Належність вибраного варіанта конкретному запитанню та опитуванню додатково перевіряється на рівні застосунку.

SQL-схема зберігається у файлі:

```text
src/main/resources/db/schema.sql
```

---

## 6. Ключові сценарії

### 6.1. Реєстрація користувача

```mermaid
sequenceDiagram
    actor U as User
    participant W as Web Client
    participant C as AuthController
    participant S as AuthService
    participant P as PasswordUtils
    participant R as UserRepository
    participant D as PostgreSQL

    U->>W: Заповнює форму
    W->>C: POST /api/auth/register
    C->>S: Реєстраційні дані
    S->>S: Валідація
    S->>R: Перевірка username та email
    R->>D: SELECT
    D-->>R: Результат
    R-->>S: Результат перевірки

    alt Дані вже використовуються
        S-->>C: DuplicateUserException
        C-->>W: 409 Conflict
    else Дані коректні
        S->>P: Hash password
        P-->>S: Password hash
        S->>R: Зберегти користувача
        R->>D: INSERT INTO users
        D-->>R: Створений запис
        R-->>S: User
        S-->>C: UserResponse
        C-->>W: 201 Created
    end
```

### 6.2. Автентифікація

```mermaid
sequenceDiagram
    actor U as User
    participant W as Browser
    participant C as AuthController
    participant A as AuthService
    participant R as UserRepository
    participant S as SessionService

    U->>W: Вводить email та пароль
    W->>C: POST /api/auth/login
    C->>A: Перевірити облікові дані
    A->>R: Знайти користувача за email
    R-->>A: User
    A->>A: Перевірити password hash

    alt Некоректні облікові дані
        A-->>C: AuthenticationException
        C-->>W: 401 Unauthorized
    else Успішний вхід
        A-->>C: UserResponse
        C->>S: Створити сесію
        S-->>C: Session token
        C-->>W: 200 OK + Set-Cookie
        W-->>U: Особистий кабінет
    end
```

### 6.3. Публікація опитування

```mermaid
sequenceDiagram
    actor U as Author
    participant W as Dashboard
    participant C as SurveyController
    participant S as SurveyService
    participant R as SurveyRepository
    participant Q as QuestionRepository
    participant D as PostgreSQL

    U->>W: Натискає Опублікувати
    W->>C: POST /api/surveys/{id}/publish
    C->>C: Перевірити сесію
    C->>S: Опублікувати опитування
    S->>R: Знайти опитування
    R->>D: SELECT
    D-->>R: Survey
    R-->>S: Survey
    S->>S: Перевірити власника

    alt Опитування чуже або відсутнє
        S-->>C: SurveyNotFoundException
        C-->>W: 404 Not Found
    else Опитування належить автору
        S->>Q: Отримати запитання
        Q-->>S: List of questions

        alt Запитання відсутні
            S-->>C: ValidationException
            C-->>W: 400 Bad Request
        else Опитування готове
            S->>R: Update published status
            R->>D: UPDATE surveys
            D-->>R: OK
            R-->>S: Success
            S-->>C: SurveyResponse
            C-->>W: 200 OK
        end
    end
```

Унікальний share_token створюється під час створення опитування.

Публікація змінює поле published, після чого опитування стає доступним за відповідним токеном.

### 6.4. Анонімне проходження опитування

```mermaid
sequenceDiagram
    actor U as Respondent
    participant W as Public Form
    participant C as PublicSurveyController
    participant S as PublicSurveyService
    participant V as SubmissionValidator
    participant R as SubmissionRepository
    participant D as PostgreSQL

    U->>W: Відкриває публічне посилання
    W->>C: GET public survey
    C->>S: Отримати опитування
    S-->>C: PublicSurveyResponse
    C-->>W: Запитання та варіанти

    U->>W: Заповнює форму
    W->>C: POST submission
    C->>S: Обробити відповіді
    Note over S,R: Перевірка доступності опитування
    S->>V: Перевірити відповіді

    alt Некоректні дані
        V-->>S: ValidationException
        S-->>C: Помилка валідації
        C-->>W: 400 Bad Request
    else Коректні дані
        V-->>S: Validated answers
        S->>R: Зберегти надсилання
        R->>D: BEGIN
        R->>D: INSERT INTO responses
        R->>D: INSERT INTO answers

        alt Помилка збереження
            D-->>R: SQLException
            R->>D: ROLLBACK
            R-->>S: Помилка
            S-->>C: Помилка сервера
            C-->>W: 500 Internal Server Error
        else Успішне збереження
            R->>D: COMMIT
            R-->>S: Response
            S-->>C: SubmissionResponse
            C-->>W: Повідомлення про успіх
        end
    end
```

Діаграма відображає логічну послідовність операцій. Точний порядок внутрішніх викликів визначається реалізацією сервісу та репозиторію.

### 6.5. Отримання статистики

```mermaid
sequenceDiagram
    actor U as Author
    participant W as Statistics Page
    participant C as StatisticsController
    participant S as StatisticsService
    participant R as StatisticsRepository
    participant D as PostgreSQL

    U->>W: Відкриває статистику
    W->>C: GET /api/statistics/{id}
    C->>C: Перевірити сесію
    C->>S: Отримати статистику
    S->>S: Перевірити власника

    alt Доступ заборонено
        S-->>C: SurveyNotFoundException
        C-->>W: 404 Not Found
    else Доступ дозволено
        S->>R: Отримати дані відповідей
        R->>D: SELECT / COUNT
        D-->>R: Aggregated data
        R-->>S: Дані статистики
        S->>S: Сформувати результати
        S-->>C: SurveyStatistics
        C-->>W: 200 OK + JSON
        W-->>U: Показати результати
    end
```

### 6.6. Експорт CSV

```mermaid
sequenceDiagram
    actor U as Author
    participant W as Browser
    participant C as StatisticsController
    participant E as CsvExportService
    participant S as StatisticsService

    U->>W: Натискає Експорт у CSV
    W->>C: GET /api/statistics/{id}/export
    C->>C: Перевірити сесію
    C->>E: exportSurvey
    E->>S: getStatistics
    S-->>E: SurveyStatistics
    E->>E: Формування CSV
    E->>E: Екранування значень
    E-->>C: CSV content
    C-->>W: text/csv + attachment
    W-->>U: Завантаження файлу
```


### 6.7. Авторизоване проходження тесту

```mermaid
sequenceDiagram
    participant B as Browser
    participant C as PublicSurveyController
    participant S as SubmissionService
    participant G as TestGrader
    participant R as SubmissionRepository
    B->>C: POST /api/public/surveys/{token}/test-submit
    C->>C: Validate session
    C->>S: Token, user ID, answers
    S->>G: Questions and validated answers
    G-->>S: Score and details
    S->>R: Save response, points and answers
    R-->>S: Stored submission
    S-->>C: TestResult
    C-->>B: 201 + result
```

Повторна спроба відхиляється; результат доступний лише для власного проходження. Історія доступна в особистому кабінеті.

---

## 7. HTTP API

### 7.1. Загальні принципи

Система використовує HTTP API для взаємодії між браузером та сервером.

Основний формат обміну даними — JSON.

Авторські операції потребують дійсної користувацької сесії.

Для публічного проходження опитування використовується share_token.

### 7.2. Authentication API

| Метод | Endpoint | Призначення |
|---|---|---|
| POST | `/api/auth/register` | Реєстрація |
| POST | `/api/auth/login` | Автентифікація |
| POST | `/api/auth/logout` | Завершення сесії |
| GET | `/api/auth/me` | Поточний користувач |

Приклад реєстраційного запиту:

```json
{
  "username": "student",
  "email": "student@example.com",
  "password": "ExamplePassword123"
}
```

Приклад представлення користувача:

```json
{
  "id": 1,
  "username": "student",
  "email": "student@example.com"
}
```

Пароль та password_hash не повертаються у UserResponse.

### 7.3. Survey API

| Метод | Endpoint | Призначення |
|---|---|---|
| GET | `/api/surveys` | Список власних опитувань |
| POST | `/api/surveys` | Створення опитування |
| GET | `/api/surveys/{id}` | Отримання опитування |
| PUT | `/api/surveys/{id}` | Оновлення |
| DELETE | `/api/surveys/{id}` | Видалення |
| POST | `/api/surveys/{id}/publish` | Публікація |
| POST | `/api/surveys/{id}/unpublish` | Зняття з публікації |

Приклад створення опитування:

```json
{
  "title": "Опитування студентів",
  "description": "Оцінювання якості навчання",
  "surveyMode": "SURVEY"
}
```

Приклад представлення опитування:

```json
{
  "id": 12,
  "title": "Опитування студентів",
  "description": "Оцінювання якості навчання",
  "shareToken": "a1b2c3d4e5f6478890abcdef12345678",
  "published": false,
  "createdAt": "2026-12-12T10:00:00",
  "responseCount": 0,
  "surveyMode": "SURVEY"
}
```

Наведені JSON-об'єкти є ілюстративними прикладами структури даних.

### 7.4. Question API

| Метод | Endpoint | Призначення |
|---|---|---|
| GET | `/api/questions/{surveyId}` | Список запитань |
| POST | `/api/questions/{surveyId}` | Створення запитання |
| GET | `/api/questions/{surveyId}/{questionId}` | Отримання запитання |
| PUT | `/api/questions/{surveyId}/{questionId}` | Редагування |
| DELETE | `/api/questions/{surveyId}/{questionId}` | Видалення |

Приклад створення запитання:

```json
{
  "questionText": "Як ви оцінюєте якість навчання?",
  "questionType": "SINGLE_CHOICE",
  "required": true,
  "options": [
    "Відмінно",
    "Добре",
    "Задовільно",
    "Незадовільно"
  ]
}
```

Приклад текстового запитання:

```json
{
  "questionText": "Що можна покращити?",
  "questionType": "TEXT",
  "required": false,
  "options": []
}
```

### 7.5. Public Survey API

Публічний API використовує маршрути з префіксом:

```text
/api/public/surveys/
```

| Метод | Endpoint | Доступ |
|---|---|---|
| GET | `/api/public/surveys/{token}` | Публічне отримання форми без ключа відповідей |
| POST | `/api/public/surveys/{token}/submit` | Анонімне надсилання звичайного опитування |
| POST | `/api/public/surveys/{token}/test-submit` | Авторизований учасник тесту |
| GET | `/api/public/surveys/{token}/result` | Власний результат завершеного тесту |
| GET | `/api/public/surveys/test-history` | Історія тестів поточного користувача |

`POST /api/surveys` приймає додаткове поле `surveyMode` (`SURVEY` або `TEST`, за замовчуванням `SURVEY`). Режим обирається при створенні. Для запитань тесту `QuestionRequest` приймає `points`, `explanation` та `correctOptionIndexes` (індекси від 0 у масиві `options`). Публічний DTO не розкриває правильні відповіді та пояснення до завершення тесту.

Приклад надсилання відповідей:

```json
{
  "answers": [
    {
      "questionId": 1,
      "optionIds": [10]
    },
    {
      "questionId": 2,
      "optionIds": [20, 21]
    },
    {
      "questionId": 3,
      "answerText": "Більше практичних завдань"
    }
  ]
}
```

Запит може містити відповіді різних типів у межах одного надсилання.

### 7.6. Statistics API

| Метод | Endpoint | Призначення |
|---|---|---|
| GET | `/api/statistics/{id}` | Статистика опитування |
| GET | `/api/statistics/{id}/export` | Завантаження CSV |

Приклад статистики:

```json
{
  "surveyId": 12,
  "title": "Опитування студентів",
  "description": "Оцінювання якості навчання",
  "published": true,
  "totalResponses": 10,
  "totalQuestions": 1,
  "questions": [
    {
      "questionId": 1,
      "questionText": "Як ви оцінюєте навчання?",
      "questionType": "SINGLE_CHOICE",
      "required": true,
      "answeredCount": 10,
      "skippedCount": 0,
      "options": [
        {
          "optionId": 10,
          "optionText": "Добре",
          "answerCount": 7,
          "percentage": 70.0
        },
        {
          "optionId": 11,
          "optionText": "Задовільно",
          "answerCount": 3,
          "percentage": 30.0
        }
      ],
      "textAnswers": []
    }
  ]
}
```

### 7.7. System API

| Метод | Endpoint | Призначення |
|---|---|---|
| GET | `/` | Головна сторінка |
| GET | `/api/health` | Перевірка доступності сервера |
| GET | `/static/...` | Статичні HTML, CSS та JavaScript-файли |


### 7.8. Вкладення

| Тип | Маршрут власника | Публічний маршрут |
|---|---|---|
| Зображення | `/api/question-images/{surveyId}/{questionId}` | `/api/public/question-images/{token}/{questionId}` |
| Аудіо | `/api/question-audio/{surveyId}/{questionId}` | `/api/public/question-audio/{token}/{questionId}` |
| Відео | `/api/question-video/{surveyId}/{questionId}` | `/api/public/question-video/{token}/{questionId}` |
| YouTube | `/api/question-youtube/{surveyId}/{questionId}` | `/api/public/question-youtube/{token}/{questionId}` |
| PDF | `/api/question-pdf/{surveyId}/{questionId}` | `/api/public/question-pdf/{token}/{questionId}` |

Власник використовує GET, PUT та DELETE для отримання, завантаження (заміни) і видалення вкладень. Публічний доступ до вкладень опублікованих форм здійснюється через GET. Для PDF також підтримується HEAD для отримання метаданих без завантаження вмісту. Бінарні файли передаються окремо від JSON; YouTube використовує JSON.

---

## 8. Бізнес-логіка

### 8.1. Життєвий цикл опитування

На відміну від початкової моделі DRAFT, ACTIVE та CLOSED, у реалізованій версії використовується булеве поле published.

```mermaid
stateDiagram-v2
    [*] --> Unpublished

    Unpublished --> Published: Publish
    Published --> Unpublished: Unpublish

    Unpublished --> Deleted: Delete
    Published --> Deleted: Delete

    Deleted --> [*]
```

| Стан | Поведінка |
|---|---|
| Не опубліковано | Недоступне для публічного проходження |
| Опубліковано | Доступне за унікальним посиланням |
| Видалено | Дані опитування видаляються |

Редагування структури запитань дозволяється, якщо опитування не опубліковано та ще не має отриманих відповідей.

Це дозволяє зберегти відповідність між запитаннями та раніше отриманими результатами.

### 8.2. Валідація запитань

| Правило | Обмеження |
|---|---|
| Текст запитання | Обов'язковий |
| Максимальна довжина запитання | 1000 символів |
| Тип запитання | Один із QuestionType |
| Мінімальна кількість варіантів | 2 для запитань із вибором |
| Максимальна кількість варіантів | 20 |
| Максимальна довжина варіанта | 500 символів |
| Повторювані варіанти | Не допускаються |
| Варіанти для TEXT | Не допускаються |
| Варіанти для RATING | Послідовні цілі числа в межах 1–20, щонайменше два |

Перевірка виконується на сервері незалежно від перевірок у вебінтерфейсі.

### 8.3. Валідація відповідей

```mermaid
flowchart TD
    A["Submission Request"]
    B{"Запитання належить опитуванню?"}
    C{"Тип відповіді коректний?"}
    D{"Варіанти належать запитанню?"}
    E{"Усі обов'язкові запитання заповнені?"}
    F["Зберегти відповіді"]
    G["Validation Error"]

    A --> B
    B -->|Так| C
    B -->|Ні| G
    C -->|Так| D
    C -->|Ні| G
    D -->|Так| E
    D -->|Ні| G
    E -->|Так| F
    E -->|Ні| G

    classDef process fill:#6366f1,stroke:#4338ca,color:#fff
    classDef success fill:#16a34a,stroke:#15803d,color:#fff
    classDef error fill:#dc2626,stroke:#b91c1c,color:#fff

    class A,B,C,D,E process
    class F success
    class G error
```

Основні правила:

- Запитання повинно належати поточному опитуванню.
- Повторне передавання одного запитання у формі не допускається.
- SINGLE_CHOICE дозволяє один вибраний варіант.
- MULTIPLE_CHOICE дозволяє декілька різних варіантів.
- TEXT приймає текстову відповідь.
- RATING приймає один ідентифікатор варіанта з налаштованої числової шкали в межах 1–20.
- Максимальна довжина текстової відповіді становить 5000 символів.
- Необов'язкове запитання можна пропустити.
- Обов'язкове запитання повинно містити коректну відповідь.
- Ідентифікатори варіантів перевіряються на належність запитанню.

### 8.4. Транзакційне збереження

Одне завершене проходження може містити декілька записів у таблиці answers.

Для уникнення часткового збереження використовується JDBC-транзакція.

```mermaid
flowchart TD
    A["Open JDBC Connection"]
    B["Disable Auto Commit"]
    C["Insert Response"]
    D["Insert Answers"]
    E{"Усі операції успішні?"}
    F["COMMIT"]
    G["ROLLBACK"]
    H["Close Connection"]

    A --> B
    B --> C
    C --> D
    D --> E
    E -->|Так| F
    E -->|Ні| G
    F --> H
    G --> H

    classDef process fill:#6366f1,stroke:#4338ca,color:#fff
    classDef success fill:#16a34a,stroke:#15803d,color:#fff
    classDef error fill:#dc2626,stroke:#b91c1c,color:#fff

    class A,B,C,D,E,H process
    class F success
    class G error
```

Транзакції також використовуються під час створення та оновлення запитань разом із варіантами відповідей.

### 8.5. Розрахунок статистики

Основні показники:

| Показник | Значення |
|---|---|
| Total Responses | Кількість завершених надсилань |
| Total Questions | Кількість запитань |
| Answered Count | Кількість надсилань, у яких є відповідь на запитання |
| Skipped Count | Кількість надсилань без відповіді на запитання |
| Answer Count | Кількість виборів конкретного варіанта |
| Percentage | Частка відповідей за конкретний варіант |

Формула відсотка:

```text
Percentage = (Answer Count / Answered Count) × 100
```

Кількість пропущених відповідей:

```text
Skipped Count = Total Responses - Answered Count
```

Якщо Answered Count дорівнює нулю, відсоток становить 0%.

#### Приклад SINGLE_CHOICE

На запитання відповіли 10 респондентів.

| Варіант | Голоси | Відсоток |
|---|---:|---:|
| Так | 7 | 70% |
| Ні | 3 | 30% |

#### Приклад MULTIPLE_CHOICE

На запитання відповіли 10 респондентів.

| Варіант | Голоси | Відсоток |
|---|---:|---:|
| Java | 8 | 80% |
| Python | 6 | 60% |
| JavaScript | 4 | 40% |

Сума відсотків може перевищувати 100%, оскільки один респондент може вибрати декілька варіантів.

#### TEXT

Для текстових запитань система відображає список отриманих відповідей та кількість заповнених і пропущених запитань.

Текстові відповіді не перетворюються автоматично на категорії.

Показник кількості респондентів у вебінтерфейсі фактично відповідає кількості завершених надсилань, а не кількості унікальних людей.

#### RATING

Для числової шкали відображається розподіл оцінок. У звичайних опитуваннях також обчислюються рівень заповнення та середня кількість заповнених запитань.

### 8.6. CSV Export

Експорт статистики реалізовано окремим сервісом CsvExportService.

Основні характеристики:

- Кодування UTF-8.
- UTF-8 BOM для покращення сумісності з табличними редакторами.
- Кома як роздільник.
- CRLF як роздільник рядків.
- Екранування подвійних лапок.
- Обробка порожніх значень.
- Захист від типових формул CSV Injection.
- Україномовні заголовки стовпців.

Файл містить загальну інформацію про опитування, статистику варіантів та отримані текстові відповіді.

Експорт представляє зведені результати, а не окрему таблицю всіх респондентів.

Сумісність автоматичного розділення стовпців може залежати від регіональних налаштувань табличного редактора.


### 8.7. Оцінювання тестів

У режимі `TEST` підтримуються `SINGLE_CHOICE` та `MULTIPLE_CHOICE`. Кожне запитання має від 1 до 100 балів, необов’язкове пояснення до 2000 символів і щонайменше один правильний варіант; для одиночного вибору правильний варіант рівно один. Бал нараховується лише за точний збіг множини вибраних та правильних ідентифікаторів. Часткові бали не передбачено. Пропущене запитання, якщо пропуск дозволено, дає 0 балів.

`TestGrader` обчислює суму отриманих і максимальних балів та деталі кожного запитання. Відсоток у вебінтерфейсі дорівнює `earnedPoints / maxPoints × 100`. Результат та відповіді зберігаються транзакційно; учасник може переглянути власні відповіді, правильні варіанти та пояснення після надсилання. `PublicSurveyController` перевіряє сесію, а `SubmissionService` і `SubmissionRepository` перевіряють доступ, режим та відповіді, а унікальний частковий індекс у PostgreSQL не допускає повторного запису для тієї самої пари тесту й облікового запису. Це не гарантує ідентифікацію фізичної особи за кількома обліковими записами.

---

## 9. Безпека

### 9.1. Збереження паролів

Для хешування паролів використовується алгоритм:

```text
PBKDF2WithHmacSHA256
```

| Параметр | Значення |
|---|---|
| Кількість ітерацій | 600 000 |
| Розмір випадкової солі | 16 байтів |
| Довжина ключа | 256 біт |
| Генератор випадкових чисел | SecureRandom |
| Представлення | Base64 |

Формат збереженого значення:

```text
iterations$base64Salt$base64Hash
```

```mermaid
flowchart LR
    A["Password"]
    B["SecureRandom Salt"]
    C["PBKDF2-HMAC-SHA256"]
    D["Password Hash"]
    E[("PostgreSQL")]

    A --> C
    B --> C
    C --> D
    D --> E

    classDef security fill:#6366f1,stroke:#4338ca,color:#fff
    class A,B,C,D,E security
```

Для порівняння результатів хешування використовується MessageDigest.isEqual.

### 9.2. Сесійна автентифікація

Після успішного входу створюється користувацька сесія.

Ідентифікатор сесії передається через cookie:

```text
surveyhub_session
```

SessionService відповідає за керування сесіями, визначення поточного користувача та завершення сесії.

Авторські операції виконуються лише після перевірки автентифікації.

### 9.3. Авторизація

Перед виконанням операцій із конкретним опитуванням перевіряється його належність поточному користувачу.

```mermaid
flowchart TD
    A["Protected Request"]
    B{"Valid Session?"}
    C{"Resource belongs to user?"}
    D["Execute Operation"]
    E["401 Unauthorized"]
    F["404 Not Found"]

    A --> B
    B -->|Yes| C
    B -->|No| E
    C -->|Yes| D
    C -->|No| F

    classDef success fill:#16a34a,stroke:#15803d,color:#fff
    classDef error fill:#dc2626,stroke:#b91c1c,color:#fff

    class D success
    class E,F error
```

### 9.4. Захист від SQL Injection

Для передавання параметрів SQL-запитів використовується PreparedStatement.

Приклад:

```java
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class PreparedStatementExample {
    static void findUser(Connection connection, String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                // Обробка результату
            }
        }
    }
}
```

Користувацькі значення передаються як параметри, а не додаються безпосередньо до SQL-команди.

### 9.5. Захист конфігурації

Пароль PostgreSQL передається через змінну середовища:

```text
DB_PASSWORD
```

Облікові дані бази даних не повинні зберігатися у відкритому вигляді в Git-репозиторії.

### 9.6. Доступ до тестових результатів

Автор отримує правильні відповіді (`isCorrect`) і пояснення в редакторі; учасник отримує правильні варіанти та пояснення тільки після власного завершеного проходження. `PublicSurveyService` використовує публічний варіант DTO без цих полів. Сесія перевіряється в `PublicSurveyController`; анонімний маршрут надсилання не приймає тести. Історія фільтрується за ідентифікатором поточного акаунта. Окремого повного аудиту безпеки нових маршрутів не проведено.

### 9.7. Межі безпеки

Поточна версія містить базові механізми захисту навчального вебзастосунку.

Для публічного production-релізу необхідні додаткові заходи:

- HTTPS.
- Обмеження частоти HTTP-запитів.
- Комплексна перевірка захисту від CSRF.
- Перевірка налаштувань cookie.
- Аудит залежностей.
- Централізоване журналювання.
- Резервне копіювання.
- Додатковий захист від автоматизованого надсилання форм.

---

## 10. Обробка помилок

### 10.1. Власні винятки

| Exception | Призначення |
|---|---|
| ValidationException | Некоректні вхідні дані |
| AuthenticationException | Помилка автентифікації |
| DuplicateUserException | Повторне використання username або email |
| SurveyNotFoundException | Опитування або пов'язаний ресурс недоступний |
| SQLException | Помилка виконання операції з БД |

### 10.2. HTTP Status Codes

| Код | Назва | Призначення |
|---|---|---|
| 200 | OK | Успішна операція |
| 201 | Created | Створення ресурсу |
| 400 | Bad Request | Некоректні дані |
| 401 | Unauthorized | Відсутня дійсна автентифікація |
| 404 | Not Found | Ресурс відсутній або недоступний |
| 405 | Method Not Allowed | Непідтримуваний HTTP-метод |
| 409 | Conflict | Конфлікт даних |
| 413 | Payload Too Large | Перевищення допустимого розміру запиту |
| 500 | Internal Server Error | Внутрішня помилка сервера |

Конкретний набір кодів залежить від відповідного контролера.

Приклад JSON-помилки:

```json
{
  "error": "Authentication required"
}
```

Внутрішні технічні помилки бази даних не повинні повертатися користувачу разом із конфіденційними деталями підключення.

---

## 11. Вебінтерфейс

### 11.1. Структура навігації

```mermaid
flowchart TD
    Home["Головна сторінка"]

    Login["Вхід"]
    Register["Реєстрація"]
    Dashboard["Особистий кабінет"]
    Editor["Редактор запитань"]
    Public["Публічне опитування"]
    Stats["Статистика"]
    CSV["CSV File"]

    Home --> Login
    Home --> Register
    Register --> Login
    Login --> Dashboard
    Dashboard --> Editor
    Dashboard --> Public
    Dashboard --> Stats
    Stats --> CSV
    Editor --> Dashboard

    classDef page fill:#6366f1,stroke:#4338ca,color:#fff
    classDef public fill:#8b5cf6,stroke:#7c3aed,color:#fff
    classDef output fill:#16a34a,stroke:#15803d,color:#fff

    class Home,Login,Register,Dashboard,Editor,Stats page
    class Public public
    class CSV output
```

### 11.2. Основні сторінки

| Сторінка | Функціональність |
|---|---|
| Home | Представлення застосунку та навігація |
| Register | Створення облікового запису |
| Login | Вхід у систему |
| Dashboard | Список опитувань, керування та загальні показники |
| Editor | Створення, редагування та видалення запитань |
| Public Survey | Анонімне опитування або авторизований тест, результат і робота над помилками |
| Statistics | Результати, відсотки та CSV-експорт |

### 11.3. Принципи оформлення

Інтерфейс реалізовано без стороннього frontend-фреймворку.

Основні принципи:

- Єдиний візуальний стиль.
- Світлий фон.
- Фіолетові акцентні елементи.
- Карткове представлення опитувань.
- Зрозумілі назви кнопок.
- Візуальне розмежування статусів.
- Повідомлення про успішні операції та помилки.
- Українська мова інтерфейсу.
- Адаптивне компонування елементів.

Перемикач теми реалізовано в `theme.js`: він встановлює атрибут `data-theme` кореневого елемента, а CSS застосовує відповідні кольори. Вибір зберігається в `localStorage` під ключем `surveyhub-theme`. Додаткових запитів до сервера для теми немає. Особистий кабінет містить історію тестів, редактор — поля балів та правильних відповідей, сторінка проходження — результат.

### 11.4. Візуалізація статистики

Сторінка статистики відображає:

- Назву та опис опитування.
- Поточний статус.
- Загальну кількість надсилань.
- Кількість запитань.
- Показники заповнення.
- Горизонтальні індикатори голосів.
- Відсоткові значення.
- Текстові відповіді.
- Кнопку експорту CSV.

---

## 12. Тестування

### 12.1. Стратегія

Для перевірки системи використовуються модульні, інтеграційні та API-тести.

```mermaid
flowchart BT
    Unit["Unit Tests"]
    Integration["Integration Tests"]
    API["HTTP API Tests"]
    Manual["Manual Browser Checks"]

    Unit --> Integration
    Integration --> API
    API --> Manual

    classDef test fill:#6366f1,stroke:#4338ca,color:#fff
    class Unit,Integration,API,Manual test
```

### 12.2. Модульне тестування

Модульні тести перевіряють окремі компоненти без необхідності виконання повного користувацького сценарію.

Основні напрями:

- Хешування та перевірка паролів.
- Автентифікація.
- Валідація даних.
- Керування сесіями.
- Бізнес-логіка опитувань.
- Валідація надсилань.
- Розрахунок статистики.
- Формування CSV.

Для ізоляції залежностей використовується Mockito.

### 12.3. Інтеграційне тестування

Інтеграційні тести перевіряють взаємодію Java-застосунку з PostgreSQL.

| Компонент | Напрям перевірки |
|---|---|
| UserRepository | Збереження та пошук користувачів |
| SurveyRepository | CRUD-операції |
| QuestionRepository | Робота із запитаннями |
| QuestionOptionRepository | Збереження варіантів |
| ResponseRepository | Збереження надсилань |
| AnswerRepository | Збереження відповідей |
| SubmissionRepository | Транзакційність та rollback |
| StatisticsRepository | Отримання статистичних даних |

### 12.4. API-тестування

Перевіряються:

- Обробка коректних HTTP-запитів.
- Некоректні вхідні дані.
- Відсутність автентифікації.
- Недоступні ресурси.
- Помилки бізнес-логіки.
- Обробка винятків.

Додатково реалізовано перевірки валідаторів мультимедіа, числової шкали та 12 тестів `TestGraderTest`: точний збіг варіантів, неправильні та неповні відповіді, пропуск, сумарний бал і недопустимі налаштування.

### 12.5. Результати тестування

<div align="center">

![Total](https://img.shields.io/badge/Total-289-6366F1?style=for-the-badge)
![Passed](https://img.shields.io/badge/Passed-289-22C55E?style=for-the-badge)
![Failed](https://img.shields.io/badge/Failed-0-22C55E?style=for-the-badge)

</div>

| Показник | Значення |
|---|---:|
| Загальна кількість тестів | 289 |
| Успішні | 289 |
| Провалені | 0 |
| Помилки / пропущені | 0 / 0 |
| Успішність | 100% |
| Час виконання | 1 хв 5 с |
| Код завершення процесу | 0 |
| Дата комплексної перевірки | 13.12.2026 |

Комплексний запуск тестів виконано командою `mvn clean test` у терміналі IntelliJ IDEA.

```text
Tests run: 289, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Під час розробки також перевірялися окремі сценарії через браузер та PostgreSQL.

Ручна перевірка версії 2.0: створено та опубліковано `Java Basics Test` із двома запитаннями по 5 балів. Одна правильна відповідь та неповний множинний вибір дали 5/10 (50%). Перевірено відображення пояснень, статистики, історії та блокування повторного проходження. Також перевірено роботу PDF та перемикання тем. Це перевірка окремих сценаріїв, а не повний повторний аудит усіх функцій.

Покриття коду у відсотках, навантажувальні характеристики та результати формального UX-тестування не вимірювалися.

---

## 13. Ризики та альтернативи

### 13.1. Технічні ризики

| Ризик | Вплив | Спосіб зменшення |
|---|---|---|
| Некоректні відповіді | Пошкодження статистики | Серверна валідація |
| Часткове збереження форми | Порушення цілісності | JDBC-транзакції |
| Доступ до чужих опитувань | Порушення конфіденційності | Перевірка власника |
| SQL Injection | Несанкціоновані SQL-операції | PreparedStatement |
| Витік паролів | Компрометація користувачів | PBKDF2 та випадкова сіль |
| Повторне проходження | Викривлення результатів | Для тестів унікальний індекс за акаунтом; анонімні опитування без цього обмеження |
| Паралельна зміна стану опитування | Потенційна неузгодженість операцій | Транзакції та додаткові конкурентні тести |
| CSV Injection | Виконання формул у редакторі | Екранування небезпечних значень |
| Зростання обсягу даних | Збільшення часу відповіді | Оптимізація SQL та індексів |
| Втрата даних | Неможливість відновлення | Резервне копіювання для майбутнього релізу |

Окреме тестування всіх конкурентних сценаріїв залишається завданням для подальшого розвитку.

### 13.2. Архітектурні альтернативи

#### Java HttpServer або Spring Boot

| Java HttpServer | Spring Boot |
|---|---|
| Мінімальна кількість абстракцій | Розвинена екосистема |
| Ручне керування HTTP | Автоматизована маршрутизація |
| Зрозумілий внутрішній процес | Більше готових механізмів |
| Відповідає навчальному рівню проєкту | Потребує додаткового вивчення |

Обрано Java HttpServer, оскільки метою проєкту є практичне розуміння HTTP, Java, JDBC та серверної архітектури без використання великого фреймворку.

#### PostgreSQL або JSON-файли

PostgreSQL забезпечує реляційні зв'язки, транзакції, обмеження цілісності та зручні SQL-запити.

JSON-файли простіші для невеликих прототипів, але менш зручні для збереження пов'язаних сутностей та аналітики.

#### Моноліт або мікросервіси

Для індивідуального навчального проєкту монолітна архітектура є простішою у розробці, тестуванні та локальному запуску.

Мікросервіси додали б складність мережевої взаємодії, конфігурації та розгортання.

#### Анонімні або авторизовані респонденти

Анонімне проходження зменшує кількість дій, необхідних для заповнення форми.

У версії 2.0 обрано комбінований підхід: звичайні опитування залишаються анонімними, а тести вимагають входу для збереження результату і контролю повторних спроб.

#### Динамічна статистика або готові лічильники

Поточна архітектура формує статистику на основі збережених відповідей.

Окремі готові лічильники могли б пришвидшити отримання результатів, але потребували б додаткової синхронізації та контролю цілісності.

---

## 14. Обмеження системи

Поточна версія SurveyHub має такі обмеження:

- Застосунок орієнтований на локальний запуск.
- Публічне HTTPS-розгортання не виконано.
- Не реалізовано підтвердження особи респондента.
- Повторне проходження звичайного опитування дозволене; тест можна надіслати один раз з одного акаунта.
- Для тестів доступне автоматичне оцінювання лише запитань із вибором варіантів.
- Історія залежить від збережених даних тесту; видалення пов’язаних записів каскадне.
- Вкладення зберігаються в БД, що збільшує її обсяг; обмеження розміру не є повною перевіркою безпеки файлів.
- Сесії не призначені для розподіленої серверної інфраструктури.
- Відсутній режим спільного редагування.
- Не реалізовано автоматичне завершення за датою.
- Не передбачено відновлення видалених опитувань через інтерфейс.
- Не проведено формальне навантажувальне тестування.
- Не виміряно покриття коду.
- CSV містить зведену статистику, а не повний набір індивідуальних надсилань.

Ці обмеження не перешкоджають використанню застосунку для демонстрації основних навчальних сценаріїв.

---

### Подальший розвиток (3.0)

- QR-коди для поширення посилань.
- Українська та англійська локалізація.
- Експорт у XLSX (Excel).
- Дублювання та попередній перегляд опитувань.
- Обмеження за датою та часом.
- Пошук, фільтрація, сортування та архів.
- Сповіщення та розширені налаштування облікового запису.

Ці можливості відкладено до версії 3.0. Окрема мобільна версія не входить до плану; наявні адаптивні стилі збережено.

---

## 15. Висновок

SurveyHub реалізовано як багатошаровий вебзастосунок на Java 21 із використанням PostgreSQL, JDBC та стандартного Java HttpServer.

Архітектура забезпечує розділення HTTP-обробки, бізнес-логіки, доступу до даних і представлення інформації.

У процесі розробки реалізовано власну систему автентифікації, керування опитуваннями, чотири типи запитань, анонімні опитування, транзакційне збереження відповідей, статистику, CSV, мультимедіа, авторизовані тести з оцінюванням і дві теми оформлення.

Використання автоматизованих тестів дозволило перевірити основні компоненти системи та взаємодію з базою даних.

Проєкт демонструє практичне застосування принципів об'єктно-орієнтованого програмування, багатошарової архітектури, реляційного моделювання, HTTP API, серверної валідації та контролю версій.

---

<div align="center">

### SurveyHub

**Designed with purpose. Built with Java.**

Java Professional · 2026

**Герасименко Ярослав**

[![GitHub](https://img.shields.io/badge/GitHub-pentasloww-181717?style=for-the-badge&logo=github)](https://github.com/pentasloww)

[README](README.md) • [SDLC](SDLC.md) • [Source Code](https://github.com/pentasloww/SurveyHub)

<img alt="SurveyHub SDD — footer" width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:312E81,50:6366F1,100:8B5CF6&height=100&section=footer"/>

</div>
