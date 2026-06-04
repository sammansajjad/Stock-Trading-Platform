import java.io.*;
import java.util.*;

public class StockTradingPlatform {

    static final String      DATA_FILE      = "portfolio.dat";
    static final double      STARTING_BALANCE = 10_000.0;

    static Map<String, Stock> market    = new LinkedHashMap<>();
    static Portfolio           portfolio = null;
    static Scanner             scanner   = new Scanner(System.in);

    public static void main(String[] args) {
        initMarket();
        loadPortfolio();

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║       STOCK TRADING PLATFORM         ║");
        System.out.println("╚══════════════════════════════════════╝");

        if (portfolio == null) {
            System.out.print("\n  Enter your username to start: ");
            String username = scanner.nextLine().trim();
            if (username.isEmpty()) username = "Trader";
            portfolio = new Portfolio(username, STARTING_BALANCE);
            System.out.printf("   Welcome, %s! Starting balance: $%.2f%n", username, STARTING_BALANCE);
            savePortfolio();
        } else {
            System.out.printf("\n   Welcome back, %s!%n", portfolio.username);
        }

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> showMarket();
                case 2 -> buyStock();
                case 3 -> sellStock();
                case 4 -> showPortfolio();
                case 5 -> showTransactions();
                case 6 -> simulateMarket();
                case 7 -> { System.out.println("\n  Portfolio saved. Goodbye!"); savePortfolio(); running = false; }
                default -> System.out.println("   Invalid option.\n");
            }
        }
        scanner.close();
    }

    // ── Market Init ───────────────────────────────────────────────
    static void initMarket() {
        market.put("AAPL",  new Stock("AAPL",  "Apple Inc.",           178.50));
        market.put("TSLA",  new Stock("TSLA",  "Tesla Inc.",           242.80));
        market.put("GOOGL", new Stock("GOOGL", "Alphabet Inc.",        141.20));
        market.put("MSFT",  new Stock("MSFT",  "Microsoft Corp.",      378.90));
        market.put("AMZN",  new Stock("AMZN",  "Amazon.com Inc.",      185.60));
        market.put("NVDA",  new Stock("NVDA",  "NVIDIA Corp.",         875.40));
        market.put("META",  new Stock("META",  "Meta Platforms Inc.",  512.30));
        market.put("NFLX",  new Stock("NFLX",  "Netflix Inc.",         628.10));
    }

    // ── Menu ──────────────────────────────────────────────────────
    static void printMenu() {
        System.out.println("\n──────────────────────────────────────");
        System.out.println("  1. View Market Data");
        System.out.println("  2. Buy Stock");
        System.out.println("  3. Sell Stock");
        System.out.println("  4. View Portfolio");
        System.out.println("  5. Transaction History");
        System.out.println("  6. Simulate Market (refresh prices)");
        System.out.println("  7. Save & Exit");
        System.out.println("──────────────────────────────────────");
    }

    // ── Show Market ───────────────────────────────────────────────
    static void showMarket() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                    MARKET DATA                          ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.printf( "║  %-6s %-22s %-10s %-10s %-5s ║%n",
                "Symbol", "Company", "Price", "Change", "Trend");
        System.out.println("╠══════════════════════════════════════════════════════════╣");

        for (Stock s : market.values()) {
            String changeStr = String.format("%+.2f (%+.1f%%)", s.getChange(), s.getChangePct());
            System.out.printf("║  %-6s %-22s $%-9.2f %-10s %-5s ║%n",
                    s.symbol, s.companyName, s.price, changeStr, s.getTrend());
        }
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    // ── Buy Stock ─────────────────────────────────────────────────
    static void buyStock() {
        showMarket();
        System.out.print("\n  Enter stock symbol to buy: ");
        String symbol = scanner.nextLine().trim().toUpperCase();
        Stock stock = market.get(symbol);

        if (stock == null) { System.out.println("   Stock not found."); return; }

        int qty = readInt(String.format("  Enter quantity (balance: $%.2f, price: $%.2f): ", portfolio.balance, stock.price));
        if (qty <= 0) { System.out.println("   Invalid quantity."); return; }

        double cost = stock.price * qty;
        if (cost > portfolio.balance) {
            System.out.printf("   Insufficient balance. Need $%.2f, have $%.2f%n", cost, portfolio.balance);
            return;
        }

        portfolio.buy(stock, qty);
        savePortfolio();
        System.out.printf("  Bought %d share(s) of %s at $%.2f each. Total: $%.2f%n",
                qty, symbol, stock.price, cost);
        System.out.printf("  Remaining balance: $%.2f%n", portfolio.balance);
    }

    // ── Sell Stock ────────────────────────────────────────────────
    static void sellStock() {
        if (portfolio.holdings.isEmpty()) { System.out.println("   You have no holdings to sell."); return; }

        showPortfolioHoldings();
        System.out.print("\n  Enter stock symbol to sell: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        if (!portfolio.holdings.containsKey(symbol)) { System.out.println("   You don't own this stock."); return; }

        Stock stock = market.get(symbol);
        int   owned = portfolio.holdings.get(symbol);

        int qty = readInt(String.format("  You own %d share(s). Enter quantity to sell: ", owned));
        if (qty <= 0 || qty > owned) { System.out.println("  ✗Invalid quantity."); return; }

        portfolio.sell(stock, qty);
        savePortfolio();
        System.out.printf("   Sold %d share(s) of %s at $%.2f each. Revenue: $%.2f%n",
                qty, symbol, stock.price, stock.price * qty);
        System.out.printf("  New balance: $%.2f%n", portfolio.balance);
    }

    // ── Portfolio ─────────────────────────────────────────────────
    static void showPortfolio() {
        double portfolioValue = portfolio.getPortfolioValue(market);
        double totalValue     = portfolio.getTotalValue(market);
        double profitLoss     = totalValue - STARTING_BALANCE;

        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.printf( "║  Portfolio Owner : %-38s║%n", portfolio.username);
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.printf( "║  Cash Balance    : $%-37.2f║%n", portfolio.balance);
        System.out.printf( "║  Holdings Value  : $%-37.2f║%n", portfolioValue);
        System.out.printf( "║  Total Value     : $%-37.2f║%n", totalValue);
        System.out.printf( "║  P&L vs Start    : %s$%-36.2f║%n", profitLoss >= 0 ? "+" : "", profitLoss);
        System.out.println("╠══════════════════════════════════════════════════════════╣");

        if (portfolio.holdings.isEmpty()) {
            System.out.println("║  No holdings.                                           ║");
        } else {
            System.out.printf("║  %-6s %-10s %-12s %-12s %-8s ║%n",
                    "Symbol", "Shares", "Avg Price", "Mkt Value", "P&L");
            System.out.println("╠══════════════════════════════════════════════════════════╣");
            for (Map.Entry<String, Integer> e : portfolio.holdings.entrySet()) {
                Stock  s         = market.get(e.getKey());
                int    shares    = e.getValue();
                double mktValue  = s.price * shares;
                System.out.printf("║  %-6s %-10d $%-11.2f $%-11.2f %-8s ║%n",
                        e.getKey(), shares, s.price, mktValue, s.getTrend());
            }
        }
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    static void showPortfolioHoldings() {
        System.out.println("\n  Your Holdings:");
        for (Map.Entry<String, Integer> e : portfolio.holdings.entrySet()) {
            Stock s = market.get(e.getKey());
            System.out.printf("    %-6s  %d shares @ $%.2f%n", e.getKey(), e.getValue(), s.price);
        }
    }

    // ── Transaction History ───────────────────────────────────────
    static void showTransactions() {
        if (portfolio.transactions.isEmpty()) {
            System.out.println("\n  No transactions yet.");
            return;
        }

        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║                  TRANSACTION HISTORY                     ║");
        System.out.println("╠═══════════════════════════════════════════════════════════╣");
        System.out.printf( "║  %-5s %-6s %-5s %-10s %-12s %-12s ║%n",
                "Type", "Symbol", "Qty", "Price", "Total", "Time");
        System.out.println("╠═══════════════════════════════════════════════════════════╣");

        List<Transaction> txns = portfolio.transactions;
        int start = Math.max(0, txns.size() - 15); // show last 15
        for (int i = start; i < txns.size(); i++) {
            Transaction t = txns.get(i);
            System.out.printf("║  %-5s %-6s %-5d $%-9.2f $%-11.2f %-12s ║%n",
                    t.type, t.symbol, t.quantity, t.price, t.getTotal(), t.timestamp);
        }

        System.out.println("╠═══════════════════════════════════════════════════════════╣");
        System.out.printf( "║  Total transactions: %-37d║%n", txns.size());
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
    }

    // ── Simulate Market ───────────────────────────────────────────
    static void simulateMarket() {
        System.out.println("\n  Simulating market fluctuations...");
        for (Stock s : market.values()) s.fluctuate();
        System.out.println("  ✓ Prices updated.");
        showMarket();
    }

    // ── Persistence ───────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    static void loadPortfolio() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            portfolio = (Portfolio) in.readObject();
        } catch (Exception e) {
            System.out.println("  Note: Could not load saved portfolio, starting fresh.");
        }
    }

    static void savePortfolio() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(portfolio);
        } catch (Exception e) {
            System.out.println("    Could not save portfolio: " + e.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────
    static int readInt(String prompt) {
        System.out.print(prompt);
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }
}
