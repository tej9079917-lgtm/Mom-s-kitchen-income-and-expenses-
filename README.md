# Mom's Kitchen (Android)

An Android application built with Kotlin, Jetpack Compose, Material Design 3, and Room for managing restaurant daily sales, expenditure, customer credit tabs, monthly profit analytics, and real-time Google Sheets synchronization.

## Features

- **Home Dashboard**: Live daily net balance summary (`Profitable` / `Deficit`), today's sales and expenditure totals, quick-action shortcuts, top unpaid customer tabs with one-tap settlement, and recent transactions.
- **Sales & Expenditure**: Full transaction history with `All`, `Sales`, and `Expenses` filters, quick-menu auto-fill presets (with editable dish catalog), categorized expenses (`Ingredients`, `Gas & Fuel`, `Staff Wages`, `Utilities & Rent`, `Packaging & Other`), date picker, and deletion.
- **Customer Balances (Credit Book)**: Outstanding tab banner, search by customer or dish, `All` / `Unpaid` / `Paid` filters, partial payment recording, and full-payment settlement (which automatically logs a corresponding sale entry).
- **Monthly Analytics**: Month/year selector with automatic earnings, expenditure, net profit, profit margin percentage, transaction counts, and expense breakdown by category.
- **Google Sheets Sync & CSV Export**: Startup bi-directional merge sync, manual push/pull against a Google Apps Script Web App URL, live sheet viewer shortcut, and local CSV backup export via Android share sheet.