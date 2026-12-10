package Models;

public class EmergencyQueue {
    private EmergencyRequest[] heap;
    private int size;

    public static class EmergencyRequest {
        private String id;
        private String destination;
        private int urgency;
        private int arrivalSequence;
        private String state; //pending or assigned or completed or cancelled
        private String assignedVehicleId;

        public EmergencyRequest(String id, String destination, int urgency, int arrivalSequence) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Request ID cannot be empty.");
            }
            if (destination == null || destination.trim().isEmpty()) {
                throw new IllegalArgumentException("Destination cannot be empty.");
            }
            if (urgency < 1 || urgency > 5) {
                throw new IllegalArgumentException("Urgency must be between 1 and 5.");
            }
            this.id = id;
            this.destination = destination;
            this.urgency = urgency;
            this.arrivalSequence = arrivalSequence;
            this.state = "pending";
        }

        public String getId() {
            return id;
        }

        public String getDestination() {
            return destination;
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

        //Pending request to a vehicle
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

    /** Operations for our custom binary heap */

    //Check whether the heap is empty
    public boolean isEmpty() {
        return size == 0;
    }

    public int getSize() {
        return size;
    }

    //Inspect an entry without removing it; array order is not priority order
    public EmergencyRequest getAt(int index) {
        if (index < 0 || index >= size) {
            throw new IllegalArgumentException("Invalid heap index.");
        }
        return heap[index];
    }

    //Higher urgency comes first; equal urgency uses earlier arrival
    public boolean hasHigherPriority(EmergencyRequest first, EmergencyRequest second) {
        if (first.getUrgency() > second.getUrgency()) {
            return true;
        }
        if (first.getUrgency() == second.getUrgency()) {
            return first.getArrivalSequence() < second.getArrivalSequence();
        }
        return false;
    }

    //Exchange two requests in the heap
    private void swap(int first, int second) {
        EmergencyRequest temporary = heap[first];
        heap[first] = heap[second];
        heap[second] = temporary;
    }

    //Heapify, moveup a request until it is in the correct position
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

    //Heapify, movedown a request until it is in the correct position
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

    //Search for a pending request by ID
    public EmergencyRequest searchById(String id) {
        for (int i = 0; i < size; i++) {
            if (heap[i].getId().equals(id)) {
                return heap[i];
            }
        }
        return null;
    }

    //Insert a pending request and restore heap order
    public void enqueue(EmergencyRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }
        if (!"pending".equals(request.getState())) {
            throw new IllegalArgumentException("Only pending requests can enter the heap.");
        }
        if (searchById(request.getId()) != null) {
            throw new IllegalArgumentException("Duplicate request ID: " + request.getId());
        }

        //Create a larger array when the current array is full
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

    //Inspect the highest-priority request without removing it
    public EmergencyRequest peek() {
        if (isEmpty()) {
            return null;
        }
        return heap[0];
    }

    //Remove and return the highest-priority request
    public EmergencyRequest dequeue() {
        if (isEmpty()) {
            return null;
        }
        return removeAt(0);
    }

    //Replace a removed entry with the last entry and restore heap order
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
        return request;
    }

    //Remove a selected request while keeping the heap valid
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

    //Display pending requests in heap array order, not dispatch order
    public void display() {
        if (isEmpty()) {
            System.out.println("No pending emergency requests.");
            return;
        }
        for (int i = 0; i < size; i++) {
            EmergencyRequest request = heap[i];
            System.out.println(
                "Request ID: " + request.getId()
                + ", Destination: " + request.getDestination()
                + ", Urgency: " + request.getUrgency()
                + ", Arrival: " + request.getArrivalSequence()
                + ", State: " + request.getState()
            );
        }
    }
}
