public abstract class RentalParticipant {
    protected String id;
    protected String name;
    protected String status;

    public RentalParticipant(String id, String name) {
        validateRequired(id, "Ідентифікатор учасника");
        validateRequired(name, "Ім'я учасника");
        this.id = id;
        this.name = name;
        this.status = "активний";
    }

    public String contactInfo() {
        return "Учасник: " + name + " (ID: " + id + ")";
    }

    protected void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            String message = "Помилка: " + fieldName + " не може бути порожнім.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
