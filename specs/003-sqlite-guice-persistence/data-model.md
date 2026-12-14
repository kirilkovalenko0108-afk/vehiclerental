# Модель даних

## `TripSession`

Клас-частина зв'язку композиції `Rental` — `TripSession`.

| Поле | Тип | Обов'язкове | Правило |
|---|---|---|---|
| `sessionId` | String | Так | Ідентифікатор сеансу |
| `startLocation` | String | Після старту | Не порожнє у сформованому записі |
| `endLocation` | String | Після завершення | При відсутності даних `"невідомо"` |
| `durationMinutes` | int | Так | Додатне значення поточного прототипу |

Повторні виконання сценарію створюють окремі записи для кожного завершення.
Попередні записи не видаляються.

## Таблиця SQLite

Назва таблиці: `trip_sessions`.

| Колонка | SQLite-тип | Обмеження |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY, AUTOINCREMENT |
| `session_id` | TEXT | NOT NULL |
| `start_location` | TEXT | NOT NULL |
| `end_location` | TEXT | NOT NULL |
| `duration_minutes` | INTEGER | NOT NULL |

## Інтерфейс сервісу збереження

Методи предметної області:

- `saveTripSession(TripSession session)` — зберігає атрибути завершеного сеансу;
- `readTripSessions()` — повертає записи для побудови HTML.

`Rental` отримує інтерфейс через Constructor Injection і викликає метод збереження
після завершення сеансу.
