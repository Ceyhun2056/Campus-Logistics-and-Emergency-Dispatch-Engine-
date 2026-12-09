import Dispatcher.Dispatcher;
import View.View;

public class Main {
    public static void main(String[] args) {
        // Initialization of Map, Vehicles, Dispatcher, etc.
        Dispatcher dispatcher = new Dispatcher();

        // Terminal View
        View view = new View(dispatcher);
        view.ShowView();
    }
}
