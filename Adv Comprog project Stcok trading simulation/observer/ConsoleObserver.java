package observer;

public class ConsoleObserver implements SimulationObserver {

    @Override
    public void update(String message) {
        System.out.println(message);
    }
}
