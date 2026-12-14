# Quickstart: Генерація та перевірка UML-артефактів (001-uml-domain-spec)

**Мета**: підготувати і перевірити 5 артефактів предметної області без реалізації коду.

## Передумови

- Є специфікація: `specs/001-uml-domain-spec/spec.md`
- Є план: `specs/001-uml-domain-spec/plan.md`
- Є дослідження та контракт:
  - `specs/001-uml-domain-spec/research.md`
  - `specs/001-uml-domain-spec/contracts/uml-artifacts-contract.md`

## Порядок генерації (рекомендований)

1. **Сформувати єдиний словник назв** (актори, класи, стани, операції) на основі `data-model.md`.
2. **Згенерувати `docs/usecase.puml`** (PlantUML): актори + 4 обов'язкові сценарії + >=3 бізнес-операції.
3. **Згенерувати `docs/class.mmd`** (Mermaid): класи/інтерфейс/абстрактний клас, конструктори, final/override/overload, обов'язкові зв'язки.
4. **Згенерувати `docs/sequence.mmd`** (Mermaid): наскрізний сценарій з об'єктами класів із `class.mmd`.
5. **Згенерувати `docs/state.mmd`** (Mermaid): стани системи загалом, переходи для 4 сценаріїв, початковий/кінцевий стани.
6. **Сформувати `docs/crc.xlsx`**: CRC-картки для всіх класів (заголовок = назва класу, колонки `обов'язки класу` / `з ким співпрацює`).
7. **Виконати крос-перевірку узгодженості** за контрактом і чеклістом специфікації.

## Команди перевірки (PowerShell)

```powershell
# 1) Перевірка наявності артефактів
Get-ChildItem docs -File | Select-Object Name

# 2) Швидка перевірка ключових назв у текстових UML-файлах
Select-String -Path docs\usecase.puml -Pattern "Орендар","Оператор","Технік"
Select-String -Path docs\class.mmd -Pattern "RentalParticipant","IVehicleStatus","GeolocationService","TripSession","<<final>>","<<override>>","<<overload>>"
Select-String -Path docs\sequence.mmd -Pattern "Renter","Operator","Rental","TripSession","GeolocationService","Invoice"
Select-String -Path docs\state.mmd -Pattern "\[\*\]","Заброньований","В оренді","Несправний","Рахунок"

# 3) Перевірка наявності CRC-файлу
Test-Path docs\crc.xlsx
```

## Ручна валідація (обов'язково)

- Звірити `docs/usecase.puml` з FR-007..FR-010.
- Звірити `docs/class.mmd` з FR-011..FR-020 (включно з 4 обов'язковими зв'язками).
- Звірити `docs/sequence.mmd` з FR-021 (учасники = об'єкти класів).
- Звірити `docs/state.mmd` з FR-022..FR-023 (початковий/кінцевий стани + всі бізнес-операції).
- Звірити `docs/crc.xlsx` з FR-024..FR-027 (структура таблиці та покриття всіх класів).
- Виконати крос-перевірку назв/операцій між усіма файлами (FR-028, SC-004).

## Очікуваний результат

- Усі 5 артефактів присутні у `docs/`.
- Артефакти узгоджені між собою і відповідають специфікації.
- Зафіксовано відсутність критичних пропусків перед переходом до `/speckit.tasks`.
