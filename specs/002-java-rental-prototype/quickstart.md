# Quickstart: Імітаційний прототип (feature 002)

## Передумови
- Встановлений JDK (рекомендовано 17 LTS; працює і на JDK 11+).
- Командний рядок PowerShell.
- Робоча директорія: корінь репозиторію `vehiclerental`.

Перевірка:
```powershell
javac -version
java -version
```

## Компіляція (PowerShell)
```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$files = Get-ChildItem -Recurse -Path src -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
```

## Запуск демо-сценарію
```powershell
java -Dfile.encoding=UTF-8 -cp out RentalDemo
```

## Очікуваний результат (ручна перевірка)
У консолі (українською) видно:
- UC1: перевірка доступності → бронювання створено.
- UC2: оренду підтверджено → транспорт розблоковано → поїздка розпочата (локація/трекінг).
- UC4: завершення оренди → геолокація відсутня → використано `"невідомо"` → тривалість/тариф/сума → рахунок сформовано.
- Граничні випадки: недоступний транспорт (відмова), відхилення бронювання оператором (повернення у `Доступний`).
- UC3: реєстрація дефекту → стан `Несправний` → виведення `Виведений з обігу`.
- Контрольована помилка: навмисно некоректний аргумент (порожнє ім'я) з повідомленням українською, без stack trace.

Деталі моделі: `specs/002-java-rental-prototype/data-model.md`. Контракт виводу: `specs/002-java-rental-prototype/contracts/cli-demo-contract.md`.
