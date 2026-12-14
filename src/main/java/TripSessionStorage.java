import java.util.List;

public interface TripSessionStorage {
    boolean saveTripSession(TripSession session);
    List<TripSessionRecord> readTripSessions();
    boolean updateTripSession(String sessionId, TripSession session);
    boolean deleteTripSession(String sessionId);
}
