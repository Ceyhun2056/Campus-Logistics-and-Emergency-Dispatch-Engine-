package Models.Repository;

import Models.BinarySearchTree;
import Models.EmergencyQueue;
import Models.RoutineQueueu;
import Models.UndirectedWeightedGraph;
import Models.VehicleLinkedList;

public class GlobalData {
    public static EmergencyQueue emergencyQueue = new EmergencyQueue();
    public static RoutineQueueu routineQueue = new RoutineQueueu();
    public static BinarySearchTree binarySearchTree = new BinarySearchTree();
    public static VehicleLinkedList vehicleLinkedList = new VehicleLinkedList();
    public static UndirectedWeightedGraph map = new UndirectedWeightedGraph(6);

    public static Integer arrivalSequenceOfRoutineRequests = 1;
    public static Integer arrivalSequenceOfEmergencyRequests = 1;
}
