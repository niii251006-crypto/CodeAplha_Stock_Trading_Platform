import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class StockTradingPlatform {

    // --- INNER CLASS: Represents an individual Stock ---
    static class Stock {
        private String symbol;
        private String name;
        private double price;

        public Stock(String symbol, String name, double price) {
            this.symbol = symbol;
            this.name = name;
            this.price = price;
        }

        public String getSymbol() {
            return symbol;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public void updatePrice(double percentage) {
            this.price += this.price * (percentage / 100);
            if (this.price < 1.0)
                this.price = 1.0; // Prevent stock from dropping to zero
        }
    }

    // --- INNER CLASS: Manages the user's investment portfolio ---
    static class Portfolio {
        private double cashBalance;
        private Map<String, Integer> sharesOwned;

        public Portfolio(double initialInvestment) {
            this.cashBalance = initialInvestment;
            this.sharesOwned = new HashMap<>();
        }

        public double getCashBalance() {
            return cashBalance;
        }

        public void buyStock(Stock stock, int quantity) {
            double totalCost = stock.getPrice() * quantity;
            if (totalCost > cashBalance) {
                System.out.println("\n[ERROR] Transaction failed: Insufficient funds.");
                System.out.printf("Total Cost: $%.2f | Available Cash: $%.2f\n", totalCost, cashBalance);
                return;
            }
            cashBalance -= totalCost;
            sharesOwned.put(stock.getSymbol(), sharesOwned.getOrDefault(stock.getSymbol(), 0) + quantity);
            System.out.printf("\n[SUCCESS] Bought %d shares of %s (%s) for $%.2f\n", quantity, stock.getName(),
                    stock.getSymbol(), totalCost);
        }

        public void sellStock(Stock stock, int quantity) {
            String symbol = stock.getSymbol();
            if (!sharesOwned.containsKey(symbol) || sharesOwned.get(symbol) < quantity) {
                System.out.println("\n[ERROR] Transaction failed: You do not own enough shares.");
                return;
            }

            double totalEarnings = stock.getPrice() * quantity;
            cashBalance += totalEarnings;
            sharesOwned.put(symbol, sharesOwned.get(symbol) - quantity);

            if (sharesOwned.get(symbol) == 0) {
                sharesOwned.remove(symbol);
            }
            System.out.printf("\n[SUCCESS] Sold %d shares of %s (%s) for $%.2f\n", quantity, stock.getName(),
                    stock.getSymbol(), totalEarnings);
        }

        public void displayPortfolio(Map<String, Stock> market) {
            System.out.println("\n====== YOUR PORTFOLIO ======");
            System.out.printf("Available Cash: $%.2f\n", cashBalance);
            System.out.println("----------------------------------------");
            if (sharesOwned.isEmpty()) {
                System.out.println("You do not own any stocks yet.");
            } else {
                System.out.printf("%-10s %-15s %-10s %-10s\n", "Symbol", "Shares Owned", "Curr Price", "Total Value");
                double totalPortfolioValue = cashBalance;
                for (Map.Entry<String, Integer> entry : sharesOwned.entrySet()) {
                    Stock stock = market.get(entry.getKey());
                    double value = stock.getPrice() * entry.getValue();
                    totalPortfolioValue += value;
                    System.out.printf("%-10s %-15d $%-9.2f $%-10.2f\n", stock.getSymbol(), entry.getValue(),
                            stock.getPrice(), value);
                }
                System.out.println("----------------------------------------");
                System.out.printf("Total Net Asset Value (NAV): $%.2f\n", totalPortfolioValue);
            }
            System.out.println("============================\n");
        }
    }

    // --- MAIN METHOD: App Execution Starting Point ---
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Map<String, Stock> market = new HashMap<>();
        Portfolio myPortfolio = new Portfolio(10000.00); // Starting budget: $10,000

        // Initialize Market Data
        market.put("AAPL", new Stock("AAPL", "Apple Inc.", 175.50));
        market.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.", 150.25));
        market.put("TSLA", new Stock("TSLA", "Tesla Inc.", 180.10));
        market.put("AMZN", new Stock("AMZN", "Amazon.com Inc.", 178.00));

        System.out.println("Welcome to the CodeAlpha Virtual Stock Trading Platform!");

        boolean running = true;
        while (running) {
            System.out.println("=== MAIN MENU ===");
            System.out.println("1. View Market Rates");
            System.out.println("2. View My Portfolio");
            System.out.println("3. Buy Stock");
            System.out.println("4. Sell Stock");
            System.out.println("5. Next Day (Simulate Market Shift)");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            // Input verification to handle accidental string/character entries gracefully
            if (!scanner.hasNextInt()) {
                System.out.println("\n[ERROR] Please enter a valid number from the menu.\n");
                scanner.next(); // Clear invalid input
                continue;
            }

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("\n====== CURRENT MARKET RATES ======");
                    System.out.printf("%-10s %-20s %-10s\n", "Symbol", "Company Name", "Price");
                    System.out.println("----------------------------------------------");
                    for (Stock s : market.values()) {
                        System.out.printf("%-10s %-20s $%-10.2f\n", s.getSymbol(), s.getName(), s.getPrice());
                    }
                    System.out.println("==============================================\n");
                    break;

                case 2:
                    myPortfolio.displayPortfolio(market);
                    break;

                case 3:
                    System.out.print("Enter stock ticker symbol to buy (e.g., AAPL): ");
                    String buySymbol = scanner.next().toUpperCase();
                    if (!market.containsKey(buySymbol)) {
                        System.out.println("\n[ERROR] Ticker symbol not found.\n");
                        break;
                    }
                    System.out.print("Enter quantity to buy: ");
                    if (!scanner.hasNextInt()) {
                        System.out.println("\n[ERROR] Invalid quantity.\n");
                        scanner.next();
                        break;
                    }
                    int buyQty = scanner.nextInt();
                    myPortfolio.buyStock(market.get(buySymbol), buyQty);
                    break;

                case 4:
                    System.out.print("Enter stock ticker symbol to sell: ");
                    String sellSymbol = scanner.next().toUpperCase();
                    if (!market.containsKey(sellSymbol)) {
                        System.out.println("\n[ERROR] Ticker symbol not found.\n");
                        break;
                    }
                    System.out.print("Enter quantity to sell: ");
                    if (!scanner.hasNextInt()) {
                        System.out.println("\n[ERROR] Invalid quantity.\n");
                        scanner.next();
                        break;
                    }
                    int sellQty = scanner.nextInt();
                    myPortfolio.sellStock(market.get(sellSymbol), sellQty);
                    break;

                case 5:
                    System.out.println("\n[INFO] Simulating market shifts for the next day...");
                    for (Stock s : market.values()) {
                        double change = (Math.random() * 10) - 5; // Price fluctuates randomly between -5% and +5%
                        s.updatePrice(change);
                    }
                    System.out.println("[INFO] Market prices updated successfully.\n");
                    break;

                case 6:
                    running = false;
                    System.out.println("\nThank you for using the Virtual Trading Platform. Happy investing!");
                    break;

                default:
                    System.out.println("\n[ERROR] Invalid choice. Please pick between 1 and 6.\n");
            }
        }
        scanner.close();
    }
}