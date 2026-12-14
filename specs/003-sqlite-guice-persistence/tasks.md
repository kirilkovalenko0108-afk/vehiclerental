# Tasks: Збереження даних SQLite через Google Guice

**Input**: Design documents from `specs/003-sqlite-guice-persistence/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

## Phase 1: Setup (Project Infrastructure)

**Purpose**: Перетворити поточний проєкт на Maven-проєкт без втрати класів предметної області.

- [X] T001 Створити стандартну Maven-структуру `src/main/java/` і `target/` у корені проєкту
- [X] T002 Перемістити наявні Java-класи з `src/*.java` у `src/main/java/` з головним класом `RentalDemo.java`
- [X] T003 Створити root `pom.xml` з координатами артефакту `vehiclerental`, JDK 21, Google Guice 7 і sqlite-jdbc
- [X] T004 Додати у `pom.xml` залежність `guice-assistedinject`
- [X] T005 Налаштувати exec entry point Maven для запуску класу `RentalDemo` у `pom.xml`
- [X] T006 Оновити README.md у корені описом Maven-збірки, запуску і шляхів `target/vehiclerental.db`, `target/index.html`
- [X] T007 Додати рядок `target/` до root `.gitignore`

---

## Phase 2: Foundational (Blocking Infrastructure)

**Purpose**: Створити спільну основу SQLite, контракт сервісу і конфігурацію Guice для всіх user stories.

**⚠️ CRITICAL**: Жодна user story не починається до завершення цієї фази.

- [X] T008 Створити інтерфейс предметної області `TripSessionStorage` у `src/main/java/TripSessionStorage.java`
- [X] T009 Створити клас запису читання `TripSessionRecord` у `src/main/java/TripSessionRecord.java`
- [X] T010 Створити реалізацію `SQLiteTripSessionStorage` у `src/main/java/SQLiteTripSessionStorage.java` і перенести всі SQL-команди лише сюди
- [X] T011 Додати в `SQLiteTripSessionStorage` створення таблиці `trip_sessions` у `target/vehiclerental.db`
- [X] T012 Створити модуль Guice `RentalPersistenceModule` у `src/main/java/RentalPersistenceModule.java`, що успадковує `AbstractModule`
- [X] T013 Налаштувати в `RentalPersistenceModule` прив'язку `TripSessionStorage` до `SQLiteTripSessionStorage` і надання JDBC `Connection`
- [X] T014 Створити AssistedInject-фабрику `RentalFactory` у `src/main/java/RentalFactory.java`
- [X] T015 Налаштувати в `RentalPersistenceModule` `FactoryModuleBuilder` для `RentalFactory`

**Checkpoint**: Фундамент готовий — усі story-фази можуть використовувати спільну БД і Guice-модуль.

---

## Phase 3: User Story 1 — Збереження даних сеансів (Priority: P1) MVP

**Goal**: Кожне завершення складової частини `TripSession` зберігати як окремий рядок у SQLite через інтерфейс і Constructor Injection.

**Independent Test**: Запустити успішний сценарій оренди, завершити один сеанс і перевірити не менше одного нового рядка у `target/vehiclerental.db` після повторного запуску.

- [X] T016 [P] [US1] Додати у конструктор `Rental` у `src/main/java/Rental.java` `@Assisted` параметри предметної області `rentalId`, `renter`, `vehicle` і конструкторний `final TripSessionStorage`
- [X] T017 [US1] Залишити створення частини композиції у конструкторі `Rental`: `this.tripSession = new TripSession("TS-" + rentalId)`
- [X] T018 [US1] Викликати `saveTripSession(tripSession)` у відповідному місці завершення `src/main/java/Rental.java`
- [X] T019 [US1] Додати метод предметної області збереження до `TripSessionStorage` у `src/main/java/TripSessionStorage.java`
- [X] T020 [US1] Реалізувати insert SQL і параметризоване збереження атрибутів у `src/main/java/SQLiteTripSessionStorage.java`
- [X] T021 [US1] Замінити всі створення `Rental` у `Renter.bookVehicle(...)` у `src/main/java/Renter.java` на виклик `RentalFactory.create(...)`
- [X] T022 [US1] Створити Injector у `src/main/java/RentalDemo.java` через `Guice.createInjector(new RentalPersistenceModule())`
- [X] T023 [US1] Отримати `RentalFactory` викликом `injector.getInstance(RentalFactory.class)` у `src/main/java/RentalDemo.java`
- [X] T024 [P] [US1] Передати готову фабрику в сценарії бронювання у `src/main/java/Renter.java` або в узгоджений entry-point потік, без Service Locator

**Checkpoint**: US1 MVP самостійно створює Rental через Guice, зберігає кожне завершення і залишає попередні записи.

---

## Phase 4: User Story 2 — Статична вебсторінка (Priority: P2)

**Goal**: Після сценаріїв прочитати записи SQLite і сформувати таблицю в `target/index.html`.

**Independent Test**: Виконати сценарії, відкрити `target/index.html` і узгодити кількість рядків із записами БД, включно з порожнім станом.

- [X] T025 [P] [US2] Реалізувати `readTripSessions()` у `src/main/java/SQLiteTripSessionStorage.java`
- [X] T026 [P] [US2] Створити `TripSessionHtmlGenerator` у `src/main/java/TripSessionHtmlGenerator.java`
- [X] T027 [US2] Додати до генератора таблицю з колонками sessionId, startLocation, endLocation і durationMinutes у `src/main/java/TripSessionHtmlGenerator.java`
- [X] T028 [US2] Додати у генератор створення порожнього стану без помилкового рядка у `src/main/java/TripSessionHtmlGenerator.java`
- [X] T029 [US2] Викликати генерацію `target/index.html` після завершення сценаріїв у `src/main/java/RentalDemo.java`

**Checkpoint**: US1 і US2 працюють разом, а локальна сторінка показує накопичені записи БД.

---

## Phase 5: User Story 3 — Maven-збирання і консольні сценарії (Priority: P3)

**Goal**: Зберегти наявні сценарії та українські повідомлення, забезпечивши відтворювану Maven-збірку й запуск.

**Independent Test**: Виконати Maven-команди з README на чистому каталозі і підтвердити консольний сценарій, БД і HTML-артефакт.

- [X] T030 [P] [US3] Перевірити незмінені сценарії UC1/UC2/UC3/UC4 і fallback-повідомлення в `src/main/java/RentalDemo.java`
- [X] T031 [P] [US3] Перевірити, що ніяких SQL-команд не має поза сервісами збереження в `src/main/java/`
- [X] T032 [US3] Виконати Maven clean/compile/run згідно з `specs/003-sqlite-guice-persistence/quickstart.md`
- [X] T033 [US3] Зафіксувати точні команди Maven і шлях до HTML у кореневому `README.md`

**Checkpoint**: Усі три user stories завершені, наявні сценарії збережені без змін.

---

## Phase 6: UML і Polish

**Purpose**: Завершити документацію Google Guice та перехресні вимоги.

- [X] T034 Оновити `docs/class.mmd`, додавши `RentalPersistenceModule`, прив'язку, Injector, `RentalFactory` і Constructor Injection
- [X] T035 Оновити `docs/sequence.mmd`, показавши створення Injector, модуль, фабрику, Rental, збереження і читання
- [X] T036 Перевірити у `docs/class.mmd`, що композиція `Rental *-- TripSession` залишена та не втрачена
- [X] T037 Перевірити, що наявні класи предметної області не залежать від конкретної реалізації SQLite у `src/main/java/`
- [X] T038 Запустити повний quickstart-прохід з `specs/003-sqlite-guice-persistence/quickstart.md`
- [X] T039 Перевірити консистентність root README, UML і `.specify/memory/constitution.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- Setup (Phase 1) завершується перед Foundation.
- Foundation (Phase 2) блокує усі user story.
- US1 (P1) — MVP і база для перевірки незалежного збереження.
- US2 (P2) залежить від сервісу читання, сформованого в US1/Foundation.
- US3 (P3) перевіряє існуючі сценарії та командний запуск після US1/US2.
- Polish завершується після всіх бажаних user stories.

### User Story Dependencies

- **US1 (P1)**: Немає залежності від US2/US3; потребує Foundation.
- **US2 (P2)**: Використовує контракти і записі з US1/Foundation.
- **US3 (P3)**: Перевіряє зібрану реалізацію US1/US2 і має залишати сценарії незмінними.

### Within Each User Story

- Контракт і тестові перевірки передбачені перед реалізацією конкретної user story.
- Інтерфейс і модель даних перед сервісом.
- Сервіс перед інтеграцією `Rental` і entry point.
- Збереження перед генерацією HTML.
- UML оновлюється після змін класів і послідовностей.

---

## Parallel Opportunities

- T002 і T006 можуть виконуватись паралельно після створення структури.
- T008 і T009 можуть бути паралельно реалізовані після існування Maven-проєкту.
- T016 і T024 можуть виконуватись паралельно для різних файлів у межах US1.
- T025, T026 і T027 можуть виконуватись паралельно у межах US2.
- T030 і T031 можуть виконуватись паралельно як незалежні перевірки US3.
- T034 і T035 можуть виконуватись паралельно в різних UML-файлах.

---

## Parallel Example: User Story 1

```text
- T016 [US1]: змінити конструктор Rental
- T024 [US1]: передати RentalFactory без Service Locator
```

---

## Parallel Example: User Story 2

```text
- T025 [US2]: реалізувати читання SQLite
- T026 [US2]: створити HTML-генератор
```

---

## Implementation Strategy

### MVP First (User Story 1)

1. Завершити Phase 1 Setup.
2. Завершити Phase 2 Foundation.
3. Завершити Phase 3 US1.
4. Перевірити один завершений сеанс у БД і повторний запуск.

### Incremental Delivery

1. Setup + Foundation → база готова.
2. US1 → MVP зі збереженням SQLite.
3. US2 → локальна HTML-таблиця.
4. US3 → відтворювана Maven-збірка і зміни UML/docs.
5. Polish → README і остаточна перевірка конституції.

### Parallel Team Strategy

1. Один учасник завершує Maven і SQLite-фундамент.
2. Паралельно один учасник реалізує US1, інший — тестовий контракт.
3. Після US1 два учасники можуть паралельно виконувати US2 і UML US3.

## Notes

- Завдання позначені `[P]` стосуються різних файлів і не залежать від незавершених завдань.
- Кожне завдання містить точну назву файлу або каталогу.
- Формат усіх завдань відповідає checkbox + Task ID + optional [P] + user-story label.

## Phase 7: Convergence

- [X] T040 Додати контрольовану обробку помилок читання/запису SQLite з українським консольним повідомленням і продовженням завершення сценарію, де це можливо, у `src/main/java/Rental.java`, `src/main/java/RentalDemo.java` та `src/main/java/TripSessionHtmlGenerator.java` відповідно до Edge Cases специфікації (partial)

---

## Phase 8: Convergence

- [ ] T041 Забезпечити контрольований fallback для помилки підключення або отримання TripSessionStorage у ініціалізації Guice та створенні Rental, щоб сценарії продовжувалися і виводили зрозуміле українське повідомлення (Edge Cases: помилка читання/запису; FR-004; FR-010) (partial)
- [ ] T042 Винести порожній стан вебтаблиці поза tbody або прибрати даний `<tr>` для порожньої БД, щоб порожня таблиця не містила помилкового рядка даних і кількість рядків HTML залишалася узгодженою з записами БД (US2/AC2; T028; SC-004) (partial)
