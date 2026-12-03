public abstract class Person implements IPerson{ // Class Person implementing IPerson.
    // Person's information (attributes).
    private final int id;
    private final String name;
    private String phoneNumber;
    private IBST<ITimeSlot, IRide> schedule; // This person's rides, keyed by timeslot

    public Person(int id, String name, String phoneNumber){ // Creating a person with all infomration.
        this.id = id;
        this.name = name;
        setPhoneNumber(phoneNumber);
        schedule = new BST<ITimeSlot, IRide>();
    }

    public int getId(){ // Returns Person's ID.
        return id;
    }

    public String getName(){ // Returns person's name.
        return name;
    }

    public String getPhoneNumber(){ // Returns the phone number.
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber){ // Updates phone number.
        if(phoneNumber == null || !phoneNumber.matches("[0-9]{10}"))
            throw new IllegalArgumentException("Phone number must be exactly 10 digits");

        this.phoneNumber = phoneNumber;
    }

    public IBST<ITimeSlot, IRide> getSchedule(){ // Returns this person's rides in a BST keyed by timeslot.
        return schedule;
  }

    @Override
    public String toString(){ // Printing person's info.
        return ("Person ID: " + id + ", Name: " + name + ", Phone Number: " + phoneNumber);
    }

}
