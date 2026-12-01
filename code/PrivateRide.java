public class PrivateRide extends Ride implements IPrivateRide {

    private final IRider rider;
    
 // Creates a private ride with one rider.
    public PrivateRide(int rideId, String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, IRider rider, IDriver driver) {

        super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);
        this.rider = rider;
    }
    
	// Returns the rider of this ride.
    public IRider getRider() {
        return rider;
    }
 // Returns true if the given rider is this ride's rider.
    public boolean hasRider(int riderId) {
        return rider != null && rider.getId() == riderId;
    }
 // Returns the ride's details followed by its rider.
    @Override
    public String toString() {
        String str = "Private " + super.toString();

        if (rider == null)
            str = str + ", Rider: None";
        else
            str = str + ", Rider: " + rider.getName();

        return str;
    }
}
