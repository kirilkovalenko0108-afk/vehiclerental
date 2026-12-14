public class Renter extends RentalParticipant implements IVehicleStatus {
    private String paymentMethod;

    public Renter(String id, String name, String paymentMethod) {
        super(id, name);
        validateRequired(paymentMethod, "Спосіб оплати");
        this.paymentMethod = paymentMethod;
        System.out.println("Орендар створений: " + contactInfo() + ", спосіб оплати: " + paymentMethod + ".");
    }

    public Rental bookVehicle(Vehicle vehicle, RentalFactory rentalFactory) {
        System.out.println("Орендар " + name + " намагається забронювати транспорт " + vehicle.getVehicleId() + " (без часових параметрів).");
        if (rentalFactory == null) {
            System.out.println("Попередження: фабрика Rental недоступна через помилку збереження даних. Бронювання пропущено.");
            return null;
        }
        if (!vehicle.isAvailable()) {
            System.out.println("Відмова: транспорт " + vehicle.getVehicleId() + " недоступний. Запропонуйте інший транспорт.");
            return null;
        }
        vehicle.book();
        Rental rental = rentalFactory.create("RNT-" + vehicle.getVehicleId() + "-001", this, vehicle);
        System.out.println("Бронювання створено: " + rental.getRentalId() + ".");
        return rental;
    }

    public Rental bookVehicle(Vehicle vehicle, String timeSlot, RentalFactory rentalFactory) {
        String slot = (timeSlot == null || timeSlot.trim().isEmpty()) ? "найближчий доступний слот" : timeSlot;
        System.out.println("Орендар " + name + " бронює транспорт " + vehicle.getVehicleId() + " на час: " + slot + ".");
        return bookVehicle(vehicle, rentalFactory);
    }

    // Сервіс геолокації передається параметром (залежність), а не зберігається в оренді
    public Invoice endRental(Rental rental, GeolocationService geolocationService) {
        if (rental == null) {
            System.out.println("Помилка: неможливо завершити порожню оренду.");
            throw new IllegalArgumentException("Оренда не може бути null.");
        }
        System.out.println("Орендар " + name + " ініціює завершення оренди " + rental.getRentalId() + ".");
        return rental.finish(geolocationService);
    }

    @Override
    public String contactInfo() {
        return "Орендар: " + name + " (ID: " + id + ", оплата: " + paymentMethod + ")";
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public void setStatus(String status) {
        validateRequired(status, "Статус орендаря");
        this.status = status;
        System.out.println("Статус орендаря " + name + " оновлено: " + status + ".");
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }
}
