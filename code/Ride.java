public abstract class Ride implements IRide {

    private final int rideId;
    private final ITimeSlot timeSlot;
    private final String pickupLocation;
    private final String dropoffLocation;
    private final IDriver driver;

    public Ride(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver) {

        if (timeSlot == null || driver == null)
            throw new IllegalArgumentException("Invalid time slot or driver cannot be null");

      
        this.rideId = rideId;
        this.pickupLocation = pickupLocation;
        this.timeSlot = timeSlot;
        this.dropoffLocation = dropoffLocation;
        this.driver = driver;
    }

	// Returns the ride ID (assigned by the system).
    public int getRideId() {
        return rideId;
    }
	// Returns the pickup location.
    public String getPickupLocation() {
        return pickupLocation;
    }
    
	// Returns the drop-off location.
    public String getDropoffLocation() {
        return dropoffLocation;
    }
    
    // Returns the time slot [pickup date/time, drop-off date/time).
    public ITimeSlot getTimeSlot() {
        return timeSlot;
    }
	
    // Returns the assigned driver.
    public IDriver getDriver() {
        return driver;
    }
   
    
	// Compares rides by ride ID (negative, zero, or positive).
    public int compareTo(IRide other) {
    	int num =  Integer.compare(rideId, other.getRideId());
        return num;
    }

	// Returns true if the rider participates in this ride.
    public abstract boolean hasRider(int riderId);

	// Returns a formatted string describing the ride, including its ride ID.
	@Override
    public String toString() {
        String str= "Ride ID: " + rideId + ", Pickup: " + pickupLocation + ", Pickup Time: " + timeSlot.getStart().format() 
        + ", Drop-off: " + dropoffLocation + ", Drop-off Time: " + timeSlot.getEnd().format();
        str +=  ", Driver: " + driver.getName();
        return str;

    }
}
