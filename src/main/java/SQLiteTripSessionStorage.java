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
    public boolean saveTripSession(TripSession session) {
        ensureSchema();
        String sql = "INSERT INTO trip_sessions " +
                "(session_id, start_location, end_location, duration_minutes) " +
                "SELECT ?, ?, ?, ? WHERE NOT EXISTS " +
                "(SELECT 1 FROM trip_sessions WHERE session_id = ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, session.getSessionId());
            statement.setString(2, valueOrUnknown(session.getStartLocation()));
            statement.setString(3, valueOrUnknown(session.getEndLocation()));
            statement.setInt(4, session.durationValue());
            statement.setString(5, session.getSessionId());
            return statement.executeUpdate() == 1;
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

    @Override
    public boolean updateTripSession(String sessionId, TripSession session) {
        ensureSchema();
        String sql = "UPDATE trip_sessions SET start_location = ?, end_location = ?, duration_minutes = ? " +
                "WHERE session_id = ? AND NOT EXISTS " +
                "(SELECT 1 FROM trip_sessions WHERE session_id = ? AND session_id <> ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, valueOrUnknown(session.getStartLocation()));
            statement.setString(2, valueOrUnknown(session.getEndLocation()));
            statement.setInt(3, session.durationValue());
            statement.setString(4, sessionId);
            statement.setString(5, session.getSessionId());
            statement.setString(6, sessionId);
            return statement.executeUpdate() == 1;
        } catch (Exception exception) {
            throw new IllegalStateException("Не вдалося виправити сеанс у SQLite.", exception);
        }
    }

    @Override
    public boolean deleteTripSession(String sessionId) {
        ensureSchema();
        String sql = "DELETE FROM trip_sessions WHERE session_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sessionId);
            return statement.executeUpdate() == 1;
        } catch (Exception exception) {
            throw new IllegalStateException("Не вдалося видалити сеанс із SQLite.", exception);
        }
    }

    private String valueOrUnknown(String value) {
        return value == null || value.trim().isEmpty() ? "невідомо" : value;
    }
}
