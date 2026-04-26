package observer;

public class PerformanceTrackerObserver implements SimulationObserver {

    private int buySignals;
    private int sellSignals;
    private int holdSignals;
    private int successfulBuys;
    private int failedBuys;
    private int successfulSells;
    private int failedSells;

    @Override
    public void update(String message) {

        if (message.contains("Signal: BUY")) buySignals++;
        else if (message.contains("Signal: SELL")) sellSignals++;
        else if (message.contains("Signal: HOLD")) holdSignals++;

        if (message.contains("Action: Bought")) successfulBuys++;
        else if (message.contains("Action: Cannot buy")) failedBuys++;
        else if (message.contains("Action: Sold")) successfulSells++;
        else if (message.contains("Action: No shares to sell")) failedSells++;
    }

    public void printSummary() {
        System.out.println("\n===== OBSERVER PERFORMANCE TRACKER =====");
        System.out.println("BUY Signals: " + buySignals);
        System.out.println("SELL Signals: " + sellSignals);
        System.out.println("HOLD Signals: " + holdSignals);
        System.out.println("Successful Buys: " + successfulBuys);
        System.out.println("Failed Buys: " + failedBuys);
        System.out.println("Successful Sells: " + successfulSells);
        System.out.println("Failed Sells: " + failedSells);
    }
}
