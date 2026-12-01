# NoteShare

**NoteShare** — это веб-приложение для обмена нотными записями.
Пользователи могут загружать ноты в PDF, просматривать галерею произведений, знакомиться с композиторами и скачивать понравившиеся файлы. Загруженные ноты проходят модерацию, а администратор управляет каталогом из отдельной панели.

\---

## Функциональность

* **Галерея нот** — каталог одобренных произведений с названием, композитором, сложностью и датой загрузки.
* **Загрузка нот** — пользователи загружают PDF-файлы (до 5 МБ), указывают произведение, композитора, сложность и жанры.
* **Модерация** — новые ноты получают статус `pending` и появляются в галерее только после одобрения администратором.
* **Админ-панель** — добавление и удаление произведений, просмотр нот на проверке, изменение статуса модерации.
* **Композиторы** — список композиторов и страница с их произведениями.
* **Регистрация и вход** — аккаунты пользователей с хэшированием паролей через BCrypt.
* **Роли пользователей** — роль `USER` назначается при регистрации, роль `ADMIN` даёт доступ к панели управления.
* **Скачивание** — выдача PDF-файла нот по запросу.
* **Хранение данных** — пользователи, композиторы, жанры и ноты сохраняются в PostgreSQL.

\---

## Технологический стек

* **Java 17**
* **Jakarta Servlet API 6.1 / JSP / JSTL**
* **PostgreSQL** — база данных
* **BCrypt** — хэширование паролей
* **Lombok** — сокращение шаблонного кода
* **Maven** — сборка проекта (WAR)
* **JUnit 5 / Mockito** — тестирование
* **Tomcat 10+** — сервлет-контейнер

\---

## Установка и запуск

1. Клонируйте репозиторий:

```
git clone https://github.com/ghfcba/NoteShare
```

2. Настройте базу данных PostgreSQL:

   Создайте базу данных `semestr\_noteshare` и пользователя.

   Выполните SQL-скрипты из раздела «Создание БД».

3. Настройте подключение к БД в `src/main/java/ru/itis/noteshare/utils/DataConnection.java`:

```
jdbc:postgresql://localhost:5432/semestr\_noteshare
```

Там же укажите логин и пароль пользователя PostgreSQL.

4. Соберите проект:

```
mvn clean package
```

5. Разверните полученный `target/noteshare-1.0-SNAPSHOT.war` на Tomcat 10+.
6. Перейдите по адресу приложения — стартовой страницей является `/main`.

\---

## Структура проекта

```
src/
└── main/
    ├── java/
    │   ├── Main.java                     # Заполнение БД композиторами
    │   └── ru/itis/noteshare/
    │       ├── dao/                      # Работа с БД (UserDao, ScoreDao, ComposerDao, GenreDao, ScoreGenreDao)
    │       ├── dto/                      # DTO для отображения (ScoreDto)
    │       ├── enums/                    # Сложность и статус модерации
    │       ├── filters/                  # Фильтры доступа (AuthFilter, AdminFilter)
    │       ├── listener/                 # Инициализация DAO и сервисов при старте
    │       ├── models/                   # Сущности (User, Score, Composer, Genre, ScoreGenre, Download)
    │       ├── service/                  # Бизнес-логика и работа с файлами
    │       ├── servlets/                 # Сервлеты страниц и действий
    │       ├── utils/                    # Подключение к БД, хэширование, маппинг
    │       └── validation/               # Валидация входных данных
    └── webapp/
        ├── assets/                       # CSS, JS и загруженные PDF-ноты
        ├── jsp/                          # JSP-страницы
        │   └── fragments/                # Общие header и footer
        └── WEB-INF/                      # web.xml
```

\---

## Создание БД

```
sudo -i -u postgres
psql
create database semestr\_noteshare
```

\---

## Скрипты для создания таблиц

```
CREATE TABLE public.users (
    user\_id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password\_hash VARCHAR(255) NOT NULL,
    registered\_at TIMESTAMP NOT NULL,
    role VARCHAR(20) NOT NULL
);
```

```
CREATE TABLE public.composers (
    composer\_id BIGSERIAL PRIMARY KEY,
    full\_name VARCHAR(100) NOT NULL,
    country VARCHAR(100)
);
```

```
CREATE TABLE public.genres (
    genre\_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);
```

```
CREATE TABLE public.scores (
    score\_id BIGSERIAL PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    user\_id BIGINT NOT NULL REFERENCES public.users(user\_id),
    composer\_id BIGINT NOT NULL REFERENCES public.composers(composer\_id),
    file\_path VARCHAR(255) NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    moderation\_status VARCHAR(20) NOT NULL DEFAULT 'pending',
    uploaded\_at TIMESTAMP NOT NULL
);
```

```
CREATE TABLE public.score\_genres (
    score\_id BIGINT NOT NULL REFERENCES public.scores(score\_id) ON DELETE CASCADE,
    genre\_id BIGINT NOT NULL REFERENCES public.genres(genre\_id) ON DELETE CASCADE,
    CONSTRAINT score\_genres\_pkey PRIMARY KEY (score\_id, genre\_id)
);
```

После создания таблиц при необходимости заполните справочники композиторов и жанров. Композиторов можно добавить запуском `Main.java`, жанры — через SQL:

```
INSERT INTO public.genres (name) VALUES
    ('Классика'),
    ('Джаз'),
    ('Рок');
```

\---

## Страницы и маршруты

* **`/main`** — главная страница приложения.
* **`/score`** — галерея одобренных нот.
* **`/score/page?id=`** — страница произведения с информацией и скачиванием.
* **`/composers`** — список композиторов.
* **`/composer/page?id=`** — произведения выбранного композитора.
* **`/upload`** — загрузка новых нот (только для авторизованных).
* **`/login`** — страница входа.
* **`/register`** — регистрация пользователей.
* **`/logout`** — выход из аккаунта.
* **`/download?scoreId=`** — скачивание PDF-файла нот.
* **`/admin`** — админ-панель (только для роли `ADMIN`).

\---

## JSP страницы

* **main.jsp** — главная страница приложения.
* **score.jsp** — галерея нот.
* **score-details.jsp** — информация о произведении.
* **composer.jsp** — список композиторов.
* **composer-details.jsp** — произведения композитора.
* **upload.jsp** — загрузка нот.
* **login.jsp** — страница входа.
* **register.jsp** — регистрация пользователей.
* **admin.jsp** — административная панель.
* **header.jsp** — общий заголовок и навигация.
* **footer.jsp** — общий подвал сайта.

\---

## Загрузка файлов

PDF-файлы сохраняются в `src/main/webapp/assets/scores` (при развёртывании — в каталог `assets/scores` веб-приложения). Имя файла генерируется как UUID, поэтому исходное название не используется. Допускаются только файлы `.pdf` размером до 5 МБ.