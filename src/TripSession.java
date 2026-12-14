public class TripSession {
    private String sessionId;
    private String startLocation;
    private String endLocation;
    private int durationMinutes;

    public static final int DEFAULT_DURATION_MINUTES = 15;

    public TripSession(String sessionId) {
        validateRequired(sessionId, "Ідентифікатор сесії");
        this.sessionId = sessionId;
        this.durationMinutes = DEFAULT_DURATION_MINUTES;
        System.out.println("Створено сесію поїздки " + sessionId + " (фіксована тривалість: " + durationMinutes + " хв).");
    }

    public void start(String startLocation) {
        String safeStart = (startLocation == null || startLocation.trim().isEmpty()) ? "невідомо" : startLocation;
        this.startLocation = safeStart;
        System.out.println("Поїздку " + sessionId + " розпочато. Початкова локація: " + safeStart + ".");
    }

    public void finish(String endLocation) {
        if (this.startLocation == null) {
            String message = "Помилка: неможливо завершити поїздку " + sessionId + " до її початку.";
            System.out.println(message);
            throw new IllegalStateException(message);
        }
        String safeEnd = (endLocation == null || endLocation.trim().isEmpty()) ? "невідомо" : endLocation;
        this.endLocation = safeEnd;
        System.out.println("Поїздку " + sessionId + " завершено. Кінцева локація: " + safeEnd + ".");
    }

    public int getDurationMinutes() {
        System.out.println("Тривалість поїздки " + sessionId + ": " + durationMinutes + " хв.");
        return durationMinutes;
    }

    private void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            String message = "Помилка: " + fieldName + " не може бути порожнім.";
            System.out.println(message);
            throw new IllegalArgumentException(message);
        }
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }
}
