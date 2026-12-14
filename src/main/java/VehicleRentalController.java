import java.util.List;

// Контролер MVC: отримує значення із запиту, створює з них TripSession, викликає модель
// і передає її результат вигляду. Не містить SQL, правил предметної області,
// HTTP-кодів і не залежить від вебфреймворку.
public class VehicleRentalController {
    private final Rental rental;
    private final VehicleRentalWebView view;

    public VehicleRentalController(Rental rental, VehicleRentalWebView view) {
        this.rental = rental;
        this.view = view;
    }

    public WebResponse readSessions() {
        try {
            List<TripSessionRecord> sessions = rental.readTripSessions();
            return view.sessions(sessions);
        } catch (IllegalStateException exception) {
            return view.readFailed(exception.getMessage());
        }
    }

    public WebResponse addSession(String sessionId, String startLocation, String endLocation, Integer durationMinutes) {
        TripSession session = new TripSession(sessionId, startLocation, endLocation, durationOrZero(durationMinutes));
        return view.added(rental.addTripSession(session));
    }

    public WebResponse updateSession(String pathId, String sessionId, String startLocation, String endLocation,
                                     Integer durationMinutes) {
        TripSession session = new TripSession(sessionId, startLocation, endLocation, durationOrZero(durationMinutes));
        return view.updated(rental.updateTripSession(pathId, session));
    }

    public WebResponse deleteSession(String sessionId) {
        return view.deleted(rental.deleteTripSession(sessionId));
    }

    public WebResponse invalidRequest() {
        return view.invalidRequest();
    }

    // Відсутнє або нечислове значення передається моделі як 0, і модель відмовляє за правилом тривалості
    private int durationOrZero(Integer durationMinutes) {
        return durationMinutes == null ? 0 : durationMinutes;
    }
}
