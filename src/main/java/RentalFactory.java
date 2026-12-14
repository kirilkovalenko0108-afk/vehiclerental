public interface RentalFactory {
    Rental create(String rentalId, Renter renter, Vehicle vehicle);
}
