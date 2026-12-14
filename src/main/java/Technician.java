public class Technician extends RentalParticipant implements IVehicleStatus {
    private String specialization;

    public Technician(String id, String name, String specialization) {
        super(id, name);
        validateRequired(specialization, "Спеціалізація");
        this.specialization = specialization;
        System.out.println("Техніка створено: " + name + " (ID: " + id + ", спеціалізація: " + specialization + ").");
    }

    public DefectReport registerDefect(Vehicle vehicle, String description) {
        if (vehicle == null) {
            System.out.println("Помилка: неможливо зареєструвати дефект для порожнього транспорту.");
            throw new IllegalArgumentException("Транспорт не може бути null.");
        }
        System.out.println("Технік " + name + " реєструє дефект для транспорту " + vehicle.getVehicleId() + ": " + description);
        DefectReport report = new DefectReport("DEF-" + vehicle.getVehicleId() + "-001", vehicle, description);
        vehicle.markFaulty(description);
        return report;
    }

    public void decommissionVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            System.out.println("Помилка: неможливо вивести з обігу порожній транспорт.");
            throw new IllegalArgumentException("Транспорт не може бути null.");
        }
        System.out.println("Технік " + name + " виводить транспорт " + vehicle.getVehicleId() + " з обігу.");
        vehicle.decommission();
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public void setStatus(String status) {
        validateRequired(status, "Статус техніка");
        this.status = status;
        System.out.println("Статус техніка " + name + " оновлено: " + status + ".");
    }

    public String getSpecialization() {
        return specialization;
    }
}
