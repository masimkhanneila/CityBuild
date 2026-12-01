package citybuild.models;

public class Facility {
    private long id;
    private String name;
    private String type;
    private String addrHousenumber;
    private String addrStreet;
    private String category;
    private Location location;
    public Facility(long id, String name, String type, String addrHousenumber, String addrStreet, String amenity, Location location) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.addrHousenumber = addrHousenumber;
        this.addrStreet = addrStreet;
        this.category = amenity;
        this.location = location;
    }
    public long getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getType() {
        return type;
    }
    public String getAddrHousenumber() {
        return addrHousenumber;
    }
    public String getAddrStreet() {
        return addrStreet;
    }
    public String getCategory() {
        return category;
    }
    public Location getLocation() {
        return location;
    }
}
