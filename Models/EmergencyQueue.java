package Models;

import Models.Repository.GlobalData;

public class EmergencyQueue {
    private EmergencyRequest[] heap;
    private int size;

    public static class EmergencyRequest {
        private String id;
        private Package packageData;
        private int urgency;
        private int arrivalSequence;
        private String state; //pending or assigned or completed or cancelled
        private String assignedVehicleId;

        public EmergencyRequest(String id, Package packageData, int urgency, int arrivalSequence) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Request ID cannot be empty.");
            }
            if (packageData == null) {
                throw new IllegalArgumentException("An emergency request must reference a package.");
            }
            if (urgency < 1 || urgency > 5) {
                throw new IllegalArgumentException("Urgency must be between 1 and 5.");
            }
            this.id = id;
            this.packageData = packageData;
            this.urgency = urgency;
            this.arrivalSequence = arrivalSequence;
            this.state = "pending";
        }

        public String getId() {
            return id;
        }

        public Package getPackageData() {
            return packageData;
        }

        public Integer getDestination() {
            return packageData.getDestination();
        }

        public int getUrgency() {
            return urgency;
        }

        public int getArrivalSequence() {
            return arrivalSequence;
        }

        public String getState() {
            return state;
        }

        public String getAssignedVehicleId() {
            return assignedVehicleId;
        }
        public void changeState(String newState) {
            if ("pending".equals(state)) {
                if ("assigned".equals(newState) || "cancelled".equals(newState)) {
                    state = newState;
                    return;
                }
            } else if ("assigned".equals(state)) {
                if ("completed".equals(newState)) {
                    state = newState;
                    return;
                }
            }
            throw new IllegalArgumentException(
                "Cannot change state from " + state + " to " + newState
            );
        }

        //Assign a request to a vehicle
        public void assign(String vehicleId) {
            if (vehicleId == null || vehicleId.trim().isEmpty()) {
                throw new IllegalArgumentException("Vehicle ID cannot be empty.");
            }
            changeState("assigned");
            assignedVehicleId = vehicleId;
        }

        //Complete an assigned request
        public void complete() {
            changeState("completed");
        }
    }

    public EmergencyQueue() {
        heap = new EmergencyRequest[10];
        size = 0;
    }

    /** Binary heap operations */

    //Check if the heap is empty
    public boolean isEmpty() {
        return size == 0;
    }

    public int getSize() {
        return size;
    }

    //Get a request by array index without removing it
    public EmergencyRequest getAt(int index) {
        if (index < 0 || index >= size) {
            throw new IllegalArgumentException("Invalid heap index.");
        }
        return heap[index];
    }

    //Higher urgency first, then earlier arrival
    public boolean hasHigherPriority(EmergencyRequest first, EmergencyRequest second) {
        if (first.getUrgency() > second.getUrgency()) {
            return true;
        }
        if (first.getUrgency() == second.getUrgency()) {
            return first.getArrivalSequence() < second.getArrivalSequence();
        }
        return false;
    }

    //Swap two requests
    private void swap(int first, int second) {
        EmergencyRequest temporary = heap[first];
        heap[first] = heap[second];
        heap[second] = temporary;
    }

    //Heapify up, move a request up
    private void moveUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (!hasHigherPriority(heap[index], heap[parent])) {
                break;
            }
            swap(index, parent);
            index = parent;
        }
    }

    //Heapify down, move a request down
    private void moveDown(int index) {
        while (true) {
            int left = 2 * index + 1;
            int right = 2 * index + 2;
            int highest = index;
            
            if (left < size && hasHigherPriority(heap[left], heap[highest])) {
                highest = left;
            }
            if (right < size && hasHigherPriority(heap[right], heap[highest])) {
                highest = right;
            }
            if (highest == index) {
                break;
            }
            swap(index, highest);
            index = highest;
        }
    }

    //Find a request by ID
    public EmergencyRequest searchById(String id) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getId().equals(id)) {
                return heap[i];
            }
        }
        return null;
    }

    public boolean isPackageRequested(String packageId) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getPackageData().getId().equals(packageId)) {
                return true;
            }
        }
        return false;
    }

    //Add a pending request to the heap
    public void enqueue(EmergencyRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }
        if (searchById(request.getId()) != null) {
            throw new IllegalArgumentException("Duplicate request ID: " + request.getId());
        }

        //Double the array size when full
        if (size == heap.length) {
            EmergencyRequest[] larger = new EmergencyRequest[heap.length * 2];
            for (int i = 0; i < size; i++) {
                larger[i] = heap[i];
            }
            heap = larger;
        }
        heap[size] = request;
        size++;
        moveUp(size - 1);
    }

    //Get the first request without removing it
    public EmergencyRequest peek() {
        if (isEmpty()) {
            return null;
        }
        return heap[0];
    }

    //Remove and return the first request
    public EmergencyRequest dequeue() {
        if (isEmpty()) {
            return null;
        }
        return removeAt(0);
    }

    //Replace with the last request, then fix heap order
    private EmergencyRequest removeAt(int index) {
        EmergencyRequest request = heap[index];
        size--;
        heap[index] = heap[size];
        heap[size] = null;

        if (index < size) {
            int parent = (index - 1) / 2;
            if (index > 0 && hasHigherPriority(heap[index], heap[parent])) {
                moveUp(index);
            } else {
                moveDown(index);
            }
        }

        if (isEmpty()) {
            GlobalData.arrivalSequenceOfEmergencyRequests = 1;
        }
        
        return request;
    }

    //Remove a request by ID
    public EmergencyRequest removeById(String id) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getId().equals(id)) {
                return removeAt(i);
            }
        }
        return null;
    }

    //Cancel and remove a pending request
    public boolean cancel(String id) {
        EmergencyRequest request = searchById(id);
        if (request == null) {
            return false;
        }
        if (!"pending".equals(request.getState())) {
            return false;
        }
        removeById(id);
        request.changeState("cancelled");
        return true;
    }

    // Prints requests in priority order (higher urgency first, then earlier arrival).
    // Works on a sorted copy, so the heap itself is not changed.
    public void printQueue() {
        EmergencyRequest[] ordered = java.util.Arrays.copyOf(heap, size);
        java.util.Arrays.sort(ordered, (a, b) ->
                hasHigherPriority(a, b) ? -1 : hasHigherPriority(b, a) ? 1 : 0);

        java.util.List<String> lines = new java.util.ArrayList<>(); // null means "divider"

        for (int i = 0; i < ordered.length; i++) {
            EmergencyRequest request = ordered[i];
            Package item = request.getPackageData();
            String vehicleId = request.getAssignedVehicleId();

            String vehicle = "— not assigned";
            if (vehicleId != null) {
                var found = GlobalData.vehicleLinkedList.searchById(vehicleId);
                String name = found == null ? "(unknown vehicle)" : found.getName();
                vehicle = "[" + vehicleId + "] " + name;
            }

            if (i > 0) {
                lines.add(null);
            }
            int urgency = request.getUrgency();
            lines.add("▶ Priority " + (i + 1));
            lines.add("  Package : [" + item.getId() + "] " + item.getName());
            lines.add("  Request : [" + request.getId() + "]");
            lines.add("  Urgency : " + "★".repeat(urgency) + "☆".repeat(5 - urgency));
            lines.add("  Vehicle : " + vehicle);
            lines.add("  Arrival : " + request.getArrivalSequence());
            lines.add("  State   : " + request.getState());
        }

        if (lines.isEmpty()) {
            lines.add("(queue is empty)");
        }

        String title = "═[ EMERGENCY QUEUE ]";
        int width = title.length() + 1;
        for (String line : lines) {
            if (line != null) {
                width = Math.max(width, line.length() + 4);
            }
        }

        java.io.PrintStream out = new java.io.PrintStream(
                System.out, true, java.nio.charset.StandardCharsets.UTF_8);
        out.println("╔" + title + "═".repeat(width - title.length()) + "╗");
        for (String line : lines) {
            if (line == null) {
                out.println("╟" + "─".repeat(width) + "╢");
            } else {
                out.println("║  " + line + " ".repeat(width - 2 - line.length()) + "║");
            }
        }
        out.println("╚" + "═".repeat(width) + "╝");
    }
}