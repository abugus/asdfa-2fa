# Система двухфакторной аутентификации (2FA)

Учебное приложение, реализующее механизм двухфакторной аутентификации пользователя на основе логина/пароля и одноразового OTP-кода.

В проекте используется облачная база данных **NeonDB**, а код доставки OTP выводится в лог — это стандартный и полностью достаточный вариант для учебных проектов.

---

## 🚀 Используемые технологии

- **Java 17**
- **Spring Boot 3**
- Spring Web (REST API)
- Spring Data JPA (доступ к БД)
- Hibernate ORM
- PostgreSQL (NeonDB — облачная БД)
- Lombok
- Spring Validation
- Swagger UI (OpenAPI 3)
- Maven

---

## 🎯 Основной функционал приложения

- Регистрация и хранение пользователей
- Авторизация по логину и паролю
- Создание сессии аутентификации
- Генерация одноразового OTP-кода
- Выбор канала доставки (EMAIL / SMS)
- Модуль доставки кодов (вывод OTP в лог)
- Проверка OTP-кода
- Блокировка / завершение сессии
- Хранение истории OTP и сессий в БД

---

## 🌐 REST API

Документация доступна по адресу:
http://localhost:8080/swagger-ui/index.html


Swagger позволяет выполнять запросы **интерактивно**.

# 📌 API

## 🔹 1. POST `/api/auth/login`

### Запуск процедуры аутентификации, отправка OTP-кода.

### Пример запроса:

```json
{
  "login": "dima",
  "password": "123456",
  "channelType": "EMAIL"
}
```
Если channelType не указан → используется "EMAIL".

Пример ответа:
```
{
  "sessionId": 1,
  "message": "OTP code sent"
}
```
В логах приложения будет отображено:
```
Отправка EMAIL: dima -> dima@example.com   КОД: 482901
```
## 🔹 2. POST /api/auth/verify

### Проверка OTP-кода и завершение аутентификации.

Пример запроса:
```
{
  "sessionId": 1,
  "code": "482901"
}
```

Пример ответа при успехе:
```
{
  "success": true,
  "message": "Authentication successful"
}
```
При ошибке:
```
{
  "success": false,
  "message": "Invalid or expired code"
}
```
# 💾 Структура базы данных

Схема создаётся автоматически.

Используются таблицы:

users

| Поле           | Тип    | Описание       |
| -------------- | ------ | -------------- |
| id             | bigint | PK             |
| login          | text   | Логин          |
| password_hash  | text   | Пароль         |
| email          | text   | Email          |
| phone          | text   | Телефон        |
| account_status | text   | ACTIVE/BLOCKED |

auth_sessions

| Поле       | Описание                |
| ---------- | ----------------------- |
| id         | PK                      |
| user_id    | FK → users              |
| created_at | Время создания          |
| status     | ACTIVE/SUCCESS/REJECTED |
| ip_address | IP пользователя         |

otp_codes

| Поле         | Описание               |
| ------------ | ---------------------- |
| id           | PK                     |
| session_id   | FK → auth_sessions     |
| channel_id   | FK → delivery_channels |
| value        | Значение OTP           |
| generated_at | Создан                 |
| expires_at   | Истекает               |
| used         | Использован?           |

delivery_channels

| type(EMAIL/SMS) | name | status |

# 🔗 Связи сущностей

Один User → много AuthSession

Одна AuthSession → много OtpCode

Один DeliveryChannel → много OtpCode

# 📁 Структура проекта
```
src/main/java/ru/ugntu/asdfa2fa/
│
├── controller/
│     └── AuthController.java
│
├── service/
│     ├── UserService.java
│     ├── AuthService.java
│     ├── OtpService.java
│     └── DeliveryService.java
│
├── entity/
│     ├── User.java
│     ├── AuthSession.java
│     ├── OtpCode.java
│     └── DeliveryChannel.java
│
├── repository/
│     ├── UserRepository.java
│     ├── AuthSessionRepository.java
│     ├── OtpCodeRepository.java
│     └── DeliveryChannelRepository.java
│
├── dto/
│     ├── LoginRequest.java
│     ├── LoginResponse.java
│     ├── VerifyOtpRequest.java
│     └── VerifyOtpResponse.java
│
└── util/
└── OtpGenerator.java
```
# 🧪 Как протестировать

1. Запустить приложение
2. Открыть Swagger:
   http://localhost:8080/swagger-ui/index.html
3. Выполнить ```/api/auth/login```
Скопировать OTP из логов.
4. Выполнить ```/api/auth/verify``` Ввести sessionId и OTP.

# 🔧 Настройки БД (application.yml)
```
spring:
datasource:
url: jdbc:postgresql://ep-orange-recipe-a49ywmle-pooler.us-east-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require
username: neondb_owner
password: npg_vL2gTIYX3ZwO

jpa:
hibernate:
ddl-auto: update
show-sql: true
database-platform: org.hibernate.dialect.PostgreSQLDialect

server:
port: 8080
```
# 📥 Инициализация данных (data.sql)
```
INSERT INTO users (login, password_hash, email, phone, account_status)
VALUES ('dima', '123456', 'dima@example.com', '+70000000000', 'ACTIVE')
ON CONFLICT DO NOTHING;

INSERT INTO delivery_channels (type, name, status)
VALUES 
 ('EMAIL', 'Email delivery', 'ACTIVE'),
 ('SMS', 'SMS delivery', 'ACTIVE')
ON CONFLICT DO NOTHING;
```

# 📌 Примечание
Для учебных целей OTP доставляется через лог приложения.
Подключение реального SMS/email сервиса возможно, но не требуется.
