# TShirts Stock API

REST API для управления складом футболок.  
Реализовано на **Spring Boot**, **Spring Data JPA**, **PostgreSQL** с автоматической документацией через **Swagger/OpenAPI**.

## 🚀 Возможности
- Регистрация прихода футболок
- Регистрация отпуска футболок
- Получение количества футболок с фильтрацией
- Обновление данных по футболкам
- Загрузка партий футболок из CSV
- Документация API через Swagger UI
- Покрытие функционала unit-тестами (Gradle + JUnit)

## Стек технологий
- Java 21
- Spring Boot 2.7.18
- Spring Data JPA + Hibernate
- PostgreSQL
- Lombok
- Springdoc OpenAPI (Swagger UI)
- JUnit 5

## Установка и запуск

### Запустить PostgreSQL в Docker
docker run --name tshirts-postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=tshirts \
  -p 5432:5432 \
  -d postgres:15
