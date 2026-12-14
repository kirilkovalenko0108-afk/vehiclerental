import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.assistedinject.FactoryModuleBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;

// Модуль Google Guice: прив'язує інтерфейс сервісу збереження до реалізації SQLite,
// надає з'єднання з базою даних і фабрику для створення Rental
public class RentalPersistenceModule extends AbstractModule {
    private static final String DATABASE_URL = "jdbc:sqlite:target/vehiclerental.db";

    @Override
    protected void configure() {
        bind(TripSessionStorage.class).to(SQLiteTripSessionStorage.class);
        // Вебсервер один на всю програму, тому Singleton; Rental як об'єкт предметної області не прив'язується
        bind(VehicleRentalWebServer.class).to(JavalinVehicleRentalWebServer.class).in(Singleton.class);
        install(new FactoryModuleBuilder().build(RentalFactory.class));
    }

    // З'єднання не можна отримати простою прив'язкою, тому його створює метод @Provides
    @Provides
    @Singleton
    Connection provideConnection() {
        try {
            Files.createDirectories(Path.of("target"));
            return DriverManager.getConnection(DATABASE_URL);
        } catch (Exception exception) {
            throw new IllegalStateException("Не вдалося підключитися до SQLite.", exception);
        }
    }
}
