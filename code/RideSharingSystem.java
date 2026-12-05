import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class RideSharingSystem implements IRideSharingSystem {

    private IBST<Integer, IRider> ridersById;

    private IBST<String, IBST<Integer, IRider>> ridersByName;

    private IBST<String, IBST<Integer, IRider>> ridersByHomeCity;

    private IBST<Integer, IDriver> driversById;

    private IBST<String, IDriver> driversByPlate;

    private IBST<VehicleType, IBST<Integer, IDriver>> driversByVehicleType;

    private IBST<Integer, IRide> ridesById;

    private IBST<String, IBST<Integer, IRide>> ridesByPickupLocation;

    private IBST<IDateTime, IBST<Integer, IRide>> ridesByPickupTime;

    private int nextRideId;

    public RideSharingSystem() {
        ridersById = new BST<Integer, IRider>();

        ridersByName = new BST<String, IBST<Integer, IRider>>();

        ridersByHomeCity = new BST<String, IBST<Integer, IRider>>();


        driversById = new BST<Integer, IDriver>();

        driversByPlate = new BST<String, IDriver>();

        driversByVehicleType = new BST<VehicleType, IBST<Integer
        , IDriver>>();

        ridesById = new BST<Integer, IRide>();

    
        ridesByPickupLocation = new BST<String, IBST<Integer, IRide>>();

        ridesByPickupTime = new BST<IDateTime, IBST<Integer, IRide>>();


        nextRideId = 1;
    }

    // A group holds records with the same field value sorted by ID
    private <K extends Comparable<K>, T> void addToGroup(
            IBST<K, IBST<Integer, T>> index, K key, int id, T record) {

                //for a city index the outer key is the city and the inner key is the rider ID
        if (index.findKey(key)) {
            index.retrieve().insert(id, record);
        } else {
            IBST<Integer, T> group = new BST<Integer, T>();

            group.insert(id, record);

            index.insert(key, group);
        }
    }

    private <K extends Comparable<K>, T> void removeFromGroup(
            IBST<K, IBST<Integer, T>> index, K key, int id) {
        if (index.findKey(key)) {
            IBST<Integer, T> group = index.retrieve();

            group.removeKey(id);
            //Remove the group after its last record is gone
            if (group.empty()){
                index.removeKey(key);   }
        }
    }

    private <K extends Comparable<K>, T> LinkedList<T> listGroup(
            IBST<K, IBST<Integer, T>> index, K key) {
        if (key != null && index.findKey(key)){
            return index.retrieve().inOrder(); }

        return new LinkedList<T>();
    }

    public boolean addRider(IRider rider) {
        if (rider == null || rider.getName() == null || rider.getHomeCity() == null){
            return false;   }

        int id = rider.getId();

        if (!ridersById.insert(id, rider)){
            return false; }

        addRiderIndexes(rider);
        return true;
    }

    private void addRiderIndexes(IRider rider) {
        int id = rider.getId();

        addToGroup(ridersByName, rider.getName(), id, rider);

        addToGroup(ridersByHomeCity, rider.getHomeCity(), id, rider);
    }

    public IRider searchRiderById(int riderId) {
        if (ridersById.findKey(riderId)){
            return ridersById.retrieve(); }

        return null;
    }

    public LinkedList<IRider> searchRidersByName(String fullName) {

        return listGroup(ridersByName, fullName);
    }

    public LinkedList<IRider> searchRidersByHomeCity(String homeCity) {

        return listGroup(ridersByHomeCity, homeCity);
    }

    public LinkedList<IRider> getAllRiders() {

        return ridersById.inOrder();
    }

    
    public boolean removeRider(int riderId) {
        IRider rider = searchRiderById(riderId);
        if (rider == null){
            return false;   }

        // get the rider's rides before removeing any of them
        LinkedList<IRide> schedule = rider.getSchedule().inOrder();
    
        if (!schedule.empty()) {
            schedule.findFirst();
            while (true) {
                IRide ride = schedule.retrieve();

                if (ride instanceof ISharedRide) {
                    ISharedRide shared = (ISharedRide) ride;

                    shared.removeParticipantById(riderId);

                    rider.getSchedule().removeKey(ride.getTimeSlot());

                    if (shared.isEmpty()) //Keep the shared ride as long as someone is still on it
                        deleteRide(ride);
                } else {
                    deleteRide(ride);
                }

                if (schedule.last())
                    break;
                schedule.findNext();
            }
        }

        removeFromGroup(ridersByName, rider.getName(), riderId);

        removeFromGroup(ridersByHomeCity, rider.getHomeCity(), riderId);

        ridersById.removeKey(riderId);
        return true;
    }

    public boolean addDriver(IDriver driver) {
        if (driver == null || driver.getVehiclePlate() == null
                || driver.getVehicleType() == null){
            return false;}

        int id = driver.getId();
        String plate = driver.getVehiclePlate();
        if (driversById.findKey(id) || driversByPlate.findKey(plate))
            return false;

        driversById.insert(id, driver);

        addDriverIndexes(driver);
        return true;
    }

    private void addDriverIndexes(IDriver driver) {

        driversByPlate.insert(driver.getVehiclePlate(), driver);

        addToGroup(driversByVehicleType, driver.getVehicleType(), driver.getId(), driver);
    }

    public IDriver searchDriverById(int driverId) {
        if (driversById.findKey(driverId)){
            return driversById.retrieve();}

        return null;
    }

    public LinkedList<IDriver> searchDriversByVehicleType(VehicleType vehicleType) {
        return listGroup(driversByVehicleType, vehicleType);
    }

    public LinkedList<IDriver> getAllDrivers() {
        return driversById.inOrder();
    }

    public boolean removeDriver(int driverId) {
        IDriver driver = searchDriverById(driverId);

        if (driver == null){
            return false;   }

        LinkedList<IRide> schedule = driver.getSchedule().inOrder();
        if (!schedule.empty()) {
            schedule.findFirst();
            while (true) {
                deleteRide(schedule.retrieve());
                if (schedule.last()){
                    break;}

                schedule.findNext();
            }
        }

        removeFromGroup(driversByVehicleType, driver.getVehicleType(), driverId);

        driversByPlate.removeKey(driver.getVehiclePlate());

        driversById.removeKey(driverId);

        return true;
    }

    public int schedulePrivateRide(String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, int riderId, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null){
            return -1;}

        IRider rider = searchRiderById(riderId);

        IDriver driver = searchDriverById(driverId);

        if (rider == null || driver == null){
            return -1;  }

        if (rider.getSchedule().findKey(timeSlot) || driver.getSchedule().findKey(timeSlot))
            return -1;

        IRide ride = new PrivateRide(nextRideId, pickupLocation, dropoffLocation,
                timeSlot, rider, driver);

        rider.getSchedule().insert(timeSlot, ride);

        return saveRide(ride);
    }

        //Check every rider before changing any schedule
    public int scheduleSharedRide(String pickupLocation, String dropoffLocation,
            ITimeSlot timeSlot, int[] riderIds, int driverId) {
        if (pickupLocation == null || dropoffLocation == null || timeSlot == null
                || riderIds == null || riderIds.length < 2) 
            return -1;

        IDriver driver = searchDriverById(driverId);

        if (driver == null || driver.getSchedule().findKey(timeSlot))
            return -1;

        SharedRide ride = new SharedRide(nextRideId, pickupLocation, dropoffLocation,
                timeSlot, driver);

        IRider[] riders = new IRider[riderIds.length];

        // The new ride stays local until every rider passes the checks.
        for (int i = 0; i < riderIds.length; i++) {

            riders[i] = searchRiderById(riderIds[i]);

            if (riders[i] == null || riders[i].getSchedule().findKey(timeSlot))
                return -1;
            if (!ride.addParticipant(riders[i]))
                return -1;
        }

        for (int i = 0; i < riders.length; i++)
            riders[i].getSchedule().insert(timeSlot, ride);

        return saveRide(ride);
    }

    private int saveRide(IRide ride) {

        int id = ride.getRideId();
        ITimeSlot slot = ride.getTimeSlot();

        ridesById.insert(id, ride);

        addToGroup(ridesByPickupLocation, ride.getPickupLocation(), id, ride);

        addToGroup(ridesByPickupTime, slot.getStart(), id, ride);

        ride.getDriver().getSchedule().insert(slot, ride);

        nextRideId++;
        return id;
    }

    public boolean cancelRide(int rideId) {
        if (!ridesById.findKey(rideId))
            return false;

        deleteRide(ridesById.retrieve());
        return true;
    }

    
    private void deleteRide(IRide ride) {

        int id = ride.getRideId();

        ITimeSlot slot = ride.getTimeSlot();

        ridesById.removeKey(id);    //Remove the ride from all three ride indexes

        removeFromGroup(ridesByPickupLocation, ride.getPickupLocation(), id);

        removeFromGroup(ridesByPickupTime, slot.getStart(), id);

        ride.getDriver().getSchedule().removeKey(slot);

        if (ride instanceof IPrivateRide) {

            IPrivateRide privateRide = (IPrivateRide) ride;

            privateRide.getRider().getSchedule().removeKey(slot);

        } else {
            ISharedRide sharedRide = (ISharedRide) ride;

            LinkedList<IRider> participants = sharedRide.getParticipants();

            if (!participants.empty()) {
                participants.findFirst();

                while (true) {
                    participants.retrieve().getSchedule().removeKey(slot);

                    if (participants.last())
                        break;

                    participants.findNext();
                }
            }
        }
    }

    public LinkedList<IRide> searchRidesByPickupLocation(String pickupLocation) {

        return listGroup(ridesByPickupLocation, pickupLocation);
    }

    public LinkedList<IRide> searchRidesByRiderName(String riderName) {
        LinkedList<IRider> riders = searchRidersByName(riderName);

        IBST<Integer, IRide> matches = new BST<Integer, IRide>();

        if (riders.empty()){
            return matches.inOrder(); }

        riders.findFirst();
        while (true) {
            LinkedList<IRide> schedule = riders.retrieve().getSchedule().inOrder();
            if (!schedule.empty()) {
                schedule.findFirst();
                while (true) {
                    IRide ride = schedule.retrieve();
                    // The same shared ride can appear on more than one schedule.
                    matches.insert(ride.getRideId(), ride);
                    if (schedule.last())
                        break;
                    schedule.findNext();
                }
            }

            if (riders.last()){
                break; }
            riders.findNext();
        }
        return matches.inOrder();
    }

    public LinkedList<IRider> getSharedRideParticipants(int rideId) {
        if (ridesById.findKey(rideId)) {
            IRide ride = ridesById.retrieve();
            if (ride instanceof ISharedRide)
                return ((ISharedRide) ride).getParticipants();
        }
        return new LinkedList<IRider>();
    }

    public LinkedList<IRide> getAllRidesAlphabetically() {
        return joinRideGroups(ridesByPickupLocation.inOrder());
    }

    public LinkedList<IRide> searchRidesByPickupTimeRange(IDateTime from, IDateTime to) {
        if (from == null || to == null || from.compareTo(to) > 0){
            return new LinkedList<IRide>(); }

        return joinRideGroups(ridesByPickupTime.rangeSearch(from, to));

    }

    
    private LinkedList<IRide> joinRideGroups(LinkedList<IBST<Integer, IRide>> groups) {
        LinkedList<IRide> result = new LinkedList<IRide>();
        if (groups.empty())
            return result;

        groups.findFirst();
        while (true) {
            LinkedList<IRide> rides = groups.retrieve().inOrder();  // Keep the order of the groups and the ID order inside each group

            rides.findFirst();

            while (true) {
                result.insert(rides.retrieve());
                if (rides.last())
                    break;
                rides.findNext();
            }

            if (groups.last())
                break;
            groups.findNext();
        }
        return result;
    }

    public LinkedList<IDriver> findAvailableDrivers(ITimeSlot timeSlot, VehicleType vehicleType) {
        LinkedList<IDriver> result = new LinkedList<IDriver>();

        if (timeSlot == null)
            return result;

        LinkedList<IDriver> drivers = searchDriversByVehicleType(vehicleType);
        if (drivers.empty()){
            return result;  }

        drivers.findFirst();
        while (true) {
            IDriver driver = drivers.retrieve();
            if (!driver.getSchedule().findKey(timeSlot))
                result.insert(driver);

            if (drivers.last())
                break;
            drivers.findNext();
        }

        return result;
    }

    public int nbKeyCompRiderById(int riderId) {
        return ridersById.nbKeyComp(riderId);
    }

    public int indexSize(IndexName index) {
        return getIndex(index).size();
    }

    public int indexHeight(IndexName index) {
        return getIndex(index).height();
    }

    private IBST<?, ?> getIndex(IndexName index) {
        switch (index) {
            case RIDERS_BY_ID: return ridersById;
            case RIDERS_BY_NAME: return ridersByName;
            case RIDERS_BY_HOME_CITY: return ridersByHomeCity;
            case DRIVERS_BY_ID: return driversById;
            case DRIVERS_BY_PLATE: return driversByPlate;
            case DRIVERS_BY_VEHICLE_TYPE: return driversByVehicleType;
            case RIDES_BY_ID: return ridesById;
            case RIDES_BY_PICKUP_LOCATION: return ridesByPickupLocation;
            case RIDES_BY_PICKUP_TIME: return ridesByPickupTime;

            default: throw new IllegalArgumentException("Unknown index.");
        }
    }

    public int loadRidersFromCSV(String filePath) {
        if (filePath == null){
            return -1;}

        IBST<Integer, IRider> pending = new BST<Integer, IRider>();
        try (Scanner file = new Scanner(new File(filePath))) {
            while (file.hasNextLine()) {
                String[] fields = file.nextLine().split(",", -1);   //keep empty fields so a missing last value can still be checked
                if (fields.length != 5 || fields[1].isEmpty()
                        || fields[2].isEmpty() || fields[4].isEmpty()){
                    continue;   }

                try {
                    int id = Integer.parseInt(fields[0]);

                    IRider rider = new Rider(id, fields[1], fields[2], fields[3], fields[4]);

                    if (!ridersById.findKey(id))
                        pending.insert(id, rider);
                } catch (IllegalArgumentException e) {
                    // Skip the invalid row
                }
            }
        } catch (FileNotFoundException e) {
            return -1;
        }

        int count = pending.size();
        if (count == 0)
            return 0;

        LinkedList<IRider> sorted = pending.inOrder();

        Integer[] ids = new Integer[count];

        IRider[] riders = new IRider[count];

        sorted.findFirst();
        for (int i = 0; i < count; i++) {
            riders[i] = sorted.retrieve();

            ids[i] = riders[i].getId();
            addRiderIndexes(riders[i]);

            if (!sorted.last()){
                sorted.findNext();}
        }

        // Insert the middle ID first to keep the startup ID tree short.
        BST.insertBalanced(ridersById, ids, riders, 0, count - 1);

        return count;
    }
    //only reserve the plate if this driver was accepted
    public int loadDriversFromCSV(String filePath) {
        if (filePath == null)
            return -1;

        IBST<Integer, IDriver> pending = new BST<Integer, IDriver>();

        IBST<String, IDriver> pendingPlates = new BST<String, IDriver>();

        try (Scanner file = new Scanner(new File(filePath))) {
            while (file.hasNextLine()) {
                String[] fields = file.nextLine().split(",", -1);   //keep empty fields so a missing last value can still be checked

                if (fields.length != 5 || fields[1].isEmpty())
                    continue;

                try {
                    int id = Integer.parseInt(fields[0]);

                    VehicleType type = VehicleType.valueOf(fields[4]);

                    IDriver driver = new Driver(id, fields[1], fields[2], fields[3], type);

                    String plate = driver.getVehiclePlate();

                    if (driversById.findKey(id) || driversByPlate.findKey(plate)
                            || pendingPlates.findKey(plate))
                        continue;

                    if (pending.insert(id, driver))
                        pendingPlates.insert(plate, driver);
                } catch (IllegalArgumentException e) {
                    // Skip the invalid row.
                }
            }
        } catch (FileNotFoundException e) {
            return -1;
        }

        int count = pending.size();
        if (count == 0)
            return 0;

        LinkedList<IDriver> sorted = pending.inOrder();

        Integer[] ids = new Integer[count];

        IDriver[] drivers = new IDriver[count];

        sorted.findFirst();

        for (int i = 0; i < count; i++) {
            drivers[i] = sorted.retrieve();

            ids[i] = drivers[i].getId();

            addDriverIndexes(drivers[i]);

            if (!sorted.last()){
                sorted.findNext();  }
        }

        BST.insertBalanced(driversById, ids, drivers, 0, count - 1);
        return count;
    }

    public int loadRidesFromCSV(String filePath) {
        if (filePath == null)
            return -1;

        int added = 0;

        try (Scanner file = new Scanner(new File(filePath))) {
            while (file.hasNextLine()) {

                String[] fields = file.nextLine().split(",", -1);   //keep empty fields so a missing last value can still be checked

                if (fields.length != 7 || fields[1].isEmpty() || fields[4].isEmpty())
                    continue;

                try {
                    ITimeSlot slot = new TimeSlot(parseDate(fields[2]), parseDate(fields[3]));

                    int driverId = Integer.parseInt(fields[5]);

                    int rideId = -1;

                    if (fields[0].equals("PRIVATE")) {
                        int riderId = Integer.parseInt(fields[6]);
                        rideId = schedulePrivateRide(fields[1], fields[4], slot, riderId, driverId);
                    } else if (fields[0].equals("SHARED")) {
                        int[] riderIds = parseRiderIds(fields[6]);
                        rideId = scheduleSharedRide(fields[1], fields[4], slot, riderIds, driverId);
                    }

                    if (rideId != -1)
                        added++;
                } catch (IllegalArgumentException e) {
                    // Skip the invalid record and read the next line.
                }
            }
        } catch (FileNotFoundException e) {
            return -1;
        }
        return added;
    }

    static IDateTime parseDate(String text) {
        if (text == null || text.length() != 16
                || text.charAt(2) != '/' || text.charAt(5) != '/'
                || text.charAt(10) != ' ' || text.charAt(13) != ':')
            throw new IllegalArgumentException("Enter the date as MM/DD/YYYY HH:MM.");

        for (int i = 0; i < text.length(); i++) {
            if (i != 2 && i != 5 && i != 10 && i != 13) {
                char digit = text.charAt(i);
                if (digit < '0' || digit > '9')
                    throw new IllegalArgumentException("Invalid date or time.");
            }
        }

        int month = Integer.parseInt(text.substring(0, 2));

        int day = Integer.parseInt(text.substring(3, 5));

        int year = Integer.parseInt(text.substring(6, 10));

        int hour = Integer.parseInt(text.substring(11, 13));

        int minute = Integer.parseInt(text.substring(14, 16));

        return new DateTime(year, month, day, hour, minute);
    }

    static int[] parseRiderIds(String text) {
        String[] fields = text.split(";", -1);

        int[] ids = new int[fields.length];

        for (int i = 0; i < fields.length; i++){
            ids[i] = Integer.parseInt(fields[i]);   }

        return ids;
    }
}