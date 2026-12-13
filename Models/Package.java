package Models;

public class Package {
    private String name;
    private String id;
    private Integer destination;

    public String getName() {
        return this.name;
    }

    public String getId() {
        return this.id;
    }

    public Integer getDestination() {
        return this.destination;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setDestination(Integer destination) {
        this.destination = destination;
    }

    public Package(String name, String id, Integer destination) {
        this.name = name;
        this.id = id;
        this.destination = destination;
    }
}