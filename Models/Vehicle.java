package Models;

public class Vehicle {
    private String name;
    private String id;
    private String state;
    private Integer currentLocation;

    public Vehicle(String name, String id, String state, Integer currentLocation) {
        this.name = name;
        this.id = id;
        setState(state);
        this.currentLocation = currentLocation;
    }

    public String getName() {
        return this.name;
    }

    public String getId() {
        return this.id;
    }

    public String getState() {
        return this.state;
    }

    public Integer getCurrentLocation() {
        return this.currentLocation;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setID(String id) {
        this.id = id;
    }

    public void setState(String state) {
        if ("available".equals(state.toLowerCase()) || "busy".equals(state.toLowerCase())) {
            this.state = state;
        } else {
            throw new IllegalArgumentException(
                "State must be either 'available' or 'busy'."
            );
        }
    }

    public void setCurrentLocation(Integer currentLocation) {
        this.currentLocation = currentLocation;
    }
}