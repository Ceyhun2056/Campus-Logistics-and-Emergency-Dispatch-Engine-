package Models;

public class Vehicle {
    private String name;
    private String id;
    private String state;
    private String currentLocation;

    public Vehicle(String name, String id, String state, String currentLocation) {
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

    public String getCurrentLocation() {
        return this.currentLocation;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setID(String id) {
        this.id = id;
    }

    public void setState(String state) {
        if ("available".equals(state) || "busy".equals(state)) {
            this.state = state;
        } else {
            throw new IllegalArgumentException(
                "State must be either 'available' or 'busy'."
            );
        }
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }
}