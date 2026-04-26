package model;

public class Portfolio {
    private double cash;
    private int quantityOwned;

    public Portfolio(double cash) {
        if (cash < 0) {
            throw new IllegalArgumentException("Initial cash cannot be negative.");
        }

        this.cash = cash;
        this.quantityOwned = 0;
    }

    public double getCash() {
        return cash;
    }

    public int getQuantityOwned() {
        return quantityOwned;
    }

    public boolean canBuy(double stockPrice, int quantity) {
        if (stockPrice <= 0 || quantity <= 0) {
            return false;
        }

        double totalCost = stockPrice * quantity;
        return cash >= totalCost;
    }

    public boolean buyStock(double stockPrice, int quantity) {
        if (!canBuy(stockPrice, quantity)) {
            return false;
        }

        double totalCost = stockPrice * quantity;
        cash = cash - totalCost;
        quantityOwned = quantityOwned + quantity;
        return true;
    }

    public boolean sellStock(double stockPrice, int quantity) {
        if (stockPrice <= 0 || quantity <= 0) {
            return false;
        }

        if (quantityOwned >= quantity) {
            double totalSellValue = stockPrice * quantity;
            cash = cash + totalSellValue;
            quantityOwned = quantityOwned - quantity;
            return true;
        }

        return false;
    }

    public double calculateFinalValue(double latestStockPrice) {
        return cash + (quantityOwned * latestStockPrice);
    }
}
