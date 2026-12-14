import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TripSessionHtmlGenerator {
    private final TripSessionStorage storage;

    public TripSessionHtmlGenerator(TripSessionStorage storage) {
        this.storage = storage;
    }

    public void generate() {
        List<TripSessionRecord> records;
        try {
            records = storage.readTripSessions();
        } catch (RuntimeException exception) {
            System.out.println("Попередження: не вдалося прочитати сеанси з SQLite. Сторінку сформовано з порожнім станом.");
            records = List.of();
        }
        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html lang=\"uk\"><head><meta charset=\"UTF-8\">")
                .append("<title>Сеанси прокату</title></head><body>")
                .append("<h1>Збережені сеанси прокату</h1>")
                .append("<table border=\"1\"><thead><tr>")
                .append("<th>sessionId</th><th>startLocation</th><th>endLocation</th>")
                .append("<th>durationMinutes</th></tr></thead><tbody>");
        if (records.isEmpty()) {
            html.append("</tbody></table>")
                    .append("<p>Немає збережених сеансів</p>");
        } else {
            for (TripSessionRecord record : records) {
                html.append("<tr>")
                        .append("<td>").append(escape(record.sessionId())).append("</td>")
                        .append("<td>").append(escape(record.startLocation())).append("</td>")
                        .append("<td>").append(escape(record.endLocation())).append("</td>")
                        .append("<td>").append(record.durationMinutes()).append("</td>")
                        .append("</tr>");
            }
            html.append("</tbody></table>");
        }
        html.append("</body></html>");
        try {
            Files.createDirectories(Path.of("target"));
            Files.writeString(Path.of("target/index.html"), html, StandardCharsets.UTF_8);
        } catch (Exception exception) {
            System.out.println("Попередження: не вдалося сформувати файл target/index.html.");
        }
    }

    private String escape(String value) {
        return value == null ? "" : value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
