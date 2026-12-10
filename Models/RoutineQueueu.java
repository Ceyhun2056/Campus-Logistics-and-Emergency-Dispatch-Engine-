package Models;

public class RoutineQueueu {
    private Node front;
    private Node rear;
    
    public static class RoutineRequest {
        private String id;
        private Package packageData;
        private int arrivalSequence;
        private String state; //pending or assigned or completed or cancelled
        private String assignedVehicleId;

        public RoutineRequest(String id, Package packageData, int arrivalSequence) {
            if (id == null || id.trim().isEmpty()) {
                throw new IllegalArgumentException("Request ID cannot be empty.");
            }

            if (packageData == null) {
                throw new IllegalArgumentException(
                    "A routine request must reference a package."
                );
            }

            this.id = id;
            this.packageData = packageData;
            this.arrivalSequence = arrivalSequence;
            this.state = "pending";
        }

        public String getId() {
            return id;
        }

        public Package getPackageData() {
            return packageData;
        }

        public String getDestination() {
            return packageData.getDestination();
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

        //Change state only when the transition is allowed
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

        //Assign a pending request to a vehicle
        public void assign(String vehicleId) {
            if (vehicleId == null || vehicleId.trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Vehicle ID cannot be empty."
                );
            }

            changeState("assigned");
            assignedVehicleId = vehicleId;
        }

        //Complete an assigned request
        public void complete() {
            changeState("completed");
        }
    }

    //Node class for the linked list implementation of the queue
    private class Node {
        RoutineRequest data;
        Node next;

        Node(RoutineRequest data) {
            this.data = data;
        }
    }

    /** CRUD operations for our custom FIFO queue */

    //Check whether the queue is empty
    public boolean isEmpty() {
        return front == null;
    }

    //Search for a pending request by ID
    public RoutineRequest searchById(String id) {
        Node current = front;

        while (current != null) {
            if (current.data.getId().equals(id)) {
                return current.data;
            }
            current = current.next;
        }

        return null;
    }

    //Add a pending request at the rear of the queue
    public void enqueue(RoutineRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null.");
        }

        if (!"pending".equals(request.getState())) {
            throw new IllegalArgumentException(
                "Only pending requests can enter the queue."
            );
        }

        if (searchById(request.getId()) != null) {
            throw new IllegalArgumentException(
                "Duplicate request ID: " + request.getId()
            );
        }

        Node newNode = new Node(request);

        if (isEmpty()) {
            front = newNode;
        } else {
            rear.next = newNode;
        }
        rear = newNode;
    }

    //Inspect the first request without removing it
    public RoutineRequest peek() {
        if (isEmpty()) {
            return null;
        }

        return front.data;
    }

    //Remove and return the first request
    public RoutineRequest dequeue() {
        if (isEmpty()) {
            return null;
        }

        RoutineRequest request = front.data;
        front = front.next;

        if (front == null) {
            rear = null;
        }

        return request;
    }

    //Remove a selected request without changing the order of others
    public RoutineRequest removeById(String id) {
        Node current = front;
        Node previous = null;

        while (current != null && !current.data.getId().equals(id)) {
            previous = current;
            current = current.next;
        }

        if (current == null) {
            return null;
        }

        if (previous == null) {
            front = current.next;
        } else {
            previous.next = current.next;
        }

        if (current == rear) {
            rear = previous;
        }

        return current.data;
    }

    //Cancel and remove a pending request
    public boolean cancel(String id) {
        RoutineRequest request = searchById(id);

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

    //Display pending requests in arrival order
    public void display() {
        if (isEmpty()) {
            System.out.println("No pending routine requests.");
            return;
        }

        Node current = front;

        while (current != null) {
            RoutineRequest request = current.data;

            System.out.println(
                "Request ID: " + request.getId()
                + ", Package ID: " + request.getPackageData().getId()
                + ", Destination: " + request.getDestination()
                + ", Arrival: " + request.getArrivalSequence()
                + ", State: " + request.getState()
            );

            current = current.next;
        }

}
}