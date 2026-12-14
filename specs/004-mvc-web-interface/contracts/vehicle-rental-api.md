# Контракт API VehicleRental

Базова адреса: `http://localhost:8080`

## GET /api/VehicleRental

Успіх: HTTP 200.

Відповідь: JSON-масив об'єктів:

```json
[
  {
    "sessionId": "TS-RNT-V-001-001",
    "startLocation": "Київ",
    "endLocation": "Київ",
    "durationMinutes": 15
  }
]
```

Порожня БД: `[]`.

## POST /api/VehicleRental

Тіло запиту:

```json
{
  "sessionId": "TS-RNT-V-002-001",
  "startLocation": "Київ",
  "endLocation": "невідомо",
  "durationMinutes": 15
}
```

- Успіх: HTTP 201 і `{"message":"Сеанс успішно додано."}`;
- некоректні дані: HTTP 400;
- заборонений повтор `sessionId`: HTTP 409;
- помилка БД: зрозуміла відмова з українським повідомленням.

## PUT /api/VehicleRental/{id}

Тіло містить повний набір:

```json
{
  "sessionId": "TS-RNT-V-001-001",
  "startLocation": "Київ",
  "endLocation": "Львів",
  "durationMinutes": 20
}
```

- Успіх: HTTP 200 і `{"message":"Сеанс успішно виправлено."}`;
- об'єкт відсутній: HTTP 404;
- значення не проходять перевірку: HTTP 400;
- `sessionId` у тілі не збігається з `{id}`: HTTP 409;
- помилка БД: відмова українською мовою.

## DELETE /api/VehicleRental/{id}

- Успіх: HTTP 200 і `{"message":"Сеанс успішно видалено."}`;
- об'єкт відсутній: HTTP 404;
- помилка БД: відмова українською мовою.

## Формат відмови зміни

Усі POST/PUT/DELETE відмови повертаються як:

```json
{
  "message": "Українськомовне пояснення відмови"
}
```
