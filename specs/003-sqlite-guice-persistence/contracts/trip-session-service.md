# Контракт сервісу сеансів

## Збереження

```text
void saveTripSession(TripSession session)
```

- Приймає об'єкт предметної області `TripSession`;
- Не приймає JDBC-класів у сигнатурі предметної області;
- Зберігає атрибути в `target/vehiclerental.db`;
- Не видаляє попередні записи.

## Читання

```text
List<TripSessionRecord> readTripSessions()
```

- Повертає всі збережені записи;
- Використовується генератором `target/index.html`.
