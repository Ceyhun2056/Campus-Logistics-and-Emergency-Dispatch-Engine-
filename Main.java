import Dispatcher.Dispatcher;
import Models.Package;
import Models.Vehicle;
import Models.Repository.GlobalData;
import View.View;

public class Main {
    public static void main(String[] args) {
        // Initialization of Map, Vehicles, Dispatcher, etc.
        Dispatcher dispatcher = new Dispatcher();

        // Map - Undirected Weighted Graph
        GlobalData.map.AddEdge(0, 2, 4); // A - C
        GlobalData.map.AddEdge(0, 3, 10); // A - D
        GlobalData.map.AddEdge(0, 5, 1); // A - L
        GlobalData.map.AddEdge(1, 2, 1); // B - C
        GlobalData.map.AddEdge(2, 3, 8); // C - D
        GlobalData.map.AddEdge(2, 5, 2); // C - L
        GlobalData.map.AddEdge(3, 4, 2); // D - E

        // Packages - Binary Search Tree
        // GlobalData.binarySearchTree.insertBalancedFromSortedList(new Package[] {
        //     new Package("Package 1", "P1", 4),
        //     new Package("Package 2", "P2", 2),
        //     new Package("Package 3", "P3", 3),
        //     new Package("Package 4", "P4", 5),
        //     new Package("Package 5", "P5", 1),
        //     new Package("Package 6", "P6", 2),
        //     new Package("Package 7", "P7", 0),
        // });

        GlobalData.binarySearchTree.insert(new Package("Package 1", "P01", 4));
        GlobalData.binarySearchTree.insert(new Package("Package 2", "P02", 2));
        GlobalData.binarySearchTree.insert(new Package("Package 3", "P03", 3));
        GlobalData.binarySearchTree.insert(new Package("Package 4", "P04", 5));
        GlobalData.binarySearchTree.insert(new Package("Package 5", "P05", 1));
        GlobalData.binarySearchTree.insert(new Package("Package 6", "P06", 2));
        GlobalData.binarySearchTree.insert(new Package("Package 7", "P07", 0));

        // Vehicles - Linked List
        GlobalData.vehicleLinkedList.insert(new Vehicle("Vehicle 1", "V1", "available", 0));
        GlobalData.vehicleLinkedList.insert(new Vehicle("Vehicle 2", "V2", "available", 3));
        GlobalData.vehicleLinkedList.insert(new Vehicle("Vehicle 3", "V3", "available", 5));
        GlobalData.vehicleLinkedList.insert(new Vehicle("Vehicle 4", "V4", "available", 2));

        // Terminal View
        View view = new View(dispatcher);
        view.ShowView();
    }
}
