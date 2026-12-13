package Dispatcher;

import java.util.List;
import java.util.Scanner;

import Models.RoutineQueueu.RoutineRequest;
import Models.AuditLogger;
import Models.Package;
import Models.Vehicle;
import Models.EmergencyQueue.EmergencyRequest;
import Models.Repository.GlobalData;

public class Dispatcher {
    Scanner scanner;

    public Dispatcher() {
        this.scanner = new Scanner(System.in);
    }

    // 1 +
    private void DrawGraph() {
        System.out.print
        ( 
            """
              ╔═════════╗                         ╔═════════╗
              ║    F    ╠══════════[ 1 ]══════════╣    A    ║
              ╚═╦═══════╝                         ╚═╦═════╦═╝
                ║                                   ║     ║
                ║                                   ║     ║
              [ 2 ]   ╔════════════[ 4 ]════════════╝   [ 10 ]
                ║     ║                                   ║
                ║     ║                                   ║
              ╔═╩═════╩═╗                         ╔═══════╩═╗
              ║    C    ╠══════════[ 8 ]══════════╣    D    ║
              ╚════╦════╝                         ╚════╦════╝
                   ║                                   ║
                   ║                                   ║
                 [ 1 ]                               [ 2 ]
                   ║                                   ║
                   ║                                   ║
              ╔════╩════╗                         ╔════╩════╗
              ║    B    ║                         ║    E    ║
              ╚═════════╝                         ╚═════════╝
            """
        );

    }
    
    // private void DrawVehicles() {
    //     System.out.println
    //     (
    //         """
    //           ╔══════════════╗      ╔══════════════╗      ╔══════════════╗      ╔══════════════╗
    //           ║      V1      ╠══════╣      V2      ╠══════╣      V3      ╠══════╣      V4      ╠══════
    //           ╚══════════════╝      ╚══════════════╝      ╚══════════════╝      ╚══════════════╝
    //         """
    //     );
    // }

    // 2 +
    private void DrawVehiclesV2() {
        StringBuilder top = new StringBuilder("  ");
        StringBuilder mid = new StringBuilder("  ");
        StringBuilder status = new StringBuilder("  ");
        StringBuilder loc = new StringBuilder("  ");
        StringBuilder bot = new StringBuilder("  ");

        for (int i = 0; i < 4; i++) {
            Vehicle v = GlobalData.vehicleLinkedList.searchById("V" + (i + 1));
            String idText = center(v.getId(), 13);
            String availText = center(GlobalData.vehicleLinkedList.isAvailable(v.getId()) ? "Available" : "Unavailable", 13);
            String locText = center("Location: " + (char) ('A' + v.getCurrentLocation()), 13);

            top.append("╔═════════════╗");
            mid.append(i == 0 ? "║" : "╣").append(idText).append("╠══════");
            status.append("║").append(availText).append("║");
            loc.append("║").append(locText).append("║");
            bot.append("╚═════════════╝");

            if (i < 4 - 1) {
                top.append("      ");
                status.append("      ");
                loc.append("      ");
                bot.append("      ");
            }
        }

        System.out.println(top);
        System.out.println(mid);
        System.out.println(status);
        System.out.println(loc);
        System.out.println(bot);
    }

    private String center(String text, int width) {
        int pad = Math.max(0, width - text.length());
        int left = pad / 2;
        int right = pad - left;
        return " ".repeat(left) + text + " ".repeat(right);
    }

    // 3 +
    private void DrawPackages() {
        System.out.print
        (
            """
                                  ╔════════╗
                                  ║   P4   ║
                                  ╚═══╦════╝
                                      ║
                       ╔══════════════╩══════════════╗
                       ║                             ║
                   ╔═══╩════╗                    ╔═══╩════╗
                   ║   P2   ║                    ║   P6   ║
                   ╚═══╦════╝                    ╚═══╦════╝
                       ║                             ║
                ╔══════╩══════╗               ╔══════╩══════╗
                ║             ║               ║             ║
            ╔═══╩════╗    ╔═══╩════╗      ╔═══╩════╗    ╔═══╩════╗
            ║   P1   ║    ║   P3   ║      ║   P5   ║    ║   P7   ║
            ╚════════╝    ╚════════╝      ╚════════╝    ╚════════╝
            """
        );
    }

    // 4 +
    private void AddRoutineRequest() {
        System.out.println("Give Information About Routine Request\n");

        System.out.print("[ Routine ID (6 chars) ] ▶ ");
        String routineID = scanner.nextLine().trim();
        if (routineID.length() > 6) {
            routineID = routineID.substring(0, 6);
        }

        System.out.print("[      Package ID      ] ▶ ");
        String packageID = scanner.nextLine().trim().toUpperCase();

        Package pckg = GlobalData.binarySearchTree.search(packageID);

        if (pckg == null) {
            AuditLogger.Log("User entered a non-existing package ID for a routine request", false);
            System.out.println("\n❌ There Is No <Package> With This ID ❌ \n💡 [ Run Command <3. Show All Packages> To See All Packages ] 💡");
            return;
        }
        
        if (GlobalData.routineQueue.searchById(routineID) != null) {
            AuditLogger.Log("User entered a duplicate routine request ID: " + routineID, false);
            System.out.println("\n❌ There Already Exist <Routine Request> With This ID ❌ \n💡 [ Run Command <6. Show Routine Requests> To See Existing Routine Requests ] 💡");
            return;
        }

        if (GlobalData.routineQueue.isPackageRequested(packageID) || GlobalData.emergencyQueue.isPackageRequested(packageID)) {
            AuditLogger.Log("User tried to add requested package " + packageID + " to a new request", false);
            System.out.println("\n❌ <Package> is Already Requested With This ID ❌ \n💡 [ Run Command <6. Show Routine Requests> or <7. Show Emergency Requests> To See Information About Requests ] 💡");
            return;
        }

        RoutineRequest request = new RoutineRequest(routineID, pckg, GlobalData.arrivalSequenceOfRoutineRequests++);
        
        Vehicle availabVehicle = GlobalData.vehicleLinkedList.getAvailable();

        if (availabVehicle != null) {
            availabVehicle.setState("busy");
            request.assign(availabVehicle.getId());
        }

        GlobalData.routineQueue.enqueue(request);
        AuditLogger.Log("Routine request " + routineID + " added"
                + (availabVehicle != null ? ", assigned to " + availabVehicle.getId() : ", waiting for a vehicle"), true);
        System.out.println("\n✅ Your Routine Request Has Been Added ✅");
    }
    
    // 6 +
    private void ShowRoutineRequests() {
        GlobalData.routineQueue.printQueue();
    }

    // 5 +
    private void AddEmergencyRequest() {
        System.out.println("Give Information About Routine Request\n");

        System.out.print("[ Emergency ID (6 chars) ] ▶ ");
        String emergencyID = scanner.nextLine().trim();
        if (emergencyID.length() > 6) {
            emergencyID = emergencyID.substring(0, 6);
        }

        System.out.print("[       Package ID       ] ▶ ");
        String packageID = scanner.nextLine().trim().toUpperCase();

        System.out.print("[         Urgency        ] ▶ ");
        Integer urgency = 0;
        try {
            urgency = Integer.parseInt(scanner.nextLine().trim());
        } catch (Exception e) {
            AuditLogger.Log("Non-numeric urgency was entered", false);
            System.out.println("\n❌ The <Urgency> Must Be a Number ❌");
            return;
        }

        Package pckg = GlobalData.binarySearchTree.search(packageID);

        if (GlobalData.emergencyQueue.searchById(emergencyID) != null) {
            AuditLogger.Log("User entered a duplicate emergency request ID: " + emergencyID, false);
            System.out.println("\n❌ There Already Exists <Emergency Request> With This ID ❌ \n💡 [ Run Command <7. Show Emergency Requests> To See Existing Emergency Requests ] 💡");
            return;
        }

        if (pckg == null) {
            AuditLogger.Log("User entered a non-existing package ID for an emergency request", false);
            System.out.println("\n❌ There Is No <Package> With This ID ❌ \n💡 [ Run Command <3. Show All Packages> To See All Packages ] 💡");
            return;
        }

        if (urgency > 5 || urgency < 1) {
            AuditLogger.Log("Out-of-range urgency was entered: " + urgency, false);
            System.out.println("\n❌ The <Urgency> Must Be a Number Between 1 and 5 (Both Included) ❌");
            return;
        }

        if (GlobalData.routineQueue.isPackageRequested(packageID) || GlobalData.emergencyQueue.isPackageRequested(packageID)) {
            AuditLogger.Log("User tried to add requested package " + packageID + " to a new request", false);
            System.out.println("\n❌ <Package> is Already Requested With This ID ❌ \n💡 [ Run Command <6. Show Routine Requests> or <7. Show Emergency Requests> To See Information About Requests ] 💡");
            return;
        }

        EmergencyRequest request = new EmergencyRequest(emergencyID, pckg, urgency, GlobalData.arrivalSequenceOfEmergencyRequests++);

        Vehicle availabVehicle = GlobalData.vehicleLinkedList.getAvailable();

        if (availabVehicle != null) {
            availabVehicle.setState("busy");
            request.assign(availabVehicle.getId());
        } else {
            System.out.println("\nAll vehicles are busy right now,");
            System.out.println("Do you want to dispatch next request to assign your Emergency request?");
            System.out.println("[Y] - Yes, [N] - No");
            System.out.println("⚠️ In case of [N] or wrong input your emergency request will be discarded ⚠️\n");
            System.out.print("▶ ");

            String result = scanner.nextLine().trim().toUpperCase();

            if (!result.equals("Y")) {
                AuditLogger.Log("Emergency request " + emergencyID + " discarded: no vehicle available", false);
                System.out.println("\n🚫 Your Emergency Request Has Been Discarded 🚫");
                return;
            }

            DispatchNextRequest();
            availabVehicle = GlobalData.vehicleLinkedList.getAvailable();
            availabVehicle.setState("busy");
            request.assign(availabVehicle.getId());
        }

        GlobalData.emergencyQueue.enqueue(request);
        AuditLogger.Log("Emergency request " + emergencyID + " added, assigned to " + availabVehicle.getId(), true);
        System.out.println("\n✅ Your Emergency Request Has Been Added ✅");
    }

    // 7 +
    private void ShowEmergencyRequests() {
        GlobalData.emergencyQueue.printQueue();
    }

    // 8 +
    private void DispatchNextRequest() {
        if (GlobalData.emergencyQueue.isEmpty() && GlobalData.routineQueue.isEmpty()) {
            AuditLogger.Log("Dispatch attempted with empty queues", false);
            System.out.println("\n[ Nothing To Dispatch ]");
            return;
        }

        if (GlobalData.emergencyQueue.isEmpty()) {
            RoutineRequest request = GlobalData.routineQueue.dequeue();
            Vehicle assignedVehicle = GlobalData.vehicleLinkedList.searchById(request.getAssignedVehicleId());

            List<Integer> path = GlobalData.map.DijkstraPath(assignedVehicle.getCurrentLocation(), request.getDestination());
            Integer distance = GlobalData.map.Dijkstra(assignedVehicle.getCurrentLocation(), request.getDestination());
            assignedVehicle.setCurrentLocation(request.getDestination());
            assignedVehicle.setState("available");

            printDispatched(request.getId(), assignedVehicle, path, distance);
            AuditLogger.Log("Routine request " + request.getId() + " dispatched by " + assignedVehicle.getId(), true);
            // find request with pending state
            // assign to vehicle
            RoutineRequest newRequest = GlobalData.routineQueue.searchNextPendingRequest();

            if (newRequest != null) {
                assignedVehicle.setState("busy");
                newRequest.assign(assignedVehicle.getId());
                AuditLogger.Log("Pending request " + newRequest.getId() + " assigned to " + assignedVehicle.getId(), true);
            }

            return;
        }

        EmergencyRequest request = GlobalData.emergencyQueue.dequeue();
        Vehicle assignedVehicle = GlobalData.vehicleLinkedList.searchById(request.getAssignedVehicleId());

        List<Integer> path = GlobalData.map.DijkstraPath(assignedVehicle.getCurrentLocation(), request.getDestination());
        Integer distance = GlobalData.map.Dijkstra(assignedVehicle.getCurrentLocation(), request.getDestination());
        assignedVehicle.setCurrentLocation(request.getDestination());
        assignedVehicle.setState("available");

        printDispatched(request.getId(), assignedVehicle, path, distance);
        AuditLogger.Log("Emergency request " + request.getId() + " dispatched by " + assignedVehicle.getId(), true);

        RoutineRequest newRequest = GlobalData.routineQueue.searchNextPendingRequest();
            
        if (newRequest != null) {
            assignedVehicle.setState("busy");
            newRequest.assign(assignedVehicle.getId());
            AuditLogger.Log("Pending request " + newRequest.getId() + " assigned to " + assignedVehicle.getId(), true);
        }
    }

    private void printDispatched(String requestId, Vehicle vehicle, List<Integer> path, int distance) {
        // Vertex index to letter: 0 -> A, 1 -> B, ... 5 -> F
        StringBuilder route = new StringBuilder();
        for (int vertex : path) {
            if (route.length() > 0) {
                route.append(" ══▶ ");
            }
            route.append((char) ('A' + vertex));
        }

        String[] lines = {
            "✔ Dispatched",
            "Request ID : " + requestId,
            "Vehicle    : [" + vehicle.getId() + "] " + vehicle.getName(),
            "Route      : " + route,
            "Cost       : " + distance
        };

        String title = "═[ DISPATCH ]";
        int width = 46; // fits a 6-vertex route
        for (String line : lines) {
            width = Math.max(width, line.length() + 4); // grows for long vehicle names
        }

        java.io.PrintStream out = new java.io.PrintStream(
                System.out, true, java.nio.charset.StandardCharsets.UTF_8);
        out.println("\n╔" + title + "═".repeat(width - title.length()) + "╗");
        for (String line : lines) {
            out.println("║  " + line + " ".repeat(width - 2 - line.length()) + "║");
        }
        out.println("╚" + "═".repeat(width) + "╝");
    }

    // 9 +
    private void ShowAuditLogs() {
        AuditLogger.ShowAuditLogs();
    }
    
    public void HandleUserCommand(String ch) {
        System.out.println();
        switch (ch) {
            case "1":
                DrawGraph();
                break;
            
            case "2":
                DrawVehiclesV2();
                break;

            case "3":
                DrawPackages();
                break;

            case "4":
                AddRoutineRequest();
                break;

            case "5":
                AddEmergencyRequest();
                break;

            case "6":
                ShowRoutineRequests();
                break;

            case "7":
                ShowEmergencyRequests();
                break;

            case "8":
                DispatchNextRequest();
                break;

            case "9":
                ShowAuditLogs();
                break;
        
            default:
                System.out.println("\n❌ Enter valid Command (0-9) ❌");
                break;
        }
    }
}
