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
            System.out.println(" ---------- Campus Logistics and Emergency Dispatch Engine ----------");
            System.out.println("1. Show University Map");
            System.out.println("2. Show All Vehicles");
            System.out.println("3. Show All Packages");
            System.out.println("4. Add Routine Request");
            System.out.println("5. Add Emergency Request");
            System.out.println("6. Show All Requests");
            System.out.println("7. Process Next Request");
            System.out.println("8. -------------");
            System.out.println("9. Show All Logs");
            System.out.println("0. Exit");
            System.out.print("Select a command (0-9): ");

            String userCommand = this.scanner.nextLine().trim();

            if ("0".equals(userCommand)) return;

            dispatcher.HandleUserCommand(userCommand);

            System.out.println("Press Enter key to continue...");

            try {
                System.in.read();
            } catch (IOException e) {
                e.printStackTrace();
            }

            this.ClearConsole();
        }
    }
}
