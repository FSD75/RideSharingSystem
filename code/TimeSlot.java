public class TimeSlot implements ITimeSlot  {
	
	private final IDateTime start;
	private final IDateTime end;
	
	public TimeSlot(IDateTime start, IDateTime end) {
		if( start == null || end == null || start.compareTo(end)>=0)
		    throw new IllegalArgumentException("Invalid start or end.");
 this.start = start;
 this.end = end;
	}
	
	
	

    // Returns the start of the interval (pickup date/time).
	public IDateTime getStart() {
    	return start;
    }

    // Returns the end of the interval (drop-off date/time).
    public IDateTime getEnd() {
    	return end;
    }
	
	
  public int compareTo(ITimeSlot other) {
      if (end.compareTo(other.getStart()) <= 0)
            return -1;   
        
      if (start.compareTo(other.getEnd()) >= 0)
            return 1;    
        
      return 0;        
    }



}
