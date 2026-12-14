# Implementation Plan: Збереження даних SQLite через Google Guice

**Branch**: `003-sqlite-guice-persistence` | **Date**: 2026-12-14 | **Spec**: [spec.md](spec.md)

## Summary

Перетворити консольний прототип на Maven-проєкт JDK 21 зі стандартною структурою
`src/main/java`, `src/test/java` та артефактами в `target`. Зберегти предметну модель
і українські сценарії. Реалізувати збереження композиції `Rental` — `TripSession`
через інтерфейс сервісу SQLite. Google Guice 7 створюватиме фабрику для `Rental`,
впроваджуючи сервіс у конструкторний `final`-параметр. Після сценаріїв програма
формуватиме `target/index.html` за даними з `target/vehiclerental.db`.

## Technical Context

**Language/Version**: Java 21 (JDK 21)

**Primary Dependencies**: Apache Maven 3.9.9; Google Guice 7.0.0;
`guice-assistedinject` 7.0.0; `sqlite-jdbc`

**Storage**: Локальний файл SQLite `target/vehiclerental.db`; без зовнішнього сервера

**Testing**: Maven Surefire та JUnit 5 для перевірки сервісу та HTML

**Target Platform**: Консольна Java-програма на Windows/Linux/macOS із локальним файлом

**Project Type**: Один навчальний Maven-проєкт із консольним entry point

**Performance Goals**: Наявні сценарії завершується під час локального запуску;
запис і генерація сторінки не потребують мережі чи сервера

**Constraints**: Maven-збірка з консолі; JDK 21; лише одна ін'єкційна залежність;
`Rental` створюється через Guice; SQL лише в сервісі збереження;
українські консольні повідомлення зберігаються

**Scale/Scope**: Один локальний файл БД і кілька сеансів поточного прототипу

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **I. Мінімальна складність**: PASS; SQLite, Guice та AssistedInject застосовуються
  лише для явно визначеної залежності та композиції.
- **II. Єдина відповідальність**: PASS; SQL і читання записів ізольовано в сервісі
  збереження; HTML — у окремому генераторі сторінки.
- **III. Реальні зовнішні дії**: PASS; SQLite реальний у файлі; решта інтеграцій
  залишаються консольною імітацією.
- **IV. Maven та CLI**: PASS; збірка й запуск виконуються Maven з консолі.
- **V. Google Guice та інверсія залежностей**: PASS; `Rental` залежить від інтерфейсу
  сервісу; конкретна реалізація і `Connection` прив'язуються в модулі.
- **IX. Розміщення SQL**: PASS; SQL відсутній поза сервісом збереження.

## Project Structure

### Documentation (this feature)

```text
specs/003-sqlite-guice-persistence/
├── spec.md
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
└── contracts/
    └── trip-session-service.md
```

### Source Code (repository root)

```text
src/main/java/
└── [наявні класи предметної області та класи SQLite/Guice/HTML]

src/test/java/
└── [тести сервісу збереження та генерації сторінки]

docs/
├── class.mmd
└── sequence.mmd

target/
├── vehiclerental.db
└── index.html
```

**Structure Decision**: Стандартна Maven-структура з один модулем і збереженням
наявних Java-класів предметної області. Для навчальної простоти пакети можна зберегти
без нового рівня архітектурних модулів.

## Post-Design Constitution Check

- **I–II**: PASS; окремі класи відповідають за предметну модель, SQL і HTML.
- **III**: PASS; SQLite є єдиною реальної зовнішньою інтеграцією.
- **IV**: PASS; JDK 21 і Maven 3.9.9 перевірені в консольному середовищі.
- **V**: PASS; AssistedInject не приховує ін'єкцію, а розділяє runtime-параметри від
  сервісної залежності.
- **IX**: PASS; контракт обмежує SQL реалізацію сервісу збереження.

Залишення оператора `new` у наявних доменних класах для класів предметної області не є
порушенням вимоги цієї задачі; усі нові об'єкти `Rental` мають створюватися Guice-фабрикою.

## Complexity Tracking

Порушень Конституції не виявлено. Таблиця винятків не потрібна.
