import java.util.List;

public interface TripSessionStorage {
    void saveTripSession(TripSession session);
    List<TripSessionRecord> readTripSessions();
}
