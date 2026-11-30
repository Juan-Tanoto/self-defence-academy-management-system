package group39.model;

public abstract class BaseRecord {
    private final String id;
    
    protected BaseRecord(String id){
        this.id = id;
    }
    
    public final String getId(){
        return id;
    }
    
    public abstract String toFileLine();
}