package simulator;

import java.util.ArrayList;
import java.util.List;

import model.Portfolio;
import model.PriceData;
import model.TradeSignal;
import observer.SimulationObserver;
import strategy.TradingStrategy;

public class TradingSimulator {

    private TradingStrategy strategy;
    private List<SimulationObserver> observers;

    public TradingSimulator(TradingStrategy strategy) {
        this.strategy = strategy;
        this.observers = new ArrayList<>();
    }

    public void addObserver(SimulationObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(SimulationObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(String message) {
        for (SimulationObserver observer : observers) {
            observer.update(message);
        }
    }

    public boolean runSimulation(Portfolio portfolio, List<PriceData> priceHistory, int simulationStartIndex, int quantity) {
        notifyObservers("\n===== DAILY TRANSACTION LOG =====");

        for (int i = simulationStartIndex; i < priceHistory.size(); i++) {
            PriceData today = priceHistory.get(i);
            TradeSignal signal = strategy.generateSignal(priceHistory, i);

            String action = "HOLD";

            if (signal.getSignalType() == TradeSignal.SignalType.BUY) {
                boolean bought = portfolio.buyStock(today.getClosePrice(), quantity);

                if (bought) {
                    action = "Bought " + quantity + " shares";
                } else {
                    action = "Cannot buy (insufficient cash)";
                }
            } else if (signal.getSignalType() == TradeSignal.SignalType.SELL) {
                boolean sold = portfolio.sellStock(today.getClosePrice(), quantity);

                if (sold) {
                    action = "Sold " + quantity + " shares";
                } else {
                    action = "No shares to sell";
                }
            }

            String logMessage =
                    today.getDate() +
                    " | Close: " + today.getClosePrice() +
                    " | Signal: " + signal.getSignalType() +
                    " | Action: " + action;

            notifyObservers(logMessage);
        }

        return true;
    }

    public double getLatestStockPrice(List<PriceData> priceHistory) {
        if (priceHistory == null || priceHistory.isEmpty()) {
            return 0;
        }
        return priceHistory.get(priceHistory.size() - 1).getClosePrice();
    }
}
