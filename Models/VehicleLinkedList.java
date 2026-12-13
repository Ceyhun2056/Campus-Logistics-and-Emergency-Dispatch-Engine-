package Models;

class Node {
    Vehicle data;
    Node next;

    Node(Vehicle data) {
        this.data = data;
        this.next = null;
    }
}

public class VehicleLinkedList {
    private Node head;
    private Node tail;

    /* CRUD operations for our Linked List*/

    //Insert a new vehicle at the end of the linked list
    public void insert(Vehicle data) {
        if (data == null) {
            System.out.println("Vehicle cannot be null.");
            return;
        }

        if (searchById(data.getId()) != null) {
            System.out.println("Duplicate vehicle ID: " + data.getId());
            return;
        }

        Node newNode = new Node(data);

        if (head == null) {
            head = newNode;
        } else {
            tail.next = newNode;
        }

        tail = newNode;
    }

    //Display all vehicles in the linked list
    public void display() {
        if (head == null) {
            System.out.println("No vehicles.");
            return;
        }

        Node current = head;

        while (current != null) {
            System.out.println(
                "Vehicle Name: " + current.data.getName()
                + ", ID: " + current.data.getId()
                + ", State: " + current.data.getState()
                + ", Current Location: " + current.data.getCurrentLocation()
            );
            current = current.next;
        }
    }

    //Search for a vehicle by ID
    public Vehicle searchById(String id) {
        Node current = head;

        while (current != null) {
            if (current.data.getId().equals(id)) {
                return current.data;
            }

            current = current.next;
        }

        return null; // Return null if vehicle not found
    }

    //Delete a vehicle by ID
    public void deleteById(String id) {
        if (head == null) {
            System.out.println("Vehicle " + id + " not found.");
            return; //empty
        }

        Node current = head;
        Node previous = null;

        while (current != null && !current.data.getId().equals(id)) {
            previous = current;
            current = current.next;
        }

        // If the ID was not present in the list
        if (current == null) {
            System.out.println("Vehicle " + id + " not found.");
            return;
        }

        if (previous == null) {
            head = current.next;
        } else {
            previous.next = current.next;
        }

        if (current == tail) {
            tail = previous;
        }

        System.out.println("Vehicle " + id + " deleted.");
    }

    public boolean isAvailable(String id) {
        Vehicle vehicle = searchById(id);

        if (vehicle == null) {
            return false;
        }

        if ("available".equals(vehicle.getState())) {
            return true;
        }

        return false;
    }

    public Vehicle getAvailable() {
        Node current = head;

        while (current != null) {
            if (isAvailable(current.data.getId())) {
                return current.data;
            }

            current = current.next;
        }

        return null;
    }

    public void changeState(String id, String newState) {
        Vehicle vehicle = searchById(id);

        if (vehicle == null) {
            System.out.println("Vehicle " + id + " not found.");
            return;
        }

        if ("available".equals(newState) || "busy".equals(newState)) {
            vehicle.setState(newState);
            System.out.println("Vehicle " + id + " state changed to " + newState + ".");
        } else {
            System.out.println("State must be available or busy.");
        }
    }
}