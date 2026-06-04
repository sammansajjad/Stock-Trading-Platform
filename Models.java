import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// ── MODELS ────────────────────────────────────────────────────────

class Stock implements Serializable {
    private static final long serialVersionUID = 1L;
    String symbol;
    String companyName;
    double price;
    double previousPrice;

    Stock(String symbol, String companyName, double price) {
        this.symbol        = symbol;
        this.companyName   = companyName;
        this.price         = price;
        this.previousPrice = price;
    }

    double getChange()    { return price - previousPrice; }
    double getChangePct() { return previousPrice == 0 ? 0 : (getChange() / previousPrice) * 100; }

    String getTrend() {
        if (getChange() > 0)  return "▲";
        if (getChange() < 0)  return "▼";
        return "─";
    }

    // Simulate price fluctuation
    void fluctuate() {
        previousPrice = price;
        double change = (Math.random() - 0.48) * price * 0.04; // ±4% max
        price = Math.max(0.01, price + change);
    }
}

class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    String type;   // BUY or SELL
    String symbol;
    int    quantity;
    double price;
    String timestamp;

    Transaction(String type, String symbol, int quantity, double price) {
        this.type      = type;
        this.symbol    = symbol;
        this.quantity  = quantity;
        this.price     = price;
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    double getTotal() { return quantity * price; }
}

class Portfolio implements Serializable {
    private static final long serialVersionUID = 1L;
    String              username;
    double              balance;
    Map<String, Integer>      holdings     = new LinkedHashMap<>();
    List<Transaction>         transactions = new ArrayList<>();

    Portfolio(String username, double initialBalance) {
        this.username = username;
        this.balance  = initialBalance;
    }

    void buy(Stock stock, int qty) {
        double cost = stock.price * qty;
        balance -= cost;
        holdings.merge(stock.symbol, qty, Integer::sum);
        transactions.add(new Transaction("BUY", stock.symbol, qty, stock.price));
    }

    void sell(Stock stock, int qty) {
        double revenue = stock.price * qty;
        balance += revenue;
        holdings.merge(stock.symbol, -qty, Integer::sum);
        if (holdings.get(stock.symbol) == 0) holdings.remove(stock.symbol);
        transactions.add(new Transaction("SELL", stock.symbol, qty, stock.price));
    }

    double getPortfolioValue(Map<String, Stock> market) {
        double total = 0;
        for (Map.Entry<String, Integer> e : holdings.entrySet()) {
            Stock s = market.get(e.getKey());
            if (s != null) total += s.price * e.getValue();
        }
        return total;
    }

    double getTotalValue(Map<String, Stock> market) {
        return balance + getPortfolioValue(market);
    }
}
