# Швидка перевірка задачі 004

## Передумови

- JDK 21;
- Maven;
- браузер;
- порт 8080 доступний для локального застосунку.

## Збирання й запуск

```powershell
mvn clean compile
mvn exec:java
```

Після запуску відкрийте `http://localhost:8080/`.

## Перевірка порожнього стану

1. Видаліть або тимчасово перенесіть існуючий `target/vehiclerental.db`.
2. Запустіть застосунок.
3. Очікуйте порожню таблицю без помилкового рядка даних.

## Перевірка GET

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/VehicleRental"
```

Очікування: JSON-масив або `[]`.

## Перевірка POST

```powershell
$body = @{
  sessionId = "TS-TEST-001"
  startLocation = "Київ"
  endLocation = "Львів"
  durationMinutes = 15
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "http://localhost:8080/api/VehicleRental" -ContentType "application/json" -Body $body
```

Очікування: HTTP 201 і JSON-повідомлення.

## Перевірка PUT

```powershell
$body = @{
  sessionId = "TS-TEST-001"
  startLocation = "Київ"
  endLocation = "Одеса"
  durationMinutes = 20
} | ConvertTo-Json

Invoke-RestMethod -Method Put -Uri "http://localhost:8080/api/VehicleRental/TS-TEST-001" -ContentType "application/json" -Body $body
```

Очікування: HTTP 200 і оновлений рядок після повторного GET.

## Перевірка відмов

- Повторний POST того самого `sessionId`: очікується HTTP 409.
- PUT із різними `sessionId` у тілі та маршруті: HTTP 409.
- `durationMinutes = 0`: HTTP 400.
- PUT або DELETE для відсутнього ідентифікатора: HTTP 404.
- Після помилки значення форми залишаються введені.

## Перевірка DELETE

```powershell
Invoke-RestMethod -Method Delete -Uri "http://localhost:8080/api/VehicleRental/TS-TEST-001"
```

Очікування: HTTP 200 і видалення рядка після повторного GET.
