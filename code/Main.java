import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        // Load riders and drivers first because rides refer to their IDs
        RideSharingSystem system = new RideSharingSystem();

        showLoad("riders_100.csv", system.loadRidersFromCSV("riders_100.csv"));

        showLoad("drivers_30.csv", system.loadDriversFromCSV("drivers_30.csv"));
        
        showLoad("rides_40.csv", system.loadRidesFromCSV("rides_40.csv"));

        try (Scanner input = new Scanner(System.in)) {
            while (true) {
                printMenu();

                try {
                    int choice = readInt(input, "Choose an option: ");
                    switch (choice) {
                        case 1:
                            printList(system.getAllRiders());
                            break;
                        case 2:
                            showRider(input, system);
                            break;
                        case 3:
                            printList(system.searchRidersByHomeCity(read(input, "Home city: ")));
                            break;
                        case 4:
                            printList(system.getAllRidesAlphabetically());
                            break;
                        case 5:
                            showSchedule(input, system);
                            break;
                        case 6:
                            showIndexStats(system);
                            break;
                        case 7:
                            addRider(input, system);
                            break;
                        case 8:
                            searchByTime(input, system);
                            break;
                        case 9:
                            findDrivers(input, system);
                            break;
                        case 10:
                            addRide(input, system);
                            break;
                        case 11:
                            if (system.cancelRide(readInt(input, "Ride ID: ")))
                                System.out.println("Ride cancelled.");
                            else
                                System.out.println("Ride not found.");
                            break;
                        case 12:
                            if (system.removeRider(readInt(input, "Rider ID: ")))
                                System.out.println("Rider removed.");
                            else
                                System.out.println("Rider not found.");
                            break;
                        case 0:
                            System.out.println("Goodbye.");
                            return;
                        default:
                            System.out.println("Choose an option from 0 to 12.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid input. " + e.getMessage());
                } catch (IllegalStateException e) {
                    System.out.println(e.getMessage());
                    return;
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("1. List all riders.");
        System.out.println("2. Search for a rider by ID and show key comparisons.");
        System.out.println("3. Search for riders by home city.");
        System.out.println("4. List all rides alphabetically by pickup location.");
        System.out.println("5. Show a rider or driver schedule.");
        System.out.println("6. Show the size and height of all nine indexes.");
        System.out.println("7. Add a rider.");
        System.out.println("8. List rides by pickup time range.");
        System.out.println("9. Find available drivers.");
        System.out.println("10. Add a private or shared ride.");
        System.out.println("11. Cancel a ride.");
        System.out.println("12. Remove a rider.");
        System.out.println("0. Exit.");
    }

    private static void showLoad(String file, int added) {
        if (added == -1)
            System.out.println("Could not open " + file + ".");
        else
            System.out.println(file + ": " + added + " records loaded.");
    }

    private static String read(Scanner input, String prompt) {
        System.out.print(prompt);

        if (!input.hasNextLine()){
            throw new IllegalStateException("Input ended.");    }
        return input.nextLine();
    }

    
    private static int readInt(Scanner input, String prompt) {
        //Read the whole line then convert it to a number
        return Integer.parseInt(read(input, prompt));
    }

    private static <T> void printList(LinkedList<T> list) {
        if (list.empty()) {
            System.out.println("No results.");
            return;
        }

        list.findFirst();
        while (true) {
            System.out.println(list.retrieve().toString());
            if (list.last())
                break;
            list.findNext();
        }
    }
    
    private static void showRider(Scanner input, RideSharingSystem system) {
        int id = readInt(input, "Rider ID: ");

        IRider rider = system.searchRiderById(id);

        if (rider == null)
            System.out.println("Rider not found.");
        else
            System.out.println(rider.toString());

        System.out.println("Key comparisons: " + system.nbKeyCompRiderById(id)); //Show how many keys were checked even if the rider wasn't found
    }

        //Read the schedule in time order
    private static void showSchedule(Scanner input, RideSharingSystem system) {
        String type = read(input, "Show schedule for RIDER or DRIVER: ").toUpperCase();

        IPerson person;

        if (type.equals("RIDER")) {
            int id = readInt(input, "Rider ID: ");
            person = system.searchRiderById(id);
        } else if (type.equals("DRIVER")) {
            int id = readInt(input, "Driver ID: ");

            person = system.searchDriverById(id);
        } else {
            throw new IllegalArgumentException("Enter RIDER or DRIVER.");
        }

        if (person == null)
            System.out.println("Person not found.");
        else
            printList(person.getSchedule().inOrder()); //Read the schedule in time order
    }

    
    private static void showIndexStats(RideSharingSystem system) {
        for (IndexName index : IndexName.values()) {
            int size = system.indexSize(index);


            int height = system.indexHeight(index);

            // Halving the key count gives the number of levels in a shortest tree
            int minHeight = 0;

            int keys = size;

            while (keys > 0) {
                keys = keys / 2;
                minHeight++;
            }

            System.out.println(index + ": size = " + size + ", height = " + height
                    + ", minimum height = " + minHeight);
        }
    }

    private static void addRider(Scanner input, RideSharingSystem system) {     
        int id = readInt(input, "Rider ID: ");

        String name = read(input, "Full name: ");

        String email = read(input, "Email: ");

        String phone = read(input, "Phone number: "); //keep the phone number as text as it doesn't lose its  first zero

        String city = read(input, "Home city: ");

        if (name.isEmpty() || email.isEmpty() || city.isEmpty()){
            throw new IllegalArgumentException("Name, email and home city are required.");  }

        IRider rider = new Rider(id, name, email, phone, city);

        if (system.addRider(rider)){
            System.out.println("Rider added."); }
        else{
            System.out.println("A rider with that ID already exists."); }
    }

    private static IDateTime readDate(Scanner input, String prompt) {
        return RideSharingSystem.parseDate(read(input, prompt + " (MM/DD/YYYY HH:MM): "));
    }

    private static ITimeSlot readTimeSlot(Scanner input) {
        IDateTime start = readDate(input, "Start time");

        IDateTime end = readDate(input, "End time");

        return new TimeSlot(start, end);
    }

    private static void searchByTime(Scanner input, RideSharingSystem system) {
        IDateTime from = readDate(input, "From");

        IDateTime to = readDate(input, "To");

        printList(system.searchRidesByPickupTimeRange(from, to));
    }

    private static void findDrivers(Scanner input, RideSharingSystem system) {
        String type = read(input, "Vehicle type (SEDAN, LUXURY_SEDAN, SUV, VAN): ");

        VehicleType vehicleType = VehicleType.valueOf(type.toUpperCase());

        ITimeSlot slot = readTimeSlot(input);

        printList(system.findAvailableDrivers(slot, vehicleType));
    }

    private static void addRide(Scanner input, RideSharingSystem system) {
        String type = read(input, "Ride type (PRIVATE or SHARED): ").toUpperCase();

        if (!type.equals("PRIVATE") && !type.equals("SHARED")){
            throw new IllegalArgumentException("Enter PRIVATE or SHARED."); }

        String pickup = read(input, "Pickup location: ");

        String dropoff = read(input, "Drop-off location: ");

        if (pickup.isEmpty() || dropoff.isEmpty()){
            throw new IllegalArgumentException("Pickup and drop-off locations are required.");  }

        ITimeSlot slot = readTimeSlot(input);

        int rideId;

        if (type.equals("PRIVATE")) {
            int riderId = readInt(input, "Rider ID: ");

            int driverId = readInt(input, "Driver ID: ");

            rideId = system.schedulePrivateRide(pickup, dropoff, slot, riderId, driverId);
        } else {
            String text = read(input, "Rider IDs (separate with semicolons): ");
            int[] riderIds = RideSharingSystem.parseRiderIds(text);
            int driverId = readInt(input, "Driver ID: ");
            rideId = system.scheduleSharedRide(pickup, dropoff, slot, riderIds, driverId);
        }

        if (rideId == -1)
            System.out.println("Ride could not be scheduled. Check the IDs and schedules.");
        else
            System.out.println("Ride scheduled. New ride ID: " + rideId);
    }
}