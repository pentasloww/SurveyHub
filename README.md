
# 📊 SurveyHub

<div align="center">

### Система онлайн-опитувань

**Створюй опитування. Збирай відповіді. Аналізуй результати.**

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-blue?style=for-the-badge&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Build-red?style=for-the-badge&logo=apachemaven)
![Status](https://img.shields.io/badge/Status-In_Development-yellow?style=for-the-badge)

</div>

---

## 📖 Про проєкт

**SurveyHub** — вебзастосунок для створення, проведення та аналізу онлайн-опитувань.

Система дозволятиме користувачам створювати власні опитування, додавати запитання різних типів, поширювати посилання серед респондентів та переглядати результати.

Проєкт розробляється в межах навчального курсу Java Professional без використання Spring Framework.

## 🚀 Функціональні можливості

| Можливість | Статус |
|---|---|
| Власний HTTP-сервер | ✅ Реалізовано |
| Підключення PostgreSQL | ✅ Реалізовано |
| Головна сторінка | ✅ Реалізовано |
| Моделі предметної області | ✅ Реалізовано |
| Збереження користувачів | ✅ Реалізовано |
| Пошук користувачів | ✅ Реалізовано |
| Збереження та пошук опитувань за власником | 🛠️ У розробці |
| Реєстрація та авторизація | 📋 Заплановано |
| Створення та редагування опитувань через сайт | 📋 Заплановано |
| Запитання різних типів | 📋 Заплановано |
| Публікація за унікальним посиланням | 📋 Заплановано |
| Анонімне проходження опитувань | 📋 Заплановано |
| Статистика відповідей | 📋 Заплановано |
| Експорт результатів у CSV | 📋 Заплановано |

## 🛠 Технології

### Backend

- Java 21
- Java HttpServer
- JDBC
- Gson
- Maven

### Frontend

- HTML5
- CSS3
- JavaScript (заплановано)

### Database

- PostgreSQL 18
- SQL

### Testing

- JUnit 5
- Mockito

### Development tools

- IntelliJ IDEA
- Git
- GitHub
- pgAdmin 4

## 🏗 Архітектура застосунку

Проєкт розробляється з використанням багатошарової архітектури, яка дозволяє розділити обробку HTTP-запитів, бізнес-логіку та роботу з базою даних.

Цільова архітектура:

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
│   │   │   │   └── SurveyRepository.java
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
│           └── UserRepositoryTest.java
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

У базі даних використовуються первинні та зовнішні ключі, обмеження унікальності, перевірки значень та каскадне видалення залежних записів.

## 📝 Типи запитань

| Тип | Опис |
|---|---|
| SINGLE_CHOICE | Вибір одного варіанта відповіді |
| MULTIPLE_CHOICE | Вибір декількох варіантів |
| TEXT | Введення текстової відповіді |

Типи запитань представлені за допомогою enum `QuestionType`.

## 📦 Repository Layer

Репозиторії забезпечують взаємодію Java-застосунку з PostgreSQL через JDBC.

### UserRepository

| Метод | Призначення |
|---|---|
| save() | Збереження користувача |
| findById() | Пошук за ідентифікатором |
| findByEmail() | Пошук за електронною поштою |
| findByUsername() | Пошук за іменем користувача |

### SurveyRepository

| Метод | Призначення |
|---|---|
| save() | Збереження нового опитування |
| findByUserId() | Отримання опитувань користувача |

Для виконання SQL-запитів використовується PreparedStatement, а для автоматичного закриття ресурсів — try-with-resources.

## 🌐 HTTP Endpoints

| Метод | Шлях | Призначення |
|---|---|---|
| GET | / | Головна сторінка |
| GET | /api/health | Перевірка доступності сервера |
| GET | /static/ | Статичні ресурси |

Перелік API буде розширюватися під час розробки.

## 🧪 Тестування

Для перевірки роботи застосунку використовується JUnit 5.

### Поточні результати

| Тест | Результат |
|---|---|
| shouldSaveAndFindUser | ✅ Passed |
| shouldReturnEmptyWhenUserDoesNotExist | ✅ Passed |

**Tests passed: 2/2**

Інтеграційні тести UserRepository перевіряють реальну взаємодію з PostgreSQL, збереження користувача та пошук записів.

Тестові записи видаляються після завершення перевірки.

Для запуску інтеграційних тестів необхідно налаштувати підключення до бази даних та змінну середовища DB_PASSWORD.

Тестування SurveyRepository заплановано на наступних етапах.

## 🔐 Безпека

На поточному етапі реалізовано:

- Використання параметризованих SQL-запитів.
- Збереження пароля бази даних у змінній середовища.
- Обмеження цілісності даних на рівні PostgreSQL.

Заплановано:

- Безпечне хешування паролів користувачів.
- Авторизацію та керування сесіями.
- Валідацію вхідних даних.
- Перевірку прав доступу до опитувань.

## 📌 Етапи розробки

### Етап 1. Підготовка проєкту

- [x] Створення GitHub-репозиторію
- [x] Налаштування Maven
- [x] Підключення залежностей
- [x] Підготовка SDLC та SDD

### Етап 2. Сервер та база даних

- [x] Створення HTTP-сервера
- [x] Налаштування PostgreSQL
- [x] Створення SQL-схеми
- [x] Реалізація JDBC-підключення

### Етап 3. Backend

- [x] Створення моделей даних
- [x] Реалізація UserRepository
- [x] Інтеграційні тести UserRepository
- [ ] Завершення SurveyRepository
- [ ] Реалізація QuestionRepository
- [ ] Реалізація QuestionOptionRepository
- [ ] Реалізація ResponseRepository
- [ ] Реалізація AnswerRepository
- [ ] Реалізація сервісного шару
- [ ] Реєстрація та авторизація
- [ ] Розробка API

### Етап 4. Frontend

- [x] Створення головної сторінки
- [x] Базове оформлення CSS
- [ ] Сторінка реєстрації
- [ ] Сторінка авторизації
- [ ] Особистий кабінет
- [ ] Конструктор опитувань
- [ ] Сторінка проходження опитування
- [ ] Сторінка результатів

### Етап 5. Завершення проєкту

- [ ] Тестування основного функціоналу
- [ ] Виправлення помилок
- [ ] Рефакторинг
- [ ] Оновлення документації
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

Підключитися до бази даних surveyhub та виконати SQL-скрипт:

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

Встановити змінну середовища DB_PASSWORD зі своїм паролем PostgreSQL у Run Configuration.

### 5. Запуск застосунку

Запустити клас Main.java через IntelliJ IDEA.

Після успішного запуску відкрити:

```text
http://localhost:8080
```

## 👨‍💻 Автор

**Герасименко Ярослав**

- Курс: Java Professional
- Рік розробки: 2026
- GitHub: [pentasloww](https://github.com/pentasloww)

---

<div align="center">

### 📊 SurveyHub

**Create. Share. Analyze.**

🚧 Project is under active development 🚧

© 2026 SurveyHub

</div>
