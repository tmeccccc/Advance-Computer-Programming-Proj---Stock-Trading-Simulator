package strategy;

import java.util.List;
import model.PriceData;
import model.TradeSignal;

public class BollingerBandStrategy implements TradingStrategy {

    private static final int PERIOD = 20;
    private static final double STANDARD_DEVIATION_MULTIPLIER = 2.0;

    @Override
    public String getStrategyName() {
        return "Bollinger Band Strategy";
    }

    @Override
    public TradeSignal generateSignal(List<PriceData> priceHistory, int currentIndex) {
        if (currentIndex < PERIOD - 1) {
            return new TradeSignal(TradeSignal.SignalType.HOLD, "Not enough data for Bollinger Bands");
        }

        double movingAverage = calculateMovingAverage(priceHistory, currentIndex, PERIOD);
        double standardDeviation = calculateStandardDeviation(priceHistory, currentIndex, PERIOD, movingAverage);

        double upperBand = movingAverage + (STANDARD_DEVIATION_MULTIPLIER * standardDeviation);
        double lowerBand = movingAverage - (STANDARD_DEVIATION_MULTIPLIER * standardDeviation);
        double currentPrice = priceHistory.get(currentIndex).getClosePrice();

        if (currentPrice < lowerBand) {
            return new TradeSignal(TradeSignal.SignalType.BUY, "Price below lower Bollinger Band");
        } else if (currentPrice > upperBand) {
            return new TradeSignal(TradeSignal.SignalType.SELL, "Price above upper Bollinger Band");
        } else {
            return new TradeSignal(TradeSignal.SignalType.HOLD, "Price inside Bollinger Bands");
        }
    }

    private double calculateMovingAverage(List<PriceData> priceHistory, int currentIndex, int period) {
        double sum = 0;

        for (int i = currentIndex - period + 1; i <= currentIndex; i++) {
            sum += priceHistory.get(i).getClosePrice();
        }

        return sum / period;
    }

    private double calculateStandardDeviation(List<PriceData> priceHistory, int currentIndex, int period, double movingAverage) {
        double sumSquaredDifference = 0;

        for (int i = currentIndex - period + 1; i <= currentIndex; i++) {
            double price = priceHistory.get(i).getClosePrice();
            double difference = price - movingAverage;
            sumSquaredDifference += difference * difference;
        }

        double variance = sumSquaredDifference / period;
        return Math.sqrt(variance);
    }
}
