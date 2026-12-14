# Implementation Plan: MVC-вебінтерфейс перегляду та зміни сеансів

**Branch**: `mvc` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/004-mvc-web-interface/spec.md`

## Summary

Замінити статичний генератор задачі 003 на локальний MVC-вебінтерфейс Javalin.
Модель складається з `Rental`, `TripSession` та `TripSessionStorage`; контролер
координує CRUD-виклики, вигляд перетворює предметні результати в HTTP і JSON,
а єдина Javalin-реалізація оголошує маршрути й віддає статичні ресурси.
SQLite продовжує зберігати таблицю `trip_sessions`.

## Technical Context

**Language/Version**: Java 21

**Primary Dependencies**: Maven; Google Guice 7.0.0; Guice AssistedInject 7.0.0;
SQLite JDBC 3.47.1.0; Javalin 6.7.0; Jackson Databind 2.23.1;
SLF4J Simple 2.0.17

**Storage**: Локальний SQLite-файл `target/vehiclerental.db`, таблиця `trip_sessions`

**Testing**: Maven compile/run, REST-запити і перевірка статичних HTML/CSS/JavaScript ресурсів

**Target Platform**: Локальний Java-сервер на порту 8080

**Project Type**: Один Maven-модуль із Java backend і статичними браузерними ресурсами

**Performance Goals**: Вебсторінка доступна одразу після запуску; локальні CRUD-запити обробляються без зовнішнього сервера БД

**Constraints**: Не створювати нові класи-сервіси або таблиці поза задачою;
SQL залишити лише в `SQLiteTripSessionStorage`; предметні класи не бути Singleton;
CSS-бібліотеки не підключати, використовувати власний `style.css`

**Scale/Scope**: Один локальний користувач і таблиця сеансів

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- I. Мінімальна складність — PASS.
- II. Єдина відповідальність — PASS.
- III. Реальний SQLite і локальна імітація — PASS.
- IV. Maven і CLI — PASS.
- V. Google Guice та інверсія — PASS.
- IX. SQL лише в класі-сервісі — PASS.
- X. Javalin і порт 8080 — PASS.
- XI. MVC, модель без HTTP-залежностей — PASS.
- XII. Серверні зміни даних і браузерний сценарій — PASS.
- XIII. Власне оформлення в style.css — PASS.

## Project Structure

### Documentation (this feature)

```text
specs/004-mvc-web-interface/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── vehicle-rental-api.md
```

### Source Code (repository root)

```text
src/main/java/
├── Rental.java
├── TripSession.java
├── TripSessionStorage.java
├── SQLiteTripSessionStorage.java
├── RentalFactory.java
├── RentalPersistenceModule.java
├── VehicleRentalController.java
├── VehicleRentalWebView.java
├── VehicleRentalWebServer.java
└── JavalinVehicleRentalWebServer.java

src/main/resources/public/
├── index.html
├── script.js
└── style.css

docs/
├── class.mmd
├── sequence.mmd
└── component.puml
```

**Structure Decision**: Зберегти безпакетну Maven-структуру на рівні
`src/main/java`, як у задачі 003. Нові відповідальності розділені на model,
controller, view та infrastructure-класи; статичні ресурси розміщені в public.

## Complexity Tracking

Порушень конституції та необхідності додаткового винятку не виявлено.

## Post-Design Constitution Check

- Модель `Rental`/`TripSession` залишена предметною і не отримує HTTP-кодів.
- Контролер координує модель і вигляд, без SQL і Javalin-типів.
- Вигляд перетворює предметні результати в HTTP/JSON без предметних правил.
- Javalin-реалізація є єдиною точкою вебзалежностей і маршрутизації.
- `TripSessionStorage`/`SQLiteTripSessionStorage` зберігають наявну модель БД
  і прив'язку до SQLite.
- Статичні ресурси розміщені в `src/main/resources/public`,
  а оформлення реалізується лише власним `style.css`.
