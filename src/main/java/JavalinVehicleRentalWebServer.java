import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import io.javalin.Javalin;
import io.javalin.http.Context;

public class JavalinVehicleRentalWebServer implements VehicleRentalWebServer {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Javalin app;

    @Inject
    public JavalinVehicleRentalWebServer() {
    }

    @Override
    public void start(VehicleRentalController controller, int port) {
        if (app != null) {
            throw new IllegalStateException("Вебсервер уже запущено.");
        }
        app = Javalin.create(config -> config.staticFiles.add("/public"));
        app.get("/api/VehicleRental", context -> send(context, controller.readSessions()));
        app.post("/api/VehicleRental", context -> {
            JsonNode body = readBody(context.body());
            if (body == null) {
                send(context, controller.invalidRequest());
                return;
            }
            send(context, controller.addSession(text(body, "sessionId"), text(body, "startLocation"),
                    text(body, "endLocation"), integer(body, "durationMinutes")));
        });
        app.put("/api/VehicleRental/{id}", context -> {
            JsonNode body = readBody(context.body());
            if (body == null) {
                send(context, controller.invalidRequest());
                return;
            }
            send(context, controller.updateSession(context.pathParam("id"), text(body, "sessionId"),
                    text(body, "startLocation"), text(body, "endLocation"), integer(body, "durationMinutes")));
        });
        app.delete("/api/VehicleRental/{id}", context ->
                send(context, controller.deleteSession(context.pathParam("id"))));
        app.start(port);
        System.out.println("Вебсервер запущено: http://localhost:" + port + "/");
        Runtime.getRuntime().addShutdownHook(new Thread(this::stop, "vehicle-rental-web-shutdown"));
    }

    @Override
    public void stop() {
        if (app != null) {
            app.stop();
            app = null;
        }
    }

    // Перетворення JSON на прості значення; перевірку даних виконує модель
    private JsonNode readBody(String body) {
        try {
            JsonNode node = objectMapper.readTree(body);
            return node != null && node.isObject() ? node : null;
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    private String text(JsonNode body, String field) {
        JsonNode value = body.get(field);
        return value != null && value.isTextual() ? value.textValue() : null;
    }

    private Integer integer(JsonNode body, String field) {
        JsonNode value = body.get(field);
        if (value != null && value.isIntegralNumber() && value.canConvertToInt()) {
            return value.intValue();
        }
        if (value != null && value.isTextual()) {
            try {
                return Integer.valueOf(value.textValue().trim());
            } catch (NumberFormatException exception) {
                return null;
            }
        }
        return null;
    }

    private void send(Context context, WebResponse response) {
        try {
            context.status(response.statusCode())
                    .contentType("application/json; charset=utf-8")
                    .result(objectMapper.writeValueAsString(response.body()));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Не вдалося сформувати JSON-відповідь.", exception);
        }
    }
}
