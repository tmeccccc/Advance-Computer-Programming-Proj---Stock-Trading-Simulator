package app;

import data.MarketDataLoader;
import factory.StrategyFactory;
import model.Portfolio;
import model.PriceData;
import observer.ConsoleObserver;
import observer.PerformanceTrackerObserver;
import report.PerformanceReport;
import simulator.TradingSimulator;
import strategy.TradingStrategy;

import java.util.List;

public class SimulationFacade {

    private MarketDataLoader loader;
    private PerformanceReport report;

    public SimulationFacade() {
        this.loader = new MarketDataLoader();
        this.report = new PerformanceReport();
    }

    public List<String> getAvailableStocks(String filePath) {
        return loader.getStockNames(filePath);
    }

    public boolean runSimulation(String filePath,
                                 String stockName,
                                 double initialCash,
                                 int quantity,
                                 int simulationYear,
                                 int startMonth,
                                 int endMonth,
                                 int warmupDays,
                                 String strategyName) {

        if (initialCash <= 0) {
            System.out.println("Initial deposit must be greater than 0.");
            return false;
        }

        if (quantity <= 0) {
            System.out.println("Quantity must be greater than 0.");
            return false;
        }

        TradingStrategy strategy = StrategyFactory.createStrategy(strategyName);

        if (strategy == null) {
            System.out.println("Invalid strategy choice.");
            return false;
        }

        Portfolio portfolio = new Portfolio(initialCash);

        List<PriceData> allData = loader.loadData(filePath, stockName);
        int simulationStartIndex = loader.findStartIndex(allData, simulationYear, startMonth);
        int simulationEndIndex = loader.findEndIndex(allData, simulationYear, endMonth);

        if (simulationStartIndex == -1 || simulationEndIndex == -1 || simulationStartIndex > simulationEndIndex) {
            System.out.println("No data found in selected month range.");
            return false;
        }

        int historyStartIndex = Math.max(0, simulationStartIndex - warmupDays);
        List<PriceData> historyWithWarmup = loader.getDataSlice(allData, historyStartIndex, simulationEndIndex);
        int relativeSimulationStartIndex = simulationStartIndex - historyStartIndex;

        System.out.println("\nSelected Year: " + simulationYear);
        System.out.println("Selected Stock: " + stockName);
        System.out.println("Selected Strategy: " + strategy.getStrategyName());
        System.out.println("Selected Trade Quantity: " + quantity + " shares per trade");
        System.out.println("Indicator Warm-up Days Used: " + relativeSimulationStartIndex);

        TradingSimulator simulator = new TradingSimulator(strategy);

        ConsoleObserver consoleObserver = new ConsoleObserver();
        PerformanceTrackerObserver trackerObserver = new PerformanceTrackerObserver();

        simulator.addObserver(consoleObserver);
        simulator.addObserver(trackerObserver);

        boolean success = simulator.runSimulation(portfolio, historyWithWarmup, relativeSimulationStartIndex, quantity);

        if (success) {
            trackerObserver.printSummary();

            double latestStockPrice = simulator.getLatestStockPrice(historyWithWarmup);

            report.printReport(
                    stockName,
                    quantity,
                    initialCash,
                    portfolio,
                    latestStockPrice,
                    simulationYear
            );
        }

        return success;
    }
}
