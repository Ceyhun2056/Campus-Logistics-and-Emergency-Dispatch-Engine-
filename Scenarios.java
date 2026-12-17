import Models.*;
import Models.Package;
import Models.Repository.GlobalData;
import Models.RoutineQueueu.RoutineRequest;
import Models.EmergencyQueue.EmergencyRequest;
import Dispatcher.Dispatcher;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class Scenarios {

    //Start each scenario with fresh simulation data
    static void reset() {
        GlobalData.binarySearchTree = new BinarySearchTree();
        GlobalData.vehicleLinkedList = new VehicleLinkedList();
        GlobalData.routineQueue = new RoutineQueueu();
        GlobalData.emergencyQueue = new EmergencyQueue();
        GlobalData.map = new UndirectedWeightedGraph(4);

        GlobalData.arrivalSequenceOfRoutineRequests = 1;
        GlobalData.arrivalSequenceOfEmergencyRequests = 1;
    }

    //Create a package for a scenario
    static Package parcel(String id, int destination) {
        return new Package(id, id, destination);
    }

    //Provide keyboard input to the dispatcher
    static Dispatcher input(String text) {
        System.setIn(
            new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8))
        );

        return new Dispatcher();
    }

    //Create the reference map: A=0, B=1, C=2, D=3
    static void referenceMap() {
        GlobalData.map.AddEdge(0, 1, 2);
        GlobalData.map.AddEdge(1, 2, 3);
        GlobalData.map.AddEdge(0, 2, 8);
        GlobalData.map.AddEdge(2, 3, 2);
        GlobalData.map.AddEdge(1, 3, 7);
    }

    //01: Package insertion, lookup, duplicates and deletion
    static String scenario01() {
        reset();

        BinarySearchTree tree = GlobalData.binarySearchTree;

        tree.delete("missing");
        boolean empty = tree.search("missing") == null;

        Package original = parcel("P2", 2);

        tree.insert(original);
        tree.insert(parcel("P1", 1));
        tree.insert(parcel("P3", 3));
        tree.insert(parcel("P2", 0));

        boolean duplicate = tree.search("P2") == original;

        //Delete a node with two children
        tree.delete("P2");

        boolean twoChildren =
            tree.search("P2") == null
            && tree.search("P1") != null
            && tree.search("P3") != null;

        //Delete a node with one child
        tree.delete("P3");

        boolean oneChild =
            tree.search("P1") != null
            && tree.search("P3") == null;

        //Delete the last leaf
        tree.delete("P1");

        return empty + ","
            + duplicate + ","
            + twoChildren + ","
            + oneChild + ","
            + (tree.getRoot() == null);
    }

    //02: Vehicle insertion, duplicates, state updates and deletion
    static String scenario02() {
        reset();

        VehicleLinkedList list = GlobalData.vehicleLinkedList;
        Vehicle first = new Vehicle("First", "V1", "available", 0);

        list.insert(first);
        list.insert(new Vehicle("Duplicate", "V1", "available", 1));

        boolean duplicate = list.searchById("V1") == first;

        list.changeState("V1", "busy");
        boolean busy = !list.isAvailable("V1");

        list.insert(new Vehicle("Second", "V2", "available", 1));
        list.deleteById("V2");

        list.insert(new Vehicle("Third", "V3", "available", 2));
        boolean append = list.searchById("V3") != null;

        list.deleteById("V1");
        list.deleteById("V3");

        list.insert(new Vehicle("Fourth", "V4", "available", 0));

        return duplicate + ","
            + busy + ","
            + append + ","
            + list.getAvailable().getId().equals("V4");
    }

    //03: Routine FIFO, cancellation, duplicates and empty operations
    static String scenario03() {
        reset();

        RoutineQueueu queue = GlobalData.routineQueue;

        RoutineRequest r1 =
            new RoutineRequest("R1", parcel("P1", 1), 1);

        RoutineRequest r2 =
            new RoutineRequest("R2", parcel("P2", 2), 2);

        queue.enqueue(r1);
        queue.enqueue(r2);
        queue.enqueue(new RoutineRequest("R3", parcel("P3", 3), 3));

        boolean duplicate = false;

        try {
            queue.enqueue(new RoutineRequest("R1", parcel("P4", 0), 4));
        } catch (IllegalArgumentException e) {
            duplicate = true;
        }

        boolean peek = queue.peek() == r1;

        boolean cancel =
            queue.cancel("R2")
            && r2.getState().equals("cancelled");

        String order =
            queue.dequeue().getId() + ","
            + queue.dequeue().getId();

        boolean empty =
            queue.dequeue() == null
            && queue.peek() == null;

        return order + ","
            + peek + ","
            + cancel + ","
            + duplicate + ","
            + empty;
    }

    //04: Emergency priorities, arrival ties, cancellation and resizing
    static String scenario04() {
        reset();

        EmergencyQueue queue = GlobalData.emergencyQueue;

        queue.enqueue(
            new EmergencyRequest("LOW", parcel("P1", 1), 1, 1)
        );
        queue.enqueue(
            new EmergencyRequest("LATE", parcel("P2", 1), 5, 3)
        );
        queue.enqueue(
            new EmergencyRequest("EARLY", parcel("P3", 1), 5, 2)
        );
        queue.enqueue(
            new EmergencyRequest("CANCEL", parcel("P4", 1), 4, 4)
        );

        boolean cancel = queue.cancel("CANCEL");

        String order =
            queue.dequeue().getId() + ","
            + queue.dequeue().getId() + ","
            + queue.dequeue().getId();

        boolean empty =
            queue.peek() == null
            && queue.dequeue() == null;

        //Insert more than the initial heap capacity
        for (int i = 0; i < 12; i++) {
            queue.enqueue(
                new EmergencyRequest("E" + i, parcel("P" + i, 1), 2, i)
            );
        }

        boolean resized = true;

        for (int i = 0; i < 12; i++) {
            if (!queue.dequeue().getId().equals("E" + i)) {
                resized = false;
            }
        }

        return order + ","
            + cancel + ","
            + empty + ","
            + resized;
    }

    //05: Shortest route, unreachable destination and same-vertex cost
    static String scenario05() {
        reset();
        referenceMap();

        String path = GlobalData.map.DijkstraPath(0, 3).toString();
        int cost = GlobalData.map.Dijkstra(0, 3);

        UndirectedWeightedGraph disconnected =
            new UndirectedWeightedGraph(3);

        disconnected.AddEdge(0, 1, 2);

        //Check the graph validation and zero-cost roads.
        boolean negativeRejected = false;
        try {
            disconnected.AddEdge(0, 1, -1);
        } catch (IllegalArgumentException e) {
            negativeRejected = true;
        }
        boolean invalidVertex = false;
        try {
            disconnected.Dijkstra(-1, 2);
        } catch (IllegalArgumentException e) {
            invalidVertex = true;
        }
        boolean invalidSize = false;
        try {
            new UndirectedWeightedGraph(0);
        } catch (IllegalArgumentException e) {
            invalidSize = true;
        }
        UndirectedWeightedGraph zeroRoad = new UndirectedWeightedGraph(3);
        zeroRoad.AddEdge(0, 1, 0);
        zeroRoad.AddEdge(1, 2, 2);
        boolean zeroWorks = zeroRoad.Dijkstra(0, 2) == 2
            && zeroRoad.DijkstraPath(0, 2).toString().equals("[0, 1, 2]");
        Integer[][] copy = zeroRoad.GetAdjacencyMatrix();
        copy[0][1] = -10;
        boolean protectedMatrix = zeroRoad.Dijkstra(0, 2) == 2;

        return path + ","
            + cost + ","
            + disconnected.Dijkstra(0, 2) + ","
            + disconnected.DijkstraPath(0, 2).isEmpty() + ","
            + disconnected.Dijkstra(0, 0) + ","
            + negativeRejected + "," + invalidVertex + "," + invalidSize + ","
            + zeroWorks + "," + protectedMatrix;
    }

    //06: Check LL, RR, LR and RL insertion rotations
    static String scenario06() {
        reset();

        String[][] orders = {
            {"P3", "P2", "P1"},
            {"P1", "P2", "P3"},
            {"P3", "P1", "P2"},
            {"P1", "P3", "P2"}
        };

        String result = "";

        for (int i = 0; i < orders.length; i++) {
            BinarySearchTree tree = new BinarySearchTree();

            for (int j = 0; j < orders[i].length; j++) {
                tree.insert(parcel(orders[i][j], 0));
            }

            boolean balanced =
                tree.isBalanced()
                && tree.getRoot().getPackageData().getId().equals("P2")
                && tree.getRoot().getLeft()
                    .getPackageData().getId().equals("P1")
                && tree.getRoot().getRight()
                    .getPackageData().getId().equals("P3");

            if (i > 0) {
                result += ",";
            }

            result += balanced;
        }

        return result;
    }

    //07: Check the current dispatcher submission and processing behavior
    //Current implementation assigns on submission and moves/frees on command 8
    static String scenario07() {
        reset();
        referenceMap();
        Vehicle v1 = new Vehicle("First", "V1", "available", 0);
        Vehicle v2 = new Vehicle("Second", "V2", "available", 0);
        GlobalData.vehicleLinkedList.insert(v1);
        GlobalData.vehicleLinkedList.insert(v2);
        GlobalData.binarySearchTree.insert(parcel("P1", 2));
        GlobalData.binarySearchTree.insert(parcel("P2", 3));
        Dispatcher dispatcher = input("R1\nP1\nE1\nP2\n5\n");
        dispatcher.HandleUserCommand("4");
        dispatcher.HandleUserCommand("5");
        RoutineRequest routine = GlobalData.routineQueue.searchById("R1");
        EmergencyRequest emergency = GlobalData.emergencyQueue.searchById("E1");
        boolean submitted = routine != null && emergency != null
            && "V1".equals(routine.getAssignedVehicleId())
            && "V2".equals(emergency.getAssignedVehicleId())
            && routine.getState().equals("assigned") && emergency.getState().equals("assigned");
        dispatcher.HandleUserCommand("8");
        boolean emergencyFirst = GlobalData.emergencyQueue.isEmpty()
            && GlobalData.routineQueue.peek() == routine
            && v2.getCurrentLocation() == 3 && v2.getState().equals("available");
        dispatcher.HandleUserCommand("8");
        boolean routineNext = GlobalData.routineQueue.isEmpty()
            && v1.getCurrentLocation() == 2 && v1.getState().equals("available");
        dispatcher.HandleUserCommand("8");
        return submitted + "," + emergencyFirst + "," + routineNext;
    }

    //08: Dispatcher validation and audit messages
    static String scenario08() {
        reset();

        GlobalData.binarySearchTree.insert(parcel("P1", 1));
        GlobalData.binarySearchTree.insert(parcel("P2", 2));

        GlobalData.vehicleLinkedList.insert(
            new Vehicle("Van", "V1", "available", 0)
        );

        Dispatcher dispatcher = input(
            "R1\nP1\n"
            + "R1\nP2\n"
            + "R2\nMISSING\n"
            + "E1\nP2\n9\n"
            + "E2\nP2\nabc\n"
            + "R3\nP1\n"
        );

        dispatcher.HandleUserCommand("4");

        RoutineRequest original =
            GlobalData.routineQueue.searchById("R1");

        dispatcher.HandleUserCommand("4"); //Duplicate routine ID
        dispatcher.HandleUserCommand("4"); //Missing package
        dispatcher.HandleUserCommand("5"); //Invalid urgency
        dispatcher.HandleUserCommand("5"); //Non-numeric urgency
        dispatcher.HandleUserCommand("4"); //Already-requested package

        boolean duplicate =
            original != null
            && GlobalData.routineQueue.searchById("R1") == original;

        boolean rejected =
            GlobalData.routineQueue.searchById("R2") == null
            && GlobalData.routineQueue.searchById("R3") == null
            && GlobalData.emergencyQueue.isEmpty();

        //Capture the audit display so its messages can be checked
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream previous = System.out;

        try {
            System.setOut(
                new PrintStream(bytes, true, StandardCharsets.UTF_8)
            );

            dispatcher.HandleUserCommand("9");
        } finally {
            System.setOut(previous);
        }

        String log = bytes.toString(StandardCharsets.UTF_8);

        boolean audit =
            log.contains("Routine request R1 added")
            && log.contains("duplicate routine request ID: R1")
            && log.contains("non-existing package ID")
            && log.contains("Out-of-range urgency")
            && log.contains("Non-numeric urgency")
            && log.contains("requested package P1");

        bytes.reset();
        try {
            System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));
            dispatcher.HandleUserCommand("9");
        } finally {
            System.setOut(previous);
        }
        boolean deterministic = log.equals(bytes.toString(StandardCharsets.UTF_8))
            && log.contains("EVENT") && !log.contains("TIME");

        return duplicate + ","
            + rejected + ","
            + audit + "," + deterministic;
    }

    //09: Request transitions and cancellation restrictions
    static String scenario09() {
        reset();

        RoutineRequest routine =
            new RoutineRequest("R1", parcel("P1", 1), 1);

        EmergencyRequest emergency =
            new EmergencyRequest("E1", parcel("P2", 2), 5, 2);

        GlobalData.routineQueue.enqueue(routine);
        GlobalData.emergencyQueue.enqueue(emergency);

        boolean illegalRoutine = false;
        boolean illegalEmergency = false;

        try {
            routine.complete();
        } catch (IllegalArgumentException e) {
            illegalRoutine = true;
        }

        try {
            emergency.complete();
        } catch (IllegalArgumentException e) {
            illegalEmergency = true;
        }

        routine.assign("V1");
        emergency.assign("V2");

        boolean cancellationRejected =
            !GlobalData.routineQueue.cancel("R1")
            && !GlobalData.emergencyQueue.cancel("E1");

        routine.complete();
        emergency.complete();

        boolean completed =
            routine.getState().equals("completed")
            && emergency.getState().equals("completed");

        boolean backwards = false;

        try {
            routine.changeState("pending");
        } catch (IllegalArgumentException e) {
            backwards = true;
        }

        return illegalRoutine + ","
            + illegalEmergency + ","
            + cancellationRejected + ","
            + completed + ","
            + backwards;
    }

    //10: B-4 selection, touching endpoints, ties and invalid windows
    static String scenario10() {
        ServiceWindow[] windows = {
            new ServiceWindow("A", 0, 6),
            new ServiceWindow("B", 1, 3),
            new ServiceWindow("C", 3, 5),
            new ServiceWindow("D", 5, 7)
        };

        ServiceWindow[] result =
            new ServiceWindowScheduler(windows).selectServiceWindows();

        String order = "";

        for (int i = 0; i < result.length; i++) {
            order += result[i].getId();
        }

        ServiceWindow[] ties = {
            new ServiceWindow("FIRST", 1, 3),
            new ServiceWindow("SECOND", 0, 3)
        };

        boolean stable =
            new ServiceWindowScheduler(ties)
                .selectServiceWindows()[0]
                .getId().equals("FIRST");

        boolean empty =
            new ServiceWindowScheduler(new ServiceWindow[0])
                .selectServiceWindows().length == 0;

        boolean duplicate = false;

        try {
            new ServiceWindowScheduler(new ServiceWindow[] {
                new ServiceWindow("X", 0, 1),
                new ServiceWindow("X", 1, 2)
            });
        } catch (IllegalArgumentException e) {
            duplicate = true;
        }

        boolean invalid = false;

        try {
            new ServiceWindow("BAD", 3, 2);
        } catch (IllegalArgumentException e) {
            invalid = true;
        }

        return order + ","
            + stable + ","
            + empty + ","
            + duplicate + ","
            + invalid;
    }

    public static void main(String[] args) {
        String[] names = {
            "Package tree operations",
            "Vehicle roster operations",
            "Routine FIFO and cancellation",
            "Emergency priority, ties and resizing",
            "Routing and graph validation",
            "AVL insertion rotations",
            "Current dispatcher request processing",
            "Dispatcher validation and audit messages",
            "Request states and cancellation rules",
            "B-4 greedy service windows"
        };

        //Each expected string matches the observations returned by its scenario.
        String[] expected = {
            "true,true,true,true,true",
            "true,true,true,true",
            "R1,R3,true,true,true,true",
            "EARLY,LATE,LOW,true,true,true",
            "[0, 1, 2, 3],7,-1,true,0,true,true,true,true,true",
            "true,true,true,true",
            "true,true,true",
            "true,true,true,true",
            "true,true,true,true,true",
            "BCD,true,true,true,true"
        };

        int passed = 0;
        InputStream originalInput = System.in;

        //Run every scenario, even when an earlier one fails.
        for (int number = 1; number <= 10; number++) {
            String actual;
            try {
                switch (number) {
                    case 1: actual = scenario01(); break;
                    case 2: actual = scenario02(); break;
                    case 3: actual = scenario03(); break;
                    case 4: actual = scenario04(); break;
                    case 5: actual = scenario05(); break;
                    case 6: actual = scenario06(); break;
                    case 7: actual = scenario07(); break;
                    case 8: actual = scenario08(); break;
                    case 9: actual = scenario09(); break;
                    case 10: actual = scenario10(); break;
                    default: actual = "Unknown scenario";
                }
            } catch (Exception e) {
                actual = "ERROR: " + e;
            } finally {
                //Restore keyboard input after a scenario supplies simulated input.
                System.setIn(originalInput);
            }

            String id = String.format("%02d", number);
            //Keep this line compatible with the optional PowerShell runner.
            System.out.println("RESULT|" + id + "|" + actual);

            if (expected[number - 1].equals(actual)) {
                passed++;
                System.out.println("PASS " + id + " " + names[number - 1]);
            } else {
                System.out.println("FAIL " + id + " " + names[number - 1]);
                System.out.println("  Expected: " + expected[number - 1]);
                System.out.println("  Actual:   " + actual);
            }
        }

        System.out.println("\n" + passed + "/10 scenarios passed.");
        //A failed test gives a nonzero exit code, even without a script.
        if (passed != 10) {
            System.exit(1);
        }
    }
}