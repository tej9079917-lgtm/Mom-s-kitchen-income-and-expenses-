# Mom's Kitchen — Android & Windows Restaurant Manager

A cross-platform restaurant management suite built for **Android** (Kotlin, Jetpack Compose, Material 3, Room) and **Windows Desktop** (standalone offline app + Electron `.exe` via GitHub Actions) sharing real-time **Google Sheets** synchronization.

## Features

- **Home Dashboard**: Live daily net balance (`Profitable` / `Deficit`), today's sales and expenditure totals, quick-action shortcuts, top unpaid customer tabs with one-tap settlement, and time-stamped recent transactions.
- **Multi-Item Order Cart & Pre-Confirmation Calculator**: Tap Quick Menu dishes or add custom items into a live order cart with quantity steppers, instant grand total calculation, optional cash tendered input with quick-bill shortcuts, and automatic **Change Due** (or shortfall) display before confirming a sale.
- **Sales Timing**: Every sale automatically captures the current clock time (editable via a time picker), displays formatted timestamps across Dashboard and Transactions, exports a `Time` column in CSV backups, and syncs `time` to Google Sheets.
- **Sales & Expenditure**: Full history with `All`, `Sales`, and `Expenses` filters, editable Quick Menu catalog, categorized expenses (`Ingredients`, `Gas & Fuel`, `Staff Wages`, `Utilities & Rent`, `Packaging & Other`), date picker, and deletion.
- **Customer Balances (Credit Book)**: Outstanding tab banner, search by customer or dish, `All` / `Unpaid` / `Paid` filters, partial payment recording, and full-payment settlement (which automatically logs a time-stamped sale).
- **Monthly Analytics**: Month/year selector with automatic total earnings, expenditure, net profit, profit margin percentage, transaction counts, and expense breakdown by category.
- **Google Sheets Sync & CSV Backup**: Bi-directional startup merge sync, manual push/pull against your Google Apps Script Web App URL, live sheet viewer shortcut, and CSV backup export.

## Running on Windows

### Option 1: Instant Offline Desktop App (No Install Required)
1. Open the `windows/` folder on your Windows PC.
2. Double-click **`Start-Moms-Kitchen.bat`** to launch Mom's Kitchen in a standalone desktop window (or open `windows/index.html` in Microsoft Edge / Chrome).

### Option 2: Windows Installer & Portable `.exe` (GitHub Actions)
1. Push this repository to GitHub.
2. Open the **Actions** tab → **Build Windows Desktop (.exe)** → **Run workflow** (or push a `v*` tag to attach the `.exe` files directly to a GitHub Release).
3. Download `MomsKitchen-Windows-EXE` from the workflow artifacts (includes both the NSIS Setup installer and Portable `.exe`).