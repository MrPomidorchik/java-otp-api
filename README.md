# Java OTP API

Java OTP API — REST API на Java для защиты пользовательских операций с помощью одноразовых временных кодов подтверждения. Сервис позволяет регистрировать пользователей, выполнять вход по JWT-токену, генерировать OTP-коды для операций, отправлять их через Email, SMS-эмулятор, Telegram или сохранять в файл, а также проверять введённые пользователем коды.

## Стек

- Java 25
- Maven — сборка проекта
- PostgreSQL 18.3 
- JDBC — работа с БД
- Flyway — миграции БД
- com.sun.net.httpserver — HTTP-сервер
- JWT — авторизация
- BCrypt — хеширование паролей
- Jackson — обработка JSON
- Logback — логирование
- Angus Mail SMTP — работа с SMTP
- JSMPP — работа с SMPP
- Docker

## Быстрый старт

### Через Docker Compose, который поднимает и базу, и приложение:

Создайте .env.docker (см. .env.example)

```bash
docker compose up --build
```

Сервис будет доступен на `http://localhost:8080`

```bash
# Остановить проект
docker compose down
```

```bash
# Полное удаление контейнеров и данных PostgreSQL
docker compose down -v
```

### Локальный запуск

Создайте .env (см. .env.example)

```bash
# 1. Создание базы данных
CREATE DATABASE otp_api;
```

```bash
# 2. Запуск приложения
mvn clean compile exec:java
```

Сервис будет доступен на `http://localhost:8080`

## API

### Аутентификация

| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/api/auth/register` | Регистрация нового пользователя |
| POST | `/api/auth/login` | Вход, возвращает JWT-токен |

### Admin API (требуют `Authorization: Bearer <token>`)

| Метод  | URL | Описание                                     |
|--------|-----|----------------------------------------------|
| GET    | `/api/admin/otp-config` | Просмотр конфигурации OTP                    |
| PUT    | `/api/admin/otp-config` | Изменение конфигурации OTP                   |
| GET    | `/api/admin/users` | Список пользователей (кроме администраторов) |
| DELETE | `/api/admin/users/{id}` | Удаление пользователя                        |

### User API (требуют `Authorization: Bearer <token>`)

| Метод | URL                      | Описание      |
|-------|--------------------------|---------------|
| POST  | `/api/otp/generate`                 | Генерация OTP |
| POST  | `/api/otp/validate` | Проверка OTP  |

## Примеры запросов

```bash
# Регистрация администратора
curl -X POST http://localhost:8080/api/auth/register \ 
  -H "Content-Type: application/json" \ 
  -d '{ "login": "admin", "password": "admin123", "role": "ADMIN", "email": "admin@example.com", "phone": "79990000000", "telegramChatId": null }'

# Регистрация пользователя
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{ "login": "user1", "password": "user123", "role": "USER", "email": "user@example.com", "phone": "79991111111", "telegramChatId": null }'

# Вход администратора (после входа, сохраните полученный в ответе JWT-токен)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{ "login": "admin", "password": "admin123" }'

# Вход пользователя (после входа, сохраните полученный в ответе JWT-токен)
curl -X POST http://localhost:8080/api/auth/login \ 
  -H "Content-Type: application/json" \ 
  -d '{ "login": "user1", "password": "user123" }'

# Получить конфигурацию OTP
curl -X GET http://localhost:8080/api/admin/otp-config \ 
  -H "Authorization: Bearer ADMIN_TOKEN"

# Изменить конфигурацию OTP
curl -X PUT http://localhost:8080/api/admin/otp-config \ -H "Content-Type: application/json" \ 
  -H "Authorization: Bearer ADMIN_TOKEN" \ 
  -d '{ "codeLength": 6, "lifetimeSeconds": 300 }'
  
# Получить список пользователей
curl -X GET http://localhost:8080/api/admin/users \ 
  -H "Authorization: Bearer ADMIN_TOKEN"
  
# Удалить пользователя
curl -X DELETE http://localhost:8080/api/admin/users/{ID} \ 
  -H "Authorization: Bearer ADMIN_TOKEN"
  
# Сгенерировать OTP-код (CHANNEL_TYPE = FILE | EMAIL | SMS | TELEGRAM)
curl -X POST http://localhost:8080/api/otp/generate \ 
  -H "Content-Type: application/json" \ 
  -H "Authorization: Bearer USER_TOKEN" \ 
  -d '{ "operationId": "payment-123", "channel": "CHANNEL_TYPE" }'
  
# Проверить OTP-код
curl -X POST http://localhost:8080/api/otp/validate \ 
  -H "Content-Type: application/json" \ 
  -H "Authorization: Bearer USER_TOKEN" \ 
  -d '{ "operationId": "payment-123", "code": "123456" }'
```

## Архитектура

```
otp-api/
└── src/main/
    ├── java/com/example/otp
    │   ├── Main.java               — точка входа
    │   ├── api                     — HTTP-обработчики
    │   ├── config                  — конфигурация приложения
    │   ├── dao                     — работа с БД
    │   ├── dto                     — объекты запросов/ответов
    │   ├── model                   — доменные модели
    │   ├── notification            — отправка кодов
    │   ├── security                — безопасность и токены
    │   └── service                 — бизнес-логика
    │
    └── resources/db/migration      — SQL-миграции
```
