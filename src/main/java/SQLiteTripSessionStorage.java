import jakarta.inject.Inject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SQLiteTripSessionStorage implements TripSessionStorage {
    private final Connection connection;

    @Inject
    public SQLiteTripSessionStorage(Connection connection) {
        this.connection = connection;
    }

    public void ensureSchema() {
        String sql = "CREATE TABLE IF NOT EXISTS trip_sessions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "session_id TEXT NOT NULL, " +
                "start_location TEXT NOT NULL, " +
                "end_location TEXT NOT NULL, " +
                "duration_minutes INTEGER NOT NULL)";
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (Exception exception) {
            throw new IllegalStateException("Не вдалося створити таблицю SQLite.", exception);
        }
    }

    @Override
    public void saveTripSession(TripSession session) {
        ensureSchema();
        String sql = "INSERT INTO trip_sessions " +
                "(session_id, start_location, end_location, duration_minutes) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, session.getSessionId());
            statement.setString(2, valueOrUnknown(session.getStartLocation()));
            statement.setString(3, valueOrUnknown(session.getEndLocation()));
            statement.setInt(4, session.getDurationMinutes());
            statement.executeUpdate();
        } catch (Exception exception) {
            throw new IllegalStateException("Не вдалося зберегти сеанс у SQLite.", exception);
        }
    }

    @Override
    public List<TripSessionRecord> readTripSessions() {
        ensureSchema();
        String sql = "SELECT session_id, start_location, end_location, duration_minutes " +
                "FROM trip_sessions ORDER BY id";
        List<TripSessionRecord> records = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                records.add(new TripSessionRecord(
                        resultSet.getString("session_id"),
                        resultSet.getString("start_location"),
                        resultSet.getString("end_location"),
                        resultSet.getInt("duration_minutes")));
            }
            return records;
        } catch (Exception exception) {
            throw new IllegalStateException("Не вдалося прочитати сеанси з SQLite.", exception);
        }
    }

    private String valueOrUnknown(String value) {
        return value == null || value.trim().isEmpty() ? "невідомо" : value;
    }
}
