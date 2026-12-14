public class Operator extends RentalParticipant implements IVehicleStatus {
    private String employeeId;

    public Operator(String id, String name, String employeeId) {
        super(id, name);
        validateRequired(employeeId, "Ідентифікатор працівника");
        this.employeeId = employeeId;
        System.out.println("Оператора створено: " + name + " (ID: " + id + ", employeeId: " + employeeId + ").");
    }

    public void confirmRental(Rental rental) {
        if (rental == null) {
            System.out.println("Помилка: неможливо підтвердити порожню оренду.");
            throw new IllegalArgumentException("Оренда не може бути null.");
        }
        System.out.println("Оператор " + name + " підтверджує оренду " + rental.getRentalId() + ".");
        rental.confirm();
    }

    public void unlockVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            System.out.println("Помилка: неможливо розблокувати порожній транспорт.");
            throw new IllegalArgumentException("Транспорт не може бути null.");
        }
        System.out.println("Оператор " + name + " розблоковує транспорт " + vehicle.getVehicleId() + ".");
        vehicle.unlock();
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public void setStatus(String status) {
        validateRequired(status, "Статус оператора");
        this.status = status;
        System.out.println("Статус оператора " + name + " оновлено: " + status + ".");
    }

    public String getEmployeeId() {
        return employeeId;
    }
}
