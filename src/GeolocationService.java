public class GeolocationService {

    public GeolocationService() {
    }

    public String locateVehicle(String vehicleId) {
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            System.out.println("Геолокація: помилка — ідентифікатор транспорту порожній.");
            return "невідомо";
        }
        String location = "Київ, вул. Хрещатик, 1 (" + vehicleId + ")";
        System.out.println("Геолокація: транспорт " + vehicleId + " знайдено. Локація: " + location + ".");
        return location;
    }

    public void trackTrip(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            System.out.println("Геолокація: помилка — ідентифікатор сесії порожній.");
            return;
        }
        System.out.println("Геолокація: відстеження поїздки " + sessionId + " активне.");
    }
}
