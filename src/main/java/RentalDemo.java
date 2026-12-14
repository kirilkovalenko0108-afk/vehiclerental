import com.google.inject.Guice;
import com.google.inject.Injector;

public class RentalDemo {

    public static void main(String[] args) {
        System.out.println("=== Демонстрація прототипу служби прокату транспорту ===");
        RentalFactory rentalFactory = null;
        TripSessionStorage storage = null;
        try {
            Injector injector = Guice.createInjector(new RentalPersistenceModule());
            rentalFactory = injector.getInstance(RentalFactory.class);
            storage = injector.getInstance(TripSessionStorage.class);
        } catch (RuntimeException exception) {
            System.out.println("Попередження: не вдалося ініціалізувати SQLite або отримати компоненти Guice. Сценарії бронювання продовжуються без збереження.");
        }
        TripSessionHtmlGenerator htmlGenerator = new TripSessionHtmlGenerator(storage);

        GeolocationService geoService = new GeolocationService();
        Renter renter = new Renter("U-001", "Іван Петренко", "Картка");
        Operator operator = new Operator("O-001", "Олена Коваль", "EMP-100");
        Technician technician = new Technician("T-001", "Андрій Мельник", "Електротранспорт");

        System.out.println();
        System.out.println("--- UC1/UC2/UC4: Успішний сценарій оренди ---");
        Vehicle scooter = new Vehicle("V-001", "Електросамокат", "Київ, площа Перемоги");
        Rental rental = renter.bookVehicle(scooter, "сьогодні 12:00-12:30", rentalFactory);
        if (rental != null) {
            operator.confirmRental(rental);
            operator.unlockVehicle(scooter);
            rental.start(geoService);

            System.out.println();
            System.out.println("--- UC4: Завершення оренди та отримання рахунку ---");
            // UC4: орендар завершує оренду, система формує рахунок
            Invoice invoice = renter.endRental(rental, geoService);
            System.out.println("Підсумок: оренда=" + rental.getRentalId() + ", транспорт=" + scooter.getVehicleId()
                    + ", сесія=" + rental.getTripSession().getSessionId()
                    + ", тривалість=" + rental.getTripSession().getDurationMinutes() + " хв"
                    + ", тариф=" + Rental.RATE_PER_MINUTE + " грн/хв"
                    + ", сума=" + invoice.getAmount() + " грн.");
        }

        System.out.println();
        System.out.println("--- Граничний випадок: дані геолокації відсутні при завершенні ---");
        // Імітація збою сервісу: перший запит (старт) успішний, другий (фініш) без даних
        GeolocationService unstableGeo = new GeolocationService() {
            private int locateCalls = 0;

            @Override
            public String locateVehicle(String vehicleId) {
                locateCalls++;
                if (locateCalls == 1) {
                    return super.locateVehicle(vehicleId);
                }
                System.out.println("Геолокація: дані локації для " + vehicleId + " відсутні.");
                return "невідомо";
            }
        };
        Vehicle scooter5 = new Vehicle("V-005", "Електросамокат", "Київ, Лук'янівка");
        Rental geoFailRental = renter.bookVehicle(scooter5, rentalFactory);
        if (geoFailRental != null) {
            operator.confirmRental(geoFailRental);
            operator.unlockVehicle(scooter5);
            geoFailRental.start(unstableGeo);
            Invoice fallbackInvoice = renter.endRental(geoFailRental, unstableGeo);
            System.out.println("Результат: рахунок " + fallbackInvoice.getInvoiceId() + " сформовано за наявними даними, програма працює далі.");
        }

        System.out.println();
        System.out.println("--- Граничний випадок: недоступний транспорт ---");
        Vehicle busyVehicle = new Vehicle("V-002", "Велосипед", "Київ, Поділ");
        busyVehicle.setStatus(Vehicle.STATUS_IN_RENTAL);
        Rental failedRental = renter.bookVehicle(busyVehicle, rentalFactory);
        if (failedRental == null) {
            System.out.println("Результат: бронювання не створено, система запропонувала інший транспорт.");
        }

        System.out.println();
        System.out.println("--- Граничний випадок: відхилення бронювання оператором ---");
        Vehicle scooter2 = new Vehicle("V-003", "Електросамокат", "Київ, Оболонь");
        Rental rejectedRental = renter.bookVehicle(scooter2, rentalFactory);
        if (rejectedRental != null) {
            System.out.println("Оператор перевіряє бронювання " + rejectedRental.getRentalId() + " і відхиляє його.");
            rejectedRental.reject();
            System.out.println("Стан транспорту після відхилення: " + scooter2.getStatus() + ".");
        }

        System.out.println();
        System.out.println("--- UC3: Дефект під час активної оренди та виведення з обігу ---");
        Vehicle scooter3 = new Vehicle("V-004", "Електросамокат", "Київ, Троєщина");
        Rental activeRental = renter.bookVehicle(scooter3, rentalFactory);
        if (activeRental != null) {
            operator.confirmRental(activeRental);
            operator.unlockVehicle(scooter3);
            activeRental.start(geoService);
            try {
                DefectReport report = technician.registerDefect(scooter3, "Проблема з гальмами");
                System.out.println("Дефект зафіксовано (звіт " + report.getReportId() + ", серйозність: " + report.getSeverity() + ").");
                Invoice defectInvoice = renter.endRental(activeRental, geoService);
                System.out.println("Оренду " + activeRental.getRentalId() + " завершено контрольовано після виявлення дефекту."
                        + " Стан оренди: " + activeRental.getState()
                        + ", стан транспорту: " + scooter3.getStatus()
                        + ", рахунок: " + defectInvoice.getInvoiceId()
                        + " на суму " + defectInvoice.getAmount() + " грн.");
            } catch (IllegalStateException e) {
                System.out.println("Контрольована ситуація: " + e.getMessage());
            }
            try {
                technician.decommissionVehicle(scooter3);
            } catch (IllegalStateException e) {
                System.out.println("Контрольована ситуація при виведенні з обігу: " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("--- Граничний випадок: навмисно некоректний аргумент ---");
        try {
            new Renter("U-002", "", "Готівка");
        } catch (IllegalArgumentException e) {
            System.out.println("Контрольоване завершення перевірки: некоректні дані відхилено (" + e.getMessage() + ")");
        }

        System.out.println();
        System.out.println("=== Демонстрацію завершено ===");
        try {
            htmlGenerator.generate();
            System.out.println("Збережені сеанси доступні у файлі: target/index.html");
        } catch (RuntimeException exception) {
            System.out.println("Попередження: не вдалося сформувати сторінку сеансів. Наявні сценарії завершено.");
        }
    }
}
