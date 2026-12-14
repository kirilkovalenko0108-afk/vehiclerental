# Служба прокату транспорту

Навчальний Java-застосунок для перегляду й керування сеансами поїздок через
локальний MVC-вебінтерфейс. Java 21, Maven, Google Guice, SQLite та Javalin.

## Передумови та запуск

- JDK 21;
- Apache Maven;
- вільний локальний порт 8080.

```powershell
mvn clean compile
mvn exec:java
```

Після запуску відкрийте <http://localhost:8080/>. Сервер зупиняється разом із
процесом після Ctrl+C.

## Модель і MVC

- `Rental` — предметна модель: перевіряє правила, координує операції із
  сеансами та використовує `TripSessionStorage`.
- `TripSession` — сеанс із `sessionId`, початковою та кінцевою локаціями й
  додатною тривалістю в хвилинах. Порожні локації зберігаються як «невідомо»;
  ідентифікатор після створення не змінюється.
- `SQLiteTripSessionStorage` — єдиний клас із SQL-запитами; зберігає записи у
  `target/vehiclerental.db`.
- `VehicleRentalController` координує модель і `VehicleRentalWebView`.
- `VehicleRentalWebView` перетворює результати предметної моделі на HTTP-коди й
  JSON-відповіді.
- `JavalinVehicleRentalWebServer` — єдине місце маршрутів, Javalin і JSON.
  Guice прив'язує вебсервер та SQLite-сховище до їхніх інтерфейсів.
- Статичні HTML, JavaScript і CSS-файли містяться в
  `src/main/resources/public/`; оформлення реалізує власний файл стилів у
  офіційному синьо-сірому стилі.

## REST API

Базова адреса: `http://localhost:8080`.

| Метод | Маршрут | Призначення |
|---|---|---|
| `GET` | `/api/VehicleRental` | Отримати масив усіх сеансів |
| `POST` | `/api/VehicleRental` | Додати сеанс; відповідь `201` |
| `PUT` | `/api/VehicleRental/{id}` | Повністю виправити сеанс; ID у тілі має збігатися з ID маршруту |
| `DELETE` | `/api/VehicleRental/{id}` | Видалити сеанс |

POST і PUT приймають повний JSON-набір `sessionId`, `startLocation`,
`endLocation`, `durationMinutes`. Ідентифікатор має бути унікальним, тривалість —
додатним цілим числом. Відмови повертаються з українським повідомленням у полі
`message`; коди 400, 404 і 409 означають некоректні дані, відсутній сеанс і
конфлікт відповідно.

## UML

- `docs/class.mmd` — класи предметної моделі та MVC;
- `docs/sequence.mmd` — потік CRUD-запитів;
- `docs/component.puml` — компоненти вебзастосунку.
