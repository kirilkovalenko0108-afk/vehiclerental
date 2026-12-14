# Модель даних: Імітаційний прототип сервісу оренди самокатів

**Дата**: 2026-12-14 | **Джерело**: specs/002-java-rental-prototype/spec.md, docs/class.mmd

## Сутності

### IVehicleStatus (interface)
- **Контракт**: getStatus(): String, setStatus(status): void
- **Призначення**: Уніфікований доступ до статусу учасників оренди.

### RentalParticipant (abstract, implements IVehicleStatus)
- **Поля**: id: String, 
ame: String, status: String
- **Конструктор**: RentalParticipant(id, name)
- **Методи**: contactInfo(): String
- **Валідація**: id і 
ame не 
ull/не порожні.
- **Підкласи**: Renter, Operator, Technician.

### Renter (extends RentalParticipant)
- **Поля**: paymentMethod: String (+ успадковані)
- **Конструктор**: Renter(id, name, paymentMethod)
- **Методи**: ookVehicle(vehicle): Rental, ookVehicle(vehicle, timeSlot): Rental (overload), endRental(rental): Invoice, contactInfo() override, getStatus()/setStatus(...) override
- **Правила**: бронювання дозволене лише для доступного транспорту.

### Operator (extends RentalParticipant)
- **Поля**: employeeId: String
- **Конструктор**: Operator(id, name, employeeId)
- **Методи**: confirmRental(rental), unlockVehicle(vehicle), getStatus()/setStatus(...) override
- **Правила**: підтверджує лише існуюче бронювання; розблокування — для підтвердженого сценарію.

### Technician (extends RentalParticipant)
- **Поля**: specialization: String
- **Конструктор**: Technician(id, name, specialization)
- **Методи**: egisterDefect(vehicle, description): DefectReport, decommissionVehicle(vehicle), getStatus()/setStatus(...) override
- **Правила**: description не порожній.

### Vehicle
- **Поля**: ehicleId: String, 	ype: String, status: String, location: String
- **Конструктор**: Vehicle(vehicleId, type, location) (початковий статус — доступний)
- **Методи**: isAvailable(): boolean, unlock(), getLocation(): String
- **Стани (state.mmd)**: Доступний → Заброньований → Підтверджений → В оренді → Завершується → Рахунок оформлений → Доступний; гілки: Несправний → Виведений з ладу.
- **Переходи (тригери)**: бронювання, підтвердження, скасування, розблокування, завершення, оформлення рахунку, повернення в пул, виявлення/реєстрація несправності, виведення з ладу.

### Rental
- **Поля**: entalId: String, enter: Renter, ehicle: Vehicle, 	ripSession: TripSession, state: String
- **Конструктор**: Rental(rentalId, renter, vehicle)
- **Методи**: confirm(), start(geolocationService: GeolocationService), inish(geolocationService: GeolocationService): Invoice, calculateTotal(): double (inal)
- **Правила**: calculateTotal() = 	ripSession.getDurationMinutes() * RATE_PER_MINUTE; сума узгоджена з Invoice.amount.

### TripSession
- **Поля**: sessionId: String, startLocation: String, endLocation: String, (внутр.) durationMinutes: int (фіксоване значення/константа сценарію, напр. 15)
- **Конструктор**: TripSession(sessionId)
- **Методи**: start(startLocation), inish(endLocation), getDurationMinutes(): int
- **Правила**: getDurationMinutes() повертає фіксовану тривалість; inish вимагає попереднього start.

### GeolocationService
- **Поля**: немає (stateless для прототипу)
- **Конструктор**: GeolocationService()
- **Методи**: locateVehicle(vehicleId): String, 	rackTrip(sessionId): void
- **Правила**: сервіс ін'єктується в Rental.start/finish (не створюється всередині домену).

### Invoice
- **Поля**: invoiceId: String, mount: double, issuedAt: String
- **Конструктор**: Invoice(invoiceId, amount)
- **Методи**: getAmount(): double
- **Правила**: mount = результат Rental.calculateTotal().

### DefectReport
- **Поля**: eportId: String, description: String, createdAt: String, severity: String
- **Конструктор**: DefectReport(reportId, vehicle, description) (severity задається за замовчуванням/правилом прототипу)
- **Методи**: getSeverity(): String
- **Зв'язок**: посилається на Vehicle.

## Зв'язки (class.mmd)
- Успадкування: RentalParticipant ← Renter/Operator/Technician.
- Реалізація: IVehicleStatus <|.. Renter/Operator/Technician.
- Композиція: Rental *-- TripSession.
- Асоціації: Rental --> Renter, Rental --> Vehicle, DefectReport --> Vehicle.
- Залежності: Rental ..> GeolocationService/Invoice; Renter ..> Vehicle/GeolocationService/Rental/Invoice; Operator ..> Rental/Vehicle; Technician ..> Vehicle/DefectReport.

## Інваріанти/валідація
- Заборонено порожні/
ull ідентифікатори та ключові рядки (id, 
ame, ehicleId, entalId, description).
- Недоступний транспорт не може бути заброньований; повторне бронювання того самого транспорту блокується.
- Завершення оренди можливе лише з активної поїздки; при відсутності геолокації — контрольований сценарій (рахунок не оформлюється/альтернативна гілка).
- Тривалість і сума детерміновані (фіксована тривалість * тариф).
