public class SharedRide extends Ride implements ISharedRide {

	private final IBST<Integer, IRider> participants;

	public SharedRide(int rideId, String pickupLocation, String dropoffLocation, ITimeSlot timeSlot, IDriver driver) {

		super(rideId, pickupLocation, dropoffLocation, timeSlot, driver);

		participants = new BST<Integer, IRider>();
	}

	// Adds a rider; returns false if already a participant. O(h).
	public boolean addParticipant(IRider rider) {
		if (rider == null)
			return false;
		return participants.insert(rider.getId(), rider);
	}

	// Returns the participants sorted by rider ID.
	public LinkedList<IRider> getParticipants() {
		return participants.inOrder();
		
	}

	// Removes a rider by ID; returns false if not a participant. O(h).
	public boolean removeParticipantById(int riderId) {
		return participants.removeKey(riderId);
	}

	// Returns true if the ride has no participants.
	public boolean isEmpty() {
		return participants.empty();
	}

	public boolean hasRider(int riderId) {
		return participants.findKey(riderId);
	}

	// Returns the ride's details followed by its participants.
	@Override
	public String toString() {
		String str = "Shared " + super.toString() + ", Participants: ";
		LinkedList<IRider> list = participants.inOrder();

		if (list.empty())
			return str + "None";

		list.findFirst();
		while (!list.last()) {
			str += list.retrieve().getName() + ", ";
			list.findNext();
		}
		str += list.retrieve().getName();

		return str;
	}
}
