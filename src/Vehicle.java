public class Vehicle {
    private String vehicleId;
    private String type;
    private String status;
    private String location;

    public static final String STATUS_AVAILABLE = "Доступний";
    public static final String STATUS_BOOKED = "Заброньований";
    public static final String STATUS_CONFIRMED = "Підтверджений";
    public static final String STATUS_IN_RENTAL = "В оренді";
    public static final String STATUS_FINISHING = "Завершується";
    public static final String STATUS_INVOICED = "Рахунок сформовано";
    public static final String STATUS_FAULTY = "Несправний";
    public static final String STATUS_DECOMMISSIONED = "Виведений з обігу";

    public Vehicle(String vehicleId, String type, String location) {
        validateRequired(vehicleId, "Ідентифікатор транспорту");
        validateRequired(type, "Тип транспорту");
        validateRequired(location, "Локація транспорту");
        this.vehicleId = vehicleId;
        this.type = type;
        this.location = location;
        this.status = STATUS_AVAILABLE;
        System.out.println("Транспорт створено: " + type + " (ID: " + vehicleId + "), локація: " + location + ", стан: " + status + ".");
    }

    public boolean isAvailable() {
        boolean available = STATUS_AVAILABLE.equals(status);
        System.out.println("Перевірка доступності транспорту " + vehicleId + ": " + (available ? "доступний." : "недоступний (стан: " + status + ")."));
        return available;
    }

    public void unlock() {
        if (STATUS_CONFIRMED.equals(status)) {
            status = STATUS_IN_RENTAL;
            System.out.println("Транспорт " + vehicleId + " розблоковано. Стан: " + status + ".");
        } else {
            System.out.println("Помилка: неможливо розблокувати транспорт " + vehicleId + " зі стану '" + status + "'.");
            throw new IllegalStateException("Неприпустимий перехід стану для розблокування.");
        }
    }

    public String getLocation() {
        System.out.println("Поточна локація транспорту " + vehicleId + ": " + location + ".");
        return location;
    }

    public void book() {
        ensureStatus(STATUS_AVAILABLE, "бронювання");
        status = STATUS_BOOKED;
        System.out.println("Транспорт " + vehicleId + " заброньовано. Стан: " + status + ".");
    }

    public void confirm() {
        ensureStatus(STATUS_BOOKED, "підтвердження");
        status = STATUS_CONFIRMED;
        System.out.println("Бронювання транспорту " + vehicleId + " підтверджено. Стан: " + status + ".");
    }

    public void rejectBooking() {
        ensureStatus(STATUS_BOOKED, "відхилення бронювання");
        status = STATUS_AVAILABLE;
        System.out.println("Бронювання транспорту " + vehicleId + " відхилено. Стан: " + status + ".");
    }

    public void startRide() {
        ensureStatus(STATUS_IN_RENTAL, "початок поїздки");
        System.out.println("Поїздка на транспорті " + vehicleId + " активна. Стан: " + status + ".");
    }

    public void startFinishing() {
        ensureStatus(STATUS_IN_RENTAL, "завершення оренди");
        status = STATUS_FINISHING;
        System.out.println("Оренда транспорту " + vehicleId + " переходить у стан: " + status + ".");
    }

    public void markInvoiced() {
        ensureStatus(STATUS_FINISHING, "формування рахунку");
        status = STATUS_INVOICED;
        System.out.println("Рахунок для транспорту " + vehicleId + " сформовано. Стан: " + status + ".");
    }

    public void makeAvailableAfterInvoice() {
        ensureStatus(STATUS_INVOICED, "повернення в пул");
        status = STATUS_AVAILABLE;
        System.out.println("Транспорт " + vehicleId + " знову доступний. Стан: " + status + ".");
    }

    // Несправність можна зареєструвати лише з робочих станів (docs/state.mmd)
    public void markFaulty(String reason) {
        boolean allowed = STATUS_AVAILABLE.equals(status) || STATUS_BOOKED.equals(status)
                || STATUS_CONFIRMED.equals(status) || STATUS_IN_RENTAL.equals(status);
        if (!allowed) {
            System.out.println("Помилка: неможливо зареєструвати несправність транспорту " + vehicleId + " зі стану '" + status + "'.");
            throw new IllegalStateException("Неприпустимий перехід стану: реєстрація несправності.");
        }
        String safeReason = (reason == null || reason.trim().isEmpty()) ? "причину не вказано" : reason;
        status = STATUS_FAULTY;
        System.out.println("Транспорт " + vehicleId + " переведено у стан '" + status + "'. Причина: " + safeReason + ".");
    }

    public void decommission() {
        ensureStatus(STATUS_FAULTY, "виведення з обігу");
        status = STATUS_DECOMMISSIONED;
        System.out.println("Транспорт " + vehicleId + " виведено з обігу. Стан: " + status + ".");
    }

    private void ensureStatus(String expected, String action) {
        if (!expected.equals(status)) {
            System.out.println("Помилка: дія '" + action + "' неможлива для транспорту " + vehicleId + ". Поточний стан: " + status + ", очікуваний: " + expected + ".");
            throw new IllegalStateException("Неприпустимий перехід стану: " + action);
        }
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            String message = "Помилка: " + fieldName + " не може бути порожнім.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        validateRequired(status, "Статус транспорту");
        this.status = status;
    }

    public void setLocation(String location) {
        validateRequired(location, "Локація транспорту");
        this.location = location;
    }
}
