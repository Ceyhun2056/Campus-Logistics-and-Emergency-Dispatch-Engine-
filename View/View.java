package View;

import java.io.IOException;
import java.util.Scanner;

import Dispatcher.Dispatcher;

public class View {
    Scanner scanner;
    Dispatcher dispatcher;

    public View(Dispatcher dispatcher) {
        this.dispatcher = dispatcher;
        this.scanner = new Scanner(System.in);
    }

    private void ClearConsole() {
        try {
            new ProcessBuilder("clear")
              .inheritIO()
              .start()
              .waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public void ShowView() {
        while (true) {
            System.out.println(
            """ 
            ---------- Campus Logistics and Emergency Dispatch Engine ----------
            1. Show University Map
            2. Show All Vehicles
            3. Show All Packages
            4. Add Routine Request
            5. Add Emergency Request
            6. Show Routine Requests
            7. Show Emergency Requests
            8. Dispatch Next Request
            9. Show All Logs
            10. Plan Service Windows
            0. Exit
            """);

            System.out.print("Select a command (0-10) ▶ ");

            String userCommand = this.scanner.nextLine().trim();

            if ("0".equals(userCommand)) return;

            dispatcher.HandleUserCommand(userCommand);

            System.out.println("\nPress Enter key to continue...");

            this.scanner.nextLine();

            this.ClearConsole();
        }
    }
}
