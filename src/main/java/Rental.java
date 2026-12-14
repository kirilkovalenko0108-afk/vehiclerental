import com.google.inject.assistedinject.Assisted;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

public class Rental {
    private String rentalId;
    private Renter renter;
    private Vehicle vehicle;
    private TripSession tripSession;
    private String state;
    private final TripSessionStorage tripSessionStorage;
    private final List<TripSessionRecord> tripSessions;

    public static final double RATE_PER_MINUTE = 2.0;

    @Inject
    public Rental(@Assisted String rentalId,
                  @Assisted Renter renter,
                  @Assisted Vehicle vehicle,
                  TripSessionStorage tripSessionStorage) {
        validateRequired(rentalId, "Ідентифікатор оренди");
        if (renter == null) {
            throwInvalid("Орендар не може бути порожнім.");
        }
        if (vehicle == null) {
            throwInvalid("Транспорт не може бути порожнім.");
        }
        if (tripSessionStorage == null) {
            throwInvalid("Сервіс збереження сеансів не може бути порожнім.");
        }
        this.rentalId = rentalId;
        this.renter = renter;
        this.vehicle = vehicle;
        this.tripSessionStorage = tripSessionStorage;
        this.tripSessions = new ArrayList<>();
        synchronizeTripSessions();
        this.state = "створено";
        this.tripSession = new TripSession("TS-" + rentalId);
        System.out.println("Оренду створено: " + rentalId + " для орендаря " + renter.getName() + " і транспорту " + vehicle.getVehicleId() + ". Стан: " + state + ".");
    }

    public void confirm() {
        vehicle.confirm();
        this.state = "підтверджено";
        System.out.println("Оренду " + rentalId + " підтверджено. Стан: " + state + ".");
    }

    public void start(GeolocationService geolocationService) {
        if (geolocationService == null) {
            throwInvalid("Сервіс геолокації не може бути порожнім.");
        }
        System.out.println("Початок поїздки для оренди " + rentalId + "...");
        String startLocation = geolocationService.locateVehicle(vehicle.getVehicleId());
        if (startLocation == null || startLocation.trim().isEmpty() || "невідомо".equals(startLocation)) {
            System.out.println("Попередження: геолокація недоступна, використано запасну локацію 'невідомо'.");
            startLocation = "невідомо";
        }
        vehicle.startRide();
        tripSession.start(startLocation);
        geolocationService.trackTrip(tripSession.getSessionId());
        this.state = "активна";
        System.out.println("Оренда " + rentalId + " активна. Стан: " + state + ".");
    }

    public Invoice finish(GeolocationService geolocationService) {
        if (geolocationService == null) {
            throwInvalid("Сервіс геолокації не може бути порожнім.");
        }
        System.out.println("Завершення оренди " + rentalId + "...");
        boolean faulty = Vehicle.STATUS_FAULTY.equals(vehicle.getStatus());
        if (faulty) {
            System.out.println("Контрольоване завершення: транспорт " + vehicle.getVehicleId()
                    + " у стані '" + Vehicle.STATUS_FAULTY + "', оренда закривається без повернення в доступний пул.");
            this.state = "завершується (несправність)";
        } else {
            vehicle.startFinishing();
            this.state = "завершується";
        }

        String endLocation = geolocationService.locateVehicle(vehicle.getVehicleId());
        if (endLocation == null || endLocation.trim().isEmpty()) {
            System.out.println("Попередження: дані геолокації відсутні. Використано запасну локацію 'невідомо'.");
            endLocation = "невідомо";
        }
        if ("невідомо".equals(endLocation)) {
            System.out.println("Геолокація недоступна при завершенні: буде використано запасну локацію 'невідомо', рахунок формується за наявними даними.");
        }

        tripSession.finish(endLocation);
        try {
            tripSessionStorage.saveTripSession(tripSession);
        } catch (RuntimeException exception) {
            System.out.println("Попередження: не вдалося записати сеанс у SQLite. Завершення оренди продовжується.");
        }
        double amount = calculateTotal();
        Invoice invoice = new Invoice("INV-" + rentalId, amount);
        if (faulty) {
            this.state = "завершено через несправність";
            System.out.println("Оренду " + rentalId + " завершено контрольовано через несправність. Рахунок сформовано за наявними даними.");
        } else {
            vehicle.markInvoiced();
            vehicle.makeAvailableAfterInvoice();
            this.state = "рахунок сформовано";
            System.out.println("Оренду " + rentalId + " завершено. Стан: " + state + ".");
        }
        return invoice;
    }

    public final double calculateTotal() {
        int minutes = tripSession.getDurationMinutes();
        double total = minutes * RATE_PER_MINUTE;
        System.out.println("Розрахунок вартості оренди " + rentalId + ": " + minutes + " хв * " + RATE_PER_MINUTE + " грн/хв = " + total + " грн.");
        return total;
    }

    public List<TripSessionRecord> readTripSessions() {
        synchronizeTripSessions();
        return List.copyOf(tripSessions);
    }

    private void synchronizeTripSessions() {
        List<TripSessionRecord> storedSessions = tripSessionStorage.readTripSessions();
        tripSessions.clear();
        tripSessions.addAll(storedSessions);
    }

    // Правила предметної області для даних сеансу: sessionId обов'язковий,
    // тривалість - ціле число, більше за нуль
    private OperationResult validateSession(TripSession session) {
        if (session == null) {
            return OperationResult.invalid("Дані сеансу є обов'язковими.");
        }
        if (session.getSessionId() == null || session.getSessionId().trim().isEmpty()) {
            return OperationResult.invalid("Ідентифікатор сеансу є обов'язковим.");
        }
        if (session.durationValue() <= 0) {
            return OperationResult.invalid("Тривалість поїздки має бути цілим числом, більшим за нуль.");
        }
        return null;
    }

    public OperationResult addTripSession(TripSession session) {
        OperationResult invalid = validateSession(session);
        if (invalid != null) {
            return invalid;
        }
        try {
            synchronizeTripSessions();
            if (tripSessions.stream()
                    .anyMatch(existing -> existing.sessionId().equals(session.getSessionId()))) {
                return OperationResult.invalid("Сеанс з ідентифікатором \"" + session.getSessionId() + "\" уже існує.");
            }
            if (!tripSessionStorage.saveTripSession(session)) {
                return OperationResult.invalid("Сеанс з ідентифікатором \"" + session.getSessionId() + "\" уже існує.");
            }
            synchronizeTripSessions();
            return OperationResult.success("Сеанс успішно додано.");
        } catch (IllegalStateException exception) {
            return OperationResult.storageError("Не вдалося додати сеанс: " + exception.getMessage());
        }
    }

    public OperationResult updateTripSession(String sessionId, TripSession session) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return OperationResult.invalid("Ідентифікатор сеансу є обов'язковим.");
        }
        if (session != null && session.getSessionId() != null && !session.getSessionId().trim().isEmpty()
                && !sessionId.equals(session.getSessionId())) {
            return OperationResult.conflict("Ідентифікатор сеансу змінювати заборонено.");
        }
        OperationResult invalid = validateSession(session);
        if (invalid != null) {
            return invalid;
        }
        try {
            synchronizeTripSessions();
            if (tripSessions.stream().noneMatch(existing -> existing.sessionId().equals(sessionId))) {
                return OperationResult.notFound("Сеанс не знайдено.");
            }
            if (!tripSessionStorage.updateTripSession(sessionId, session)) {
                return OperationResult.conflict("Не вдалося виправити сеанс через конфлікт ідентифікаторів.");
            }
            synchronizeTripSessions();
            return OperationResult.success("Сеанс успішно виправлено.");
        } catch (IllegalStateException exception) {
            return OperationResult.storageError("Не вдалося виправити сеанс: " + exception.getMessage());
        }
    }

    public OperationResult deleteTripSession(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return OperationResult.invalid("Ідентифікатор сеансу є обов'язковим.");
        }
        try {
            synchronizeTripSessions();
            if (tripSessions.stream()
                    .noneMatch(existing -> existing.sessionId().equals(sessionId))) {
                return OperationResult.notFound("Сеанс не знайдено.");
            }
            if (!tripSessionStorage.deleteTripSession(sessionId)) {
                return OperationResult.notFound("Сеанс не знайдено.");
            }
            synchronizeTripSessions();
            return OperationResult.success("Сеанс успішно видалено.");
        } catch (IllegalStateException exception) {
            return OperationResult.storageError("Не вдалося видалити сеанс: " + exception.getMessage());
        }
    }

    public void reject() {
        vehicle.rejectBooking();
        this.state = "відхилено";
        System.out.println("Оренду " + rentalId + " відхилено оператором. Стан: " + state + ".");
    }

    public String getRentalId() {
        return rentalId;
    }

    public String getState() {
        return state;
    }

    public TripSession getTripSession() {
        return tripSession;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Renter getRenter() {
        return renter;
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throwInvalid(fieldName + " не може бути порожнім.");
        }
    }

    private void throwInvalid(String message) {
        String full = "Помилка: " + message;
        System.out.println(full);
        throw new IllegalArgumentException(full);
    }
}
