import com.google.inject.Guice;
import com.google.inject.Injector;

public class RentalDemo {
    private static final int WEB_PORT = 8080;

    public static void main(String[] args) {
        Injector injector = Guice.createInjector(new RentalPersistenceModule());
        RentalFactory rentalFactory = injector.getInstance(RentalFactory.class);
        VehicleRentalWebServer webServer = injector.getInstance(VehicleRentalWebServer.class);

        Renter renter = new Renter("U-001", "Іван Петренко", "Картка");
        Vehicle vehicle = new Vehicle("V-001", "Електросамокат", "Київ");
        Rental rental = rentalFactory.create("RNT-V-001-001", renter, vehicle);

        VehicleRentalWebView view = new VehicleRentalWebView();
        VehicleRentalController controller = new VehicleRentalController(rental, view);
        webServer.start(controller, WEB_PORT);
    }
}
