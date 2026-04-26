package strategy;

import java.util.List;
import model.PriceData;
import model.TradeSignal;

public class MACDStrategy implements TradingStrategy {

    private static final int SHORT_PERIOD = 12;
    private static final int LONG_PERIOD = 26;
    private static final int SIGNAL_PERIOD = 9;

    @Override
    public String getStrategyName() {
        return "MACD Strategy";
    }

    @Override
    public TradeSignal generateSignal(List<PriceData> priceHistory, int currentIndex) {
        if (currentIndex < LONG_PERIOD + SIGNAL_PERIOD - 2) {
            return new TradeSignal(TradeSignal.SignalType.HOLD, "Not enough data for MACD");
        }

        double currentMacd = calculateMacd(priceHistory, currentIndex);
        double previousMacd = calculateMacd(priceHistory, currentIndex - 1);

        double currentSignal = calculateSignalLine(priceHistory, currentIndex);
        double previousSignal = calculateSignalLine(priceHistory, currentIndex - 1);

        if (previousMacd <= previousSignal && currentMacd > currentSignal) {
            return new TradeSignal(
                    TradeSignal.SignalType.BUY,
                    "MACD crossed above signal line"
            );
        } else if (previousMacd >= previousSignal && currentMacd < currentSignal) {
            return new TradeSignal(
                    TradeSignal.SignalType.SELL,
                    "MACD crossed below signal line"
            );
        } else {
            return new TradeSignal(
                    TradeSignal.SignalType.HOLD,
                    "No MACD crossover"
            );
        }
    }

    private double calculateMacd(List<PriceData> priceHistory, int currentIndex) {
        double shortEma = calculateEma(priceHistory, currentIndex, SHORT_PERIOD);
        double longEma = calculateEma(priceHistory, currentIndex, LONG_PERIOD);
        return shortEma - longEma;
    }

    private double calculateSignalLine(List<PriceData> priceHistory, int currentIndex) {
        double macdSum = 0;
        int startIndex = currentIndex - SIGNAL_PERIOD + 1;

        for (int i = startIndex; i <= currentIndex; i++) {
            macdSum += calculateMacd(priceHistory, i);
        }

        return macdSum / SIGNAL_PERIOD;
    }

    private double calculateEma(List<PriceData> priceHistory, int currentIndex, int period) {
        double multiplier = 2.0 / (period + 1.0);
        int startIndex = currentIndex - period + 1;
        double ema = priceHistory.get(startIndex).getClosePrice();

        for (int i = startIndex + 1; i <= currentIndex; i++) {
            double price = priceHistory.get(i).getClosePrice();
            ema = ((price - ema) * multiplier) + ema;
        }

        return ema;
    }
}
