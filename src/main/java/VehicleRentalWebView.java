import java.util.List;
import java.util.Map;

// Вигляд MVC (серверна частина): перетворює результат моделі на код стану HTTP і дані відповіді.
// Єдине місце, де визначаються коди стану. Не містить правил предметної області
// і не залежить від вебфреймворку.
public class VehicleRentalWebView {
    public WebResponse sessions(List<TripSessionRecord> sessions) {
        return new WebResponse(200, sessions);
    }

    public WebResponse added(OperationResult result) {
        return operation(result, 201);
    }

    public WebResponse updated(OperationResult result) {
        return operation(result, 200);
    }

    public WebResponse deleted(OperationResult result) {
        return operation(result, 200);
    }

    public WebResponse invalidRequest() {
        return message(400, "Некоректний формат JSON-запиту.");
    }

    public WebResponse readFailed(String details) {
        return message(500, "Не вдалося прочитати сеанси: " + details);
    }

    private WebResponse operation(OperationResult result, int successStatus) {
        int status = switch (result.type()) {
            case SUCCESS -> successStatus;
            case INVALID_DATA -> 400;
            case NOT_FOUND -> 404;
            case CONFLICT -> 409;
            case STORAGE_ERROR -> 500;
        };
        return message(status, result.message());
    }

    private WebResponse message(int status, String message) {
        return new WebResponse(status, Map.of("message", message));
    }
}
