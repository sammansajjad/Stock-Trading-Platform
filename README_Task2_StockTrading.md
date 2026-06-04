# 📈 Task 2: Stock Trading Platform

A console-based Java stock trading simulator with real OOP design. Buy and sell stocks, track your portfolio performance, simulate live market fluctuations, and persist your data between sessions.

---

## 🚀 Features

- 📊 **Live market display** — 8 real stocks with price, change, and trend arrows
- 💰 **Buy & Sell** — Purchase or sell shares with balance checks
- 📁 **Portfolio tracker** — View holdings, market value, and P&L vs starting balance
- 🔄 **Market simulation** — Randomized price fluctuations (±4%) on demand
- 📜 **Transaction history** — Full log of all buys and sells with timestamps
- 💾 **File persistence** — Portfolio saved to `portfolio.dat` via Java serialization
- ✗ Input validation — Insufficient balance, invalid quantity, unowned stocks

---

## 📁 Project Structure

```
task2/
├── Models.java                 # OOP models: Stock, Transaction, Portfolio
├── StockTradingPlatform.java   # Main app: menu, market, trading, persistence
└── portfolio.dat               # Auto-generated save file
```

---

## 🛠️ How to Run

### Requirements
- Java 11 or higher

### Compile & Run

```bash
javac Models.java StockTradingPlatform.java
java StockTradingPlatform
```

On first run you'll be asked for a username and given **$10,000** starting balance. Your portfolio auto-saves on exit.

---

## 🎮 Sample Session

```
╔══════════════════════════════════════╗
║       STOCK TRADING PLATFORM         ║
╚══════════════════════════════════════╝

  Enter your username to start: Ali
  ✓ Welcome, Ali! Starting balance: $10000.00

──────────────────────────────────────
  1. View Market Data
  2. Buy Stock
  ...

║  AAPL   Apple Inc.            $178.50   +0.00 (+0.0%)  ─    ║
║  TSLA   Tesla Inc.            $242.80   +0.00 (+0.0%)  ─    ║
...

  Enter stock symbol to buy: NVDA
  Enter quantity: 5
  ✓ Bought 5 share(s) of NVDA at $875.40. Total: $4377.00
  Remaining balance: $5623.00
```

---

## 🧠 OOP Design

### `Stock`
Holds symbol, company name, current price, previous price. Methods: `getChange()`, `getChangePct()`, `getTrend()`, `fluctuate()`.

### `Transaction`
Records each buy/sell: type, symbol, quantity, price, timestamp.

### `Portfolio`
Tracks the user's cash balance, holdings (`Map<String, Integer>`), and transaction list. Methods: `buy()`, `sell()`, `getPortfolioValue()`, `getTotalValue()`.

All three classes implement `Serializable` for file persistence.

---

## 💹 Available Stocks

| Symbol | Company             | Starting Price |
|--------|---------------------|----------------|
| AAPL   | Apple Inc.          | $178.50        |
| TSLA   | Tesla Inc.          | $242.80        |
| GOOGL  | Alphabet Inc.       | $141.20        |
| MSFT   | Microsoft Corp.     | $378.90        |
| AMZN   | Amazon.com Inc.     | $185.60        |
| NVDA   | NVIDIA Corp.        | $875.40        |
| META   | Meta Platforms Inc. | $512.30        |
| NFLX   | Netflix Inc.        | $628.10        |

---

## ⚙️ Technologies Used

| Technology              | Purpose                            |
|-------------------------|------------------------------------|
| Java 11+                | Core language                      |
| OOP (Classes)           | Stock, Transaction, Portfolio models|
| ArrayList / LinkedHashMap| Holdings and transaction storage   |
| Java Serialization      | Persistent portfolio file (I/O)    |
| Scanner                 | Console input                      |
| LocalDateTime           | Transaction timestamps             |

---

## 🔮 Possible Improvements

- Fetch real-time prices via a stock API (e.g. Alpha Vantage)
- Add a GUI using Java Swing
- Add stop-loss / limit orders
- Export transaction history to CSV
- Add multiple user accounts

---

## 📄 License

Open source — free to use for learning purposes.
