package Models;
public class Request {
    private String id;
    private String state;
    private String type;
    private int urgency;
    private String destionation;

    public Request(String id, String state, String type, int urgency, String destionation) {
        this.id = id;
        this.state = state;
        this.type = type;
        this.urgency = urgency;
        this.destionation = destionation;
    }

    public String getId() {
        return id;
    }
    public String getState() {
        return state;
    }
    public String getType() {
        return type;
    }
    public int getUrgency() {
        return urgency;
    }
    public String getDestionation() {
        return destionation;
    }
    public void setId(String id) {
        this.id = id;
    }
    public void setState(String state) {
    if ("pending".equals(state) ||  "in_progress".equals(state) ||  "completed".equals(state)) {
        this.state = state;
    } else {
        throw new IllegalArgumentException("Invalid state");
    }
}
    public void setType(String type) {
        this.type = type;
    }
    public void setUrgency(int urgency) {
        if (urgency < 0 || urgency > 5) {
            throw new IllegalArgumentException("Urgency must be between 0 and 5.");
        }
        this.urgency = urgency;
    }
    public void setDestionation(String destionation) {
        this.destionation = destionation;
    }

}

