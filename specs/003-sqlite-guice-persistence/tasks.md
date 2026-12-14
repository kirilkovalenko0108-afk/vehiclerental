# Tasks: Збереження даних SQLite через Google Guice

**Input**: Design documents from `specs/003-sqlite-guice-persistence/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: Tasks include JUnit 5 and Surefire checks because plan.md defines testing and quickstart.md defines validation.

## Phase 1: Setup (Project Infrastructure)

**Purpose**: Перетворити поточний проєкт на Maven-проєкт без втрати класів предметної області.

- [ ] T001 Створити стандартну Maven-структуру `src/main/java/`, `src/test/java/` і `target/` у корені проєкту
- [ ] T002 Перемістити наявні Java-класи з `src/*.java` у `src/main/java/` з головним класом `RentalDemo.java`
- [ ] T003 Створити root `pom.xml` з координатами артефакту `vehiclerental`, JDK 21, Google Guice 7 і sqlite-jdbc
- [ ] T004 Додати у `pom.xml` залежність `guice-assistedinject`, JUnit Jupiter і Maven Surefire
- [ ] T005 Налаштувати exec entry point Maven для запуску класу `RentalDemo` у `pom.xml`
- [ ] T006 Оновити README.md у корені описом Maven-збірки, запуску і шляхів `target/vehiclerental.db`, `target/index.html`

---

## Phase 2: Foundational (Blocking Infrastructure)

**Purpose**: Створити спільну основу SQLite, контракт сервісу і конфігурацію Guice для всіх user stories.

**⚠️ CRITICAL**: Жодна user story не починається до завершення цієї фази.

- [ ] T007 Створити інтерфейс предметної області `TripSessionStorage` у `src/main/java/TripSessionStorage.java`
- [ ] T008 Створити клас запису читання `TripSessionRecord` у `src/main/java/TripSessionRecord.java`
- [ ] T009 Створити реалізацію `SQLiteTripSessionStorage` у `src/main/java/SQLiteTripSessionStorage.java` і перенести всі SQL-команди лише сюди
- [ ] T010 Додати в `SQLiteTripSessionStorage` створення таблиці `trip_sessions` у `target/vehiclerental.db`
- [ ] T011 Створити модуль Guice `RentalPersistenceModule` у `src/main/java/RentalPersistenceModule.java`, що успадковує `AbstractModule`
- [ ] T012 Налаштувати в `RentalPersistenceModule` прив'язку `TripSessionStorage` до `SQLiteTripSessionStorage` і надання JDBC `Connection`
- [ ] T013 Створити AssistedInject-фабрику `RentalFactory` у `src/main/java/RentalFactory.java`
- [ ] T014 Налаштувати в `RentalPersistenceModule` `FactoryModuleBuilder` для `RentalFactory`
- [ ] T015 Додати тестову перевірку контракту сервісу у `src/test/java/TripSessionStorageContractTest.java`
- [ ] T016 Додати тест на створення та повторне використання SQLite-файлу у `src/test/java/SQLiteTripSessionStorageTest.java`

**Checkpoint**: Фундамент готовий — усі story-фази можуть використовувати спільну БД і Guice-модуль.

---

## Phase 3: User Story 1 — Збереження даних сеансів (Priority: P1) MVP

**Goal**: Кожне завершення складової частини `TripSession` зберігати як окремий рядок у SQLite через інтерфейс і Constructor Injection.

**Independent Test**: Запустити успішний сценарій оренди, завершити один сеанс і перевірити не менше одного нового рядка у `target/vehiclerental.db` після повторного запуску.

- [ ] T017 [P] [US1] Додати у конструктор `Rental` у `src/main/java/Rental.java` позначені `@Assisted` параметри `rentalId`, `renter`, `vehicle` і `final TripSessionStorage`
- [ ] T018 [US1] Видалити оператор `new TripSession(...)` з конструктора `Rental` і зберегти композицію через створений у `Rental` об'єкт сеансу
- [ ] T019 [US1] Викликати `saveTripSession(tripSession)` у відповідному місці завершення `src/main/java/Rental.java`
- [ ] T020 [US1] Додати методи предметної області збереження та читання до `TripSessionStorage` у `src/main/java/TripSessionStorage.java`
- [ ] T021 [US1] Реалізувати insert SQL і параметризоване збереження атрибутів у `src/main/java/SQLiteTripSessionStorage.java`
- [ ] T022 [US1] Замінити всі створення `Rental` у `Renter.bookVehicle(...)` у `src/main/java/Renter.java` на виклик `RentalFactory.create(...)`
- [ ] T023 [US1] Створити Injector у `src/main/java/RentalDemo.java` через `Guice.createInjector(new RentalPersistenceModule())`
- [ ] T024 [US1] Отримати `RentalFactory` викликом `injector.getInstance(RentalFactory.class)` у `src/main/java/RentalDemo.java`
- [ ] T025 [P] [US1] Передати готову фабрику в сценарії бронювання у `src/main/java/Renter.java` або в узгоджений entry-point потік, без Service Locator
- [ ] T026 [P] [US1] Додати інтеграційну перевірку збереження сеансу у `src/test/java/TripSessionPersistenceIntegrationTest.java`

**Checkpoint**: US1 MVP самостійно створює Rental через Guice, зберігає кожне завершення і залишає попередні записи.

---

## Phase 4: User Story 2 — Статична вебсторінка (Priority: P2)

**Goal**: Після сценаріїв прочитати записи SQLite і сформувати таблицю в `target/index.html`.

**Independent Test**: Виконати сценарії, відкрити `target/index.html` і узгодити кількість рядків із записами БД, включно з порожнім станом.

- [ ] T027 [P] [US2] Реалізувати `readTripSessions()` у `src/main/java/SQLiteTripSessionStorage.java`
- [ ] T028 [P] [US2] Створити `TripSessionHtmlGenerator` у `src/main/java/TripSessionHtmlGenerator.java`
- [ ] T029 [US2] Додати до генератора таблицю з колонками sessionId, startLocation, endLocation і durationMinutes у `src/main/java/TripSessionHtmlGenerator.java`
- [ ] T030 [US2] Додати у генератор створення порожнього стану без помилкового рядка у `src/main/java/TripSessionHtmlGenerator.java`
- [ ] T031 [US2] Викликати генерацію `target/index.html` після завершення сценаріїв у `src/main/java/RentalDemo.java`
- [ ] T032 [P] [US2] Додати перевірку читання і HTML-проходу у `src/test/java/TripSessionHtmlGeneratorTest.java`

**Checkpoint**: US1 і US2 працюють разом, а локальна сторінка показує накопичені записи БД.

---

## Phase 5: User Story 3 — Maven-збирання і консольні сценарії (Priority: P3)

**Goal**: Зберегти наявні сценарії та українські повідомлення, забезпечивши відтворювану Maven-збірку й запуск.

**Independent Test**: Виконати Maven-команди з README на чистому каталозі і підтвердити консольний сценарій, БД і HTML-артефакт.

- [ ] T033 [P] [US3] Перевірити незмінені сценарії UC1/UC2/UC3/UC4 і fallback-повідомлення в `src/main/java/RentalDemo.java`
- [ ] T034 [P] [US3] Перевірити, що ніяких SQL-команд не має поза сервісами збереження в `src/main/java/`
- [ ] T035 [US3] Виконати Maven clean/compile/test/run згідно з `specs/003-sqlite-guice-persistence/quickstart.md`
- [ ] T036 [US3] Зафіксувати точні команди Maven і шлях до HTML у кореневому `README.md`

**Checkpoint**: Усі три user stories завершені, наявні сценарії збережені без змін.

---

## Phase 6: UML і Polish

**Purpose**: Завершити документацію Google Guice та перехресні вимоги.

- [ ] T037 Оновити `docs/class.mmd`, додавши `RentalPersistenceModule`, прив'язку, Injector, `RentalFactory` і Constructor Injection
- [ ] T038 Оновити `docs/sequence.mmd`, показавши створення Injector, модуль, фабрику, Rental, збереження і читання
- [ ] T039 Перевірити у `docs/class.mmd`, що композиція `Rental *-- TripSession` залишена та не втрачена
- [ ] T040 Додати у `pom.xml` налаштування Maven Surefire/JUnit для повторюваних перевірок
- [ ] T041 Перевірити, що наявні класи предметної області не залежать від конкретної реалізації SQLite у `src/main/java/`
- [ ] T042 Запустити повний quickstart-прохід з `specs/003-sqlite-guice-persistence/quickstart.md`
- [ ] T043 Перевірити консистентність root README, UML і `.specify/memory/constitution.md`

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
- T007, T008 і T015 можуть бути паралельно реалізовані після існування Maven-проєкту.
- T017, T025 і T026 можуть виконуватись паралельно для різних файлів у межах US1.
- T027, T028 і T032 можуть виконуватись паралельно у межах US2.
- T033 і T034 можуть виконуватись паралельно як незалежні перевірки US3.
- T037 і T038 можуть виконуватись паралельно в різних UML-файлах.

---

## Parallel Example: User Story 1

```text
- T017 [US1]: змінити конструктор Rental
- T025 [US1]: передати RentalFactory без Service Locator
- T026 [US1]: створити інтеграційну перевірку БД
```

---

## Parallel Example: User Story 2

```text
- T027 [US2]: реалізувати читання SQLite
- T028 [US2]: створити HTML-генератор
- T032 [US2]: створити перевірку генератора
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
