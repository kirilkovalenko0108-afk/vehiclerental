public interface VehicleRentalWebServer {
    void start(VehicleRentalController controller, int port);
    void stop();
}
