package Models;

public class ServiceWindow {
    private String id;
    private int startTime;
    private int endTime;

    public ServiceWindow(String id, int startTime, int endTime) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Service Window ID cannot be empty.");
        }

        if (startTime < 0 || endTime <= startTime) {
            throw new IllegalArgumentException("Times must satisfy 0 <= startTime < endTime.");
        }

        this.id = id;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getId() {
        return this.id;
    }

    public int getStartTime() {
        return this.startTime;
    }

    public int getEndTime() {
        return this.endTime;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Service Window ID cannot be empty.");
        }

        this.id = id;
    }

    public void setStartTime(int startTime) {
        if (startTime < 0 || startTime >= this.endTime) {
            throw new IllegalArgumentException("Start time must be non-negative and before end time.");
        }

        this.startTime = startTime;
    }

    public void setEndTime(int endTime) {
        if (endTime <= this.startTime) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        this.endTime = endTime;
    }
}