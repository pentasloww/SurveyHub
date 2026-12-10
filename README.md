# 📊 SurveyHub

<div align="center">

### Система онлайн-опитувань

Створюй опитування. Збирай відповіді. Аналізуй результати.

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven)
![Status](https://img.shields.io/badge/Status-In_Development-yellow?style=for-the-badge)

</div>

---

## 📖 Про проєкт

**SurveyHub** - вебзастосунок для створення, поширення та проходження онлайн-опитувань.

Основна ідея проєкту полягає у створенні зручної платформи, яка дозволить користувачам самостійно формувати опитування, збирати відповіді та аналізувати отримані результати.

Проєкт розробляється в рамках навчального курсу **Java Professional**.

## 🚀 Запланований функціонал

| Можливість | Опис |
|---|---|
| 👤 Особистий кабінет | Реєстрація та авторизація користувачів |
| 📝 Конструктор опитувань | Створення та редагування опитувань |
| ❓ Запитання | Підтримка різних типів запитань |
| 🔗 Публікація | Поширення опитувань за унікальним посиланням |
| 📋 Проходження | Заповнення опитувань респондентами |
| 📈 Статистика | Перегляд та аналіз отриманих відповідей |
| 📥 Експорт | Збереження результатів у форматі CSV |

## 🛠 Технології

### Backend

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven)

- Java 21
- Java HttpServer
- JDBC
- Maven

### Frontend

![HTML](https://img.shields.io/badge/HTML5-E34F26?style=flat-square&logo=html5&logoColor=white)
![CSS](https://img.shields.io/badge/CSS3-1572B6?style=flat-square&logo=css3&logoColor=white)
![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=flat-square&logo=javascript&logoColor=black)

- HTML5
- CSS3
- JavaScript

### Database

![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white)

- PostgreSQL
- SQL

## 📁 Структура проєкту

```text
SurveyHub/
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
│   │   └── resources/
│   │       ├── db/
│   │       │   └── schema.sql
│   │       └── static/
│   │           ├── index.html
│   │           └── style.css
│   └── test/
├── pom.xml
└── README.md
```

## 🗄 База даних

Для збереження інформації використовується PostgreSQL.

| Таблиця | Призначення |
|---|---|
| `users` | Дані користувачів |
| `surveys` | Створені опитування |
| `questions` | Запитання опитувань |
| `question_options` | Варіанти відповідей |
| `responses` | Результати проходження опитувань |
| `answers` | Відповіді на окремі запитання |

## 📌 Етапи розробки

### Підготовка проєкту

- [x] Створення GitHub-репозиторію
- [x] Налаштування Maven
- [x] Формування структури проєкту
- [x] Реалізація HTTP-сервера
- [x] Створення головної сторінки

### База даних

- [x] Створення бази даних
- [x] Створення SQL-схеми
- [x] Налаштування JDBC
- [x] Перевірка підключення до PostgreSQL

### Backend

- [x] Створення моделі User
- [ ] Реалізація інших моделей
- [ ] Реалізація репозиторіїв
- [ ] Реалізація сервісів
- [ ] Реєстрація та авторизація
- [ ] REST API
- [ ] Валідація даних

### Frontend

- [x] Базовий дизайн головної сторінки
- [ ] Сторінка реєстрації
- [ ] Сторінка авторизації
- [ ] Особистий кабінет
- [ ] Конструктор опитувань
- [ ] Сторінка проходження опитування
- [ ] Сторінка результатів

### Завершення

- [ ] Модульне тестування
- [ ] Інтеграційне тестування
- [ ] Виправлення помилок
- [ ] Фінальна документація

## 💻 Поточний запуск

Після налаштування PostgreSQL, створення бази даних `surveyhub`, виконання `schema.sql` та встановлення змінної середовища `DB_PASSWORD` необхідно запустити клас `Main.java`.

Вебзастосунок доступний за адресою:

http://localhost:8080

## 👨‍💻 Автор

**Герасименко Ярослав**

- Група: КНД-22
- Курс: Java Professional
- Рік розробки: 2026
- GitHub: [pentasloww](https://github.com/pentasloww)

---

<div align="center">

**SurveyHub © 2026**

🚧 Проєкт перебуває на етапі активної розробки.

</div>
