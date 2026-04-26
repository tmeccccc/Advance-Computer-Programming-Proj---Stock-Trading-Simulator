package factory;

import strategy.BollingerBandStrategy;
import strategy.MACDStrategy;
import strategy.MovingAverageStrategy;
import strategy.MomentumStrategy;
import strategy.RSIStrategy;
import strategy.TradingStrategy;

public class StrategyFactory {

    public static TradingStrategy createStrategy(String strategyName) {
        if (strategyName.equalsIgnoreCase("movingAverage")) {
            return new MovingAverageStrategy();
        } else if (strategyName.equalsIgnoreCase("rsi")) {
            return new RSIStrategy();
        } else if (strategyName.equalsIgnoreCase("momentum")) {
            return new MomentumStrategy();
        } else if (strategyName.equalsIgnoreCase("macd")) {
            return new MACDStrategy();
        } else if (strategyName.equalsIgnoreCase("bollingerBand")) {
            return new BollingerBandStrategy();
        }

        throw new IllegalArgumentException("Invalid strategy name");
    }
}
