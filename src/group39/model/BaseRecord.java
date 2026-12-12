package group39.model;

// Abstract base class for all record models in the system
public abstract class BaseRecord {
    private final String id;
    
    protected BaseRecord(String id){
        this.id = id;
    }
    
    public final String getId(){
        return id;
    }
    
    // Converts the record into a formatted line for txt file
    public abstract String toFileLine();
}