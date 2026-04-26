package strategy;

import java.util.List;
import model.PriceData;
import model.TradeSignal;

public class RSIStrategy implements TradingStrategy {

    private static final int PERIOD = 14;
    private static final double OVERSOLD = 30.0;
    private static final double OVERBOUGHT = 70.0;

    @Override
    public String getStrategyName() {
        return "RSI Strategy";
    }

    @Override
    public TradeSignal generateSignal(List<PriceData> priceHistory, int currentIndex) {
        if (currentIndex < PERIOD) {
            return new TradeSignal(TradeSignal.SignalType.HOLD, "Not enough data for RSI");
        }

        double gainSum = 0;
        double lossSum = 0;

        for (int i = currentIndex - PERIOD + 1; i <= currentIndex; i++) {
            double currentPrice = priceHistory.get(i).getClosePrice();
            double previousPrice = priceHistory.get(i - 1).getClosePrice();
            double change = currentPrice - previousPrice;

            if (change > 0) {
                gainSum += change;
            } else {
                lossSum += Math.abs(change);
            }
        }

        double averageGain = gainSum / PERIOD;
        double averageLoss = lossSum / PERIOD;

        double rsi;
        if (averageLoss == 0) {
            rsi = 100.0;
        } else {
            double rs = averageGain / averageLoss;
            rsi = 100.0 - (100.0 / (1.0 + rs));
        }

        if (rsi < OVERSOLD) {
            return new TradeSignal(TradeSignal.SignalType.BUY, "RSI below 30 (" + formatValue(rsi) + ")");
        } else if (rsi > OVERBOUGHT) {
            return new TradeSignal(TradeSignal.SignalType.SELL, "RSI above 70 (" + formatValue(rsi) + ")");
        } else {
            return new TradeSignal(TradeSignal.SignalType.HOLD, "RSI neutral (" + formatValue(rsi) + ")");
        }
    }

    private String formatValue(double value) {
        return String.format("%.2f", value);
    }
}
