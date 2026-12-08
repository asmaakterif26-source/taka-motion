# Changelog — Taka Motion

## Offline Hardening, Financial Clarity & Core Upgrades

### Added
- **Calendar Accounts View (`Transactions -> Calendar`)**: Interactive month calendar grid with day indicators (`Income`, `Expense`, `Net`, `Bill due`), daily breakdown cards, month summary strip, and proper leap-year (`Feb 29`) / short-month (`day 31`) handling.
- **Profit Graphs & Analytics (`Statistics`)**: Dedicated **Week (7 days)**, **Month (31 days)**, and **Year (12 months)** diverging Profit/Loss bar charts with an overlaid golden cumulative net balance line, Profit Highlights strip, Income vs Expense trend chart, and Category Donut breakdown.
- **Automatic Financial Tools Integration**:
  - **Loan EMI Calculator**: Live monthly EMI, total interest, total payable, **Log 1 EMI Expense** button, and **Auto-Pay Monthly EMI** scheduler.
  - **Discount, VAT & Profit Calculator**: Live 3-tab calculations with **Log Final Price as Expense**, **Log VAT Amount**, and **Log Profit as Income** actions.
  - **Recurring Transactions**: Automatic due rule execution on launch and foreground resume, **Run Due Now**, and **Review Auto-Added** confirmation list.
- **Recycle Bin (30-Day Soft Delete)**: Deleted transactions, budgets, bills, goals, recurring rules, and Dena/Paona entries stay recoverable for 30 days with 1-tap restore, permanent delete, and automatic purge after 30 days.
- **Check My Data Integrity Tool**: On-demand ledger, goal, budget, and bill consistency audit with automatic orphaned-field repair.
- **Built-in User Guide, Contextual `?` Help & Coach Marks**: Searchable **Guide** in Smart Tools Hub (Overview, 7-Step Daily Habit, Mistakes & Fixes, Tool Tutorials with deep links), per-screen `?` topic help sheets, and a 5-step replayable first-run coach walkthrough.
- **3-Tier Visual Effects & Auto FPS Guard**: `Full`, `Balanced`, and `Off` visual modes plus automatic downgrade if frame pacing drops below target.
- **Hardened Security & Resiliency**: 5-attempt exponential PIN lockout (`30s` / `1m` / `5m` / `15m`), `FLAG_SECURE` window protection while PIN lock is active, typed `"RESET"` confirmation before full wipe, 7-day rolling JSON auto-backups in internal storage, and crash-log recovery banner.
- **Clean `৳0` Start & Optional Sample Data**: Fresh installs start at `৳0.00` with explicit opt-in **Load Sample Data** and **Remove Sample Data** controls.

### Removed
- Removed all online/AI/payment-simulation/non-core modules to keep the app 100% offline, focused, and clutter-free:
  - AI assistant, chat, and voice input (`RECORD_AUDIO` permission removed)
  - Send Money, Receive Money, and Transfer History
  - Split Bill, Currency Converter, Subscription Tracker, Financial Health Score, Zakat Calculator, and Gold/Vori Calculator
