# Bank REST API

REST API для управления банковскими картами и счетами.

## О проекте

Проект разработан на Spring Boot.

Реализованы:

- JWT аутентификация
- Ролевая модель USER и ADMIN
- Работа с банковскими картами
- Переводы между своими картами
- Работа со счетами
- Liquibase миграции
- Swagger документация

## Технологии

- Java 17
- Spring Boot
- Spring Security
- JWT
- Spring Data JPA
- PostgreSQL
- Liquibase
- Swagger OpenAPI
- Maven
- JUnit 5
- Mockito

## Возможности

### Администратор

- Просмотр всех карт
- Блокировка карт
- Активация карт
- Удаление карт
- Просмотр пользователей

### Пользователь

- Просмотр своих карт
- Поиск карт
- Фильтрация по статусу
- Постраничная выдача
- Просмотр баланса
- Запрос на блокировку карты
- Переводы между своими картами
- Просмотр истории операций

## Настройка PostgreSQL

Создать базу данных:

CREATE DATABASE bank;

Настройки подключения:

spring.datasource.url=jdbc:postgresql://localhost:5432/bank
spring.datasource.username=postgres
spring.datasource.password=postgres

## Liquibase

Все миграции находятся в:

src/main/resources/db/migration

Миграции применяются автоматически при запуске приложения.

## Запуск проекта

1. Клонировать репозиторий

git clone <url>

2. Перейти в директорию проекта

cd project_Bank

3. Создать базу данных bank

4. Запустить приложение

mvn spring-boot:run

## Swagger

После запуска приложения:

http://localhost:8080/swagger-ui/index.html

## Авторизация

Создание пользователя:

POST /users

'''json
{
    "username": "user1",
    "password": "12345"
}
'''

Авторизация:

POST /auth/login

'''json
{
"username": "user1",
"password": "12345"
}
'''

После авторизации необходимо передавать JWT токен:

Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...

## Тестирование

Для проверки бизнес-логики реализованы unit-тесты:

- CardServiceTest
- TransactionServiceTest
- AccountServiceTest

Использованы:

- JUnit 5
- Mockito

## Структура проекта

src/main/java/com/bank

- controller - REST контроллеры
- service - бизнес-логика
- repository - работа с БД
- model/entity - сущности
- dto - объекты передачи данных
- security - JWT и Spring Security
- exception - обработка ошибок
- config - конфигурация приложения

## Безопасность

- Пароли хранятся в BCrypt-хеше
- Используется JWT-аутентификация
- Номера карт хранятся в зашифрованном виде
- Номера карт отображаются в маскированном формате
- Реализовано разграничение доступа по ролям USER и ADMIN