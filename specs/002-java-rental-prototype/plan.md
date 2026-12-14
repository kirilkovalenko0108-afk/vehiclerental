# Implementation Plan: Імітаційний прототип сервісу оренди самокатів (Java)

**Branch**: 002-java-rental-prototype | **Date**: 2026-12-14 | **Spec**: specs/002-java-rental-prototype/spec.md
**Input**: Feature specification from specs/002-java-rental-prototype/spec.md

## Summary

Реалізувати консольний Java-прототип (без БД/GUI/мережі/фреймворків), який відтворює предметну область з docs/class.mmd та демонструє сценарії UC1→UC2→UC4 і альтернативну гілку UC3 згідно docs/sequence.mmd і docs/state.mmd. Технічний підхід: один проєкт на стандартному JDK, доменні класи 1:1 до UML/CRC, координація сценарію в RentalDemo (main), детермінований розрахунок (фіксована тривалість * тариф), DI сервісу геолокації через параметри методів, уся спостережувана поведінка — українськими повідомленнями в консолі (деталі: specs/002-java-rental-prototype/research.md).

## Technical Context

**Language/Version**: Java 17 (LTS), сумісно зі стандартним JDK 11+  
**Primary Dependencies**: Немає (лише стандартна бібліотека JDK)  
**Storage**: N/A (in-memory об'єкти під час одного запуску)  
**Testing**: Ручна валідація CLI (javac + java RentalDemo) за specs/002-java-rental-prototype/quickstart.md; автоматизовані тести не додаються (фреймворк відсутній)  
**Target Platform**: Консоль/CLI на будь-якій ОС з встановленим JDK  
**Project Type**: single console Java project  
**Performance Goals**: N/A (детермінований демо-сценарій, один процес)  
**Constraints**: Без IDE-залежностей/скриптів збірки/зовнішніх бібліотек; DI лише через конструктор/параметри; українські імена/повідомлення; без секретів; відтворюваний вивід  
**Scale/Scope**: 11 доменних типів з UML + RentalDemo; 1 основний сценарій + 1 альтернативна гілка; артефакти в src/, docs/, README.md

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [x] **I. Принцип найменшої складності** — лише доменні класи для UC1-UC4, без БД/GUI/мережі/зайвих шарів.
- [x] **II. SRP** — окремі ролі: Renter/Operator/Technician/Vehicle/Rental/TripSession/GeolocationService/Invoice/DefectReport; RentalDemo лише координує демо.
- [x] **III. Консольна спостережуваність** — кожен ключовий крок друкує стан/дію/результат українською.
- [x] **IV. Лише стандартний JDK** — компіляція/запуск javac/java, без Maven/Gradle/IDE-файлів.
- [x] **V. DI через конструктор/параметри** — GeolocationService передається як явний параметр Rental.start/finish (задокументований виняток до Принципу V; див. Complexity Tracking); без сінглтонів/локаторів.
- [x] **VI. Українські імена/тексти** — доменні назви за UML, повідомлення/коментарі (за потреби) українською.
- [x] **VII. Узгодження з UML** — модель 1:1 з docs/class.mmd, поведінка з docs/sequence.mmd, стани з docs/state.mmd, CRC узгоджений.
- [x] **VIII. Єдина мова специфікації** — plan/spec/README/повідомлення українською.

**Gate result (Phase 0): PASS** — порушень немає.  
**Post-design re-check (Phase 1): PASS** — data-model/contracts/quickstart не вводять нових залежностей, шарів чи розбіжностей з UML.

## Project Structure

### Documentation (this feature)

`	ext
specs/002-java-rental-prototype/
├── plan.md              # Цей файл
├── research.md          # Phase 0: рішення та обґрунтування
├── data-model.md        # Phase 1: сутності, поля, зв'язки, інваріанти
├── quickstart.md        # Phase 1: кроки компіляції/запуску/валідації
├── contracts/
│   └── cli-demo-contract.md  # Phase 1: контракт консольного сценарію/виводу
└── tasks.md             # Phase 2 (/speckit.tasks) — не створюється тут
`

### Source Code (repository root)

`	ext
src/
├── IVehicleStatus.java
├── RentalParticipant.java
├── Renter.java
├── Operator.java
├── Technician.java
├── Vehicle.java
├── Rental.java
├── TripSession.java
├── GeolocationService.java
├── Invoice.java
├── DefectReport.java
└── RentalDemo.java          # main(): координує демо UC1->UC2->UC4 та UC3

docs/
├── class.mmd
├── sequence.mmd
├── state.mmd
├── usecase.puml
└── crc.xlsx

README.md                    # інструкції збірки/запуску (стандартний JDK)
out/                         # локальний каталог компіляції (не комітити)
`

**Structure Decision**: Один консольний Java-проєкт у src/ без пакетного ускладнення понад необхідне; RentalDemo відокремлений як точка входу/координатор сценарію. Документація домену залишається в docs/, артефакти планування — у specs/002-java-rental-prototype/.

## Development Plan

### Phase 0 — Research (completed)
- Підтверджено технічні рішення (JDK, структура, DI, детермінований розрахунок, обробка помилок, формат виводу).
- Артефакт: specs/002-java-rental-prototype/research.md.

### Phase 1 — Design (completed)
- Зафіксовано модель даних/станів/інваріанти: specs/002-java-rental-prototype/data-model.md.
- Зафіксовано контракт консольного демо: specs/002-java-rental-prototype/contracts/cli-demo-contract.md.
- Підготовлено quickstart для відтворюваної перевірки: specs/002-java-rental-prototype/quickstart.md.

### Phase 2 — Implementation (next, /speckit.tasks)
1. **Каркас домену**: створити IVehicleStatus, RentalParticipant та підкласи з точними сигнатурами/полями з docs/class.mmd.
2. **Транспорт і стани**: реалізувати Vehicle (доступність, unlock, location) з переходами, сумісними з docs/state.mmd.
3. **Оренда та поїздка**: реалізувати Rental (confirm/start/finish/calculateTotal final) + TripSession (фіксована тривалість) + GeolocationService.
4. **Фінансові/сервісні об'єкти**: реалізувати Invoice, DefectReport.
5. **Валідація та помилки**: додати контрольовані перевірки (null/порожні, недоступний транспорт, невалідний стан) з українськими повідомленнями.
6. **Демо-сценарій**: реалізувати RentalDemo.main для UC1→UC2→UC4 та гілки UC3 (недоступність/альтернатива, дефект/виведення з ладу) з покроковим виводом.
7. **Документація запуску**: додати README.md з командами javac/java (PowerShell) і очікуваним результатом.

### Phase 3 — Verification
- Скомпілювати всі src/*.java у out/.
- Запустити java -cp out RentalDemo і звірити вивід з contracts/cli-demo-contract.md та quickstart.
- Перевірити відповідність UML/CRC (імена, сигнатури, зв'язки, стани) і принципам конституції.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| **V. DI лише через конструктори/setter-методи** — `GeolocationService` передається параметром у `Rental.start(geolocationService)` / `Rental.finish(geolocationService)` | Сервіс геолокації є транзитною зовнішньою залежністю на час виклику; `docs/class.mmd` вимагає саме залежність `Rental ..> GeolocationService`, а не асоціацію чи збережене поле. Передача параметром зберігає явність залежності, унеможливлює прихований стан і не створює зайвої асоціації. | Зберігання `GeolocationService` у полі `Rental` через конструктор/setter перетворило б залежність на асоціацію, суперечило б `docs/class.mmd`/`sequence.mmd` і додало б об'єкту зайву відповідальність; створення сервісу всередині домену порушило б DI та SRP. |
