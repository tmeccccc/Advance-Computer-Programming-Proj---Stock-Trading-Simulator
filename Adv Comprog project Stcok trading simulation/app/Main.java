package app;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        boolean keepRunning = true;

        String filePath = chooseDataFile();
        int simulationYear = 2025;
        int warmupDays = 60;

        SimulationFacade facade = new SimulationFacade();

        while (keepRunning) {
            clearTerminal();

            System.out.println("===== STOCK TRADING STRATEGY SIMULATOR =====");
            System.out.println("This program simulates daily stock trading using 2025 stock data.");
            System.out.println("It also loads earlier historical data so indicators can warm up before trading starts.");
            System.out.println();
            System.out.println("===== HOW TO USE THIS PROGRAM =====");
            System.out.println("1. Enter your initial deposit amount.");
            System.out.println("2. Choose one stock from the available list.");
            System.out.println("3. Enter the quantity of shares to trade.");
            System.out.println("4. Select the start and end month for the simulation.");
            System.out.println("5. Choose a trading strategy.");
            System.out.println("6. The simulator uses earlier history to calculate indicators more accurately.");
            System.out.println("7. At the end, a performance report will be shown.");
            System.out.println("=============================================");
            System.out.println();
            System.out.println("Using CSV file: " + filePath);
            System.out.println();

            List<String> stockNames = facade.getAvailableStocks(filePath);

            if (stockNames.isEmpty()) {
                System.out.println("No stock columns found in CSV file.");
                break;
            }

            double initialCash = readPositiveDouble(input, "Enter initial deposit ($): ");

            System.out.println("\nChoose stock:");
            for (int i = 0; i < stockNames.size(); i++) {
                System.out.println((i + 1) + ". " + stockNames.get(i));
            }

            int stockChoice = readIntInRange(input, "Enter choice: ", 1, stockNames.size());
            String stockName = stockNames.get(stockChoice - 1);

            int quantity = readPositiveInt(input, "Enter quantity of stock: ");

            int startMonth = readIntInRange(input, "Enter start month (1-12): ", 1, 12);
            int endMonth = readIntInRange(input, "Enter end month (1-12): ", 1, 12);

            if (startMonth > endMonth) {
                System.out.println("Invalid month range. Start month must be less than or equal to end month.");
                keepRunning = askRestartOption(input);
                continue;
            }

            System.out.println("\nChoose strategy:");
            System.out.println("1. movingAverage");
            System.out.println("2. rsi");
            System.out.println("3. momentum");
            System.out.println("4. macd");
            System.out.println("5. bollingerBand");
            int strategyChoice = readIntInRange(input, "Enter choice: ", 1, 5);

            String strategyName;

            switch (strategyChoice) {
                case 1:
                    strategyName = "movingAverage";
                    break;
                case 2:
                    strategyName = "rsi";
                    break;
                case 3:
                    strategyName = "momentum";
                    break;
                case 4:
                    strategyName = "macd";
                    break;
                case 5:
                    strategyName = "bollingerBand";
                    break;
                default:
                    System.out.println("Invalid strategy choice.");
                    keepRunning = askRestartOption(input);
                    continue;
            }

            facade.runSimulation(
                    filePath,
                    stockName,
                    initialCash,
                    quantity,
                    simulationYear,
                    startMonth,
                    endMonth,
                    warmupDays,
                    strategyName
            );

            keepRunning = askRestartOption(input);
        }

        System.out.println("Program ended.");
        input.close();
    }

    private static String chooseDataFile() {
        String fullHistoryFile = "data/tech_stocks_2025_full.csv";
        String fallbackFile = "data/tech_stocks_2024_2025_with_history.csv";

        java.io.File preferred = new java.io.File(fullHistoryFile);
        if (preferred.exists()) {
            return fullHistoryFile;
        }

        return fallbackFile;
    }

    private static double readPositiveDouble(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!input.hasNextDouble()) {
                System.out.println("Invalid input. Please enter a number.");
                input.next();
                continue;
            }

            double value = input.nextDouble();

            if (value <= 0) {
                System.out.println("Value must be greater than 0.");
                continue;
            }

            return value;
        }
    }

    private static int readPositiveInt(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!input.hasNextInt()) {
                System.out.println("Invalid input. Please enter a whole number.");
                input.next();
                continue;
            }

            int value = input.nextInt();

            if (value <= 0) {
                System.out.println("Value must be greater than 0.");
                continue;
            }

            return value;
        }
    }

    private static int readIntInRange(Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            if (!input.hasNextInt()) {
                System.out.println("Invalid input. Please enter a whole number.");
                input.next();
                continue;
            }

            int value = input.nextInt();

            if (value < min || value > max) {
                System.out.println("Please enter a number between " + min + " and " + max + ".");
                continue;
            }

            return value;
        }
    }

    private static boolean askRestartOption(Scanner input) {
        while (true) {
            System.out.println("\nChoose next action:");
            System.out.println("1. End simulation");
            System.out.println("2. Start new simulation");
            System.out.print("Enter choice: ");

            if (!input.hasNextInt()) {
                System.out.println("Invalid input. Please enter 1 or 2.");
                input.next();
                continue;
            }

            int choice = input.nextInt();

            if (choice == 1) {
                return false;
            } else if (choice == 2) {
                return true;
            } else {
                System.out.println("Invalid choice. Please enter 1 or 2.");
            }
        }
    }

    private static void clearTerminal() {
        for (int i = 0; i < 40; i++) {
            System.out.println();
        }
    }
}
