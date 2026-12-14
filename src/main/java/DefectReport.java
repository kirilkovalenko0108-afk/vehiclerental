public class DefectReport {
    private String reportId;
    private String description;
    private String createdAt;
    private String severity;
    private Vehicle vehicle;

    public DefectReport(String reportId, Vehicle vehicle, String description) {
        if (reportId == null || reportId.trim().isEmpty()) {
            String message = "Помилка: Ідентифікатор звіту не може бути порожнім.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
        if (vehicle == null) {
            String message = "Помилка: Транспорт для звіту про дефект не може бути порожнім.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
        if (description == null || description.trim().isEmpty()) {
            String message = "Помилка: Опис дефекту не може бути порожнім.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
        this.reportId = reportId;
        this.vehicle = vehicle;
        this.description = description;
        this.createdAt = "2026-12-14T12:30:00Z";
        this.severity = "середня";
        System.out.println("Звіт про дефект " + reportId + " створено для транспорту " + vehicle.getVehicleId() + ". Опис: " + description + ". Серйозність: " + severity + ".");
    }

    public String getSeverity() {
        return severity;
    }

    public String getReportId() {
        return reportId;
    }

    public String getDescription() {
        return description;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
