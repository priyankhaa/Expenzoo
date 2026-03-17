# 💰 FinanceApp — Smart Profile-Based Financial Management System
### College Android Project | Java + Android Studio + Room SQLite

---

## 📋 Project Overview

A multi-user Android financial management application that adapts to different user lifestyles through financial profile templates. Built in Java for Android Studio.

---

## ✅ Features Implemented

| Feature | Status |
|---|---|
| Multi-user login/register | ✅ |
| Profile-based account setup (5 profiles) | ✅ |
| Daily income/expense logging | ✅ |
| Built-in calculator (evaluates expressions) | ✅ |
| Account management (Add/Edit/Delete) | ✅ |
| Month-wise transaction filter | ✅ |
| Pie chart statistics (MPAndroidChart) | ✅ |
| Daily reminder notifications | ✅ |
| Reminder time picker | ✅ |
| Data isolation between users | ✅ |
| Room SQLite database | ✅ |

---

## 📁 Project Structure

```
app/src/main/java/com/financeapp/
│
├── activities/
│   ├── LoginActivity.java          ← Login screen
│   ├── RegisterActivity.java       ← Registration + profile selection
│   ├── DashboardActivity.java      ← Main dashboard
│   ├── AddTransactionActivity.java ← Add income/expense (with calculator)
│   ├── AccountsActivity.java       ← Manage accounts
│   ├── TransactionsActivity.java   ← Month-wise history
│   ├── StatsActivity.java          ← Pie chart analytics
│   └── SettingsActivity.java       ← Reminder settings
│
├── models/
│   ├── User.java                   ← User entity (Room)
│   ├── Account.java                ← Account entity
│   └── Transaction.java            ← Transaction entity
│
├── dao/
│   ├── UserDao.java                ← User database queries
│   ├── AccountDao.java             ← Account queries
│   └── TransactionDao.java         ← Transaction queries + aggregations
│
├── database/
│   └── AppDatabase.java            ← Room database singleton
│
├── adapters/
│   ├── TransactionAdapter.java     ← RecyclerView for transactions
│   └── AccountAdapter.java         ← RecyclerView for accounts
│
├── receivers/
│   └── ReminderReceiver.java       ← Daily notification BroadcastReceiver
│
└── utils/
    ├── SessionManager.java         ← SharedPreferences login session
    ├── ProfileSetupUtil.java       ← Creates accounts/categories by profile
    └── CalculatorUtil.java         ← Math expression evaluator
```

---

## ⚙️ Setup Instructions

### Step 1: Open in Android Studio
1. Open Android Studio
2. Select **"Open an Existing Project"**
3. Navigate to the `FinanceApp` folder and open it

### Step 2: Sync Gradle
- Click **"Sync Now"** when prompted
- Wait for all dependencies to download

### Step 3: Add JitPack to repositories
Make sure `settings.gradle` contains:
```gradle
maven { url 'https://jitpack.io' }
```
This is required for MPAndroidChart (pie charts).

### Step 4: Run
- Connect an Android device or start an emulator (API 24+)
- Click the ▶ **Run** button

---

## 📦 Dependencies

```gradle
// Room Database (SQLite ORM)
implementation "androidx.room:room-runtime:2.6.1"
annotationProcessor "androidx.room:room-compiler:2.6.1"

// MPAndroidChart (Pie Charts)
implementation 'com.github.PhilJay:MPAndroidChart:v3.1.0'

// Material Design
implementation 'com.google.android.material:material:1.11.0'
```

---

## 👤 Financial Profiles & Auto-Created Accounts

| Profile | Auto-Created Accounts |
|---|---|
| **Student** | Pocket Money Wallet, Savings Account, Emergency Fund |
| **Businessman** | Business Current Account, Cash Counter, Business Savings, Investment |
| **IT Professional** | Salary Account, Savings Account, Investment Account, Credit Card |
| **Freelancer** | Main Wallet, Project Account, Savings Account |
| **Homemaker** | Household Wallet, Savings Account, Emergency Fund |

---

## 🧮 Built-in Calculator

When entering an amount, users can type math expressions:
- `2000 + 500 - 300` → **2200**
- `150 * 3` → **450**
- `4500 / 2` → **2250**

The result is shown live below the input field before saving.

---

## 📊 Statistics Page

- **Pie Chart 1**: Income vs Expense (current/selected month)
- **Pie Chart 2**: Expense breakdown by category

---

## 🔔 Daily Reminder System

- Users can enable/disable the daily reminder in Settings
- Users can pick a custom reminder time (default: 20:00)
- If no transaction is logged by reminder time → notification is sent
- Tapping notification opens AddTransactionActivity directly

---

## 🗃️ Database Schema

```
users        (id, username, password, email, profile, reminderEnabled, reminderTime)
accounts     (id, userId, name, type, balance, currency)
transactions (id, userId, accountId, type, amount, category, note, date, month, timestamp)
```

---

## 📱 App Flow

```
Launch → LoginActivity
    ↓ (new user)
RegisterActivity → Select Profile → Auto Account Creation
    ↓
DashboardActivity (Total Balance | Month Income/Expense | Recent Transactions)
    ↓
[+] → AddTransactionActivity (Income/Expense | Calculator | Account | Category)
[Bottom Nav] → AccountsActivity | TransactionsActivity | StatsActivity
[Menu] → SettingsActivity (Reminder) | Logout
```

---

## 🏫 College Project Notes

- All database operations use `allowMainThreadQueries()` for simplicity
- For production, use `AsyncTask` or `LiveData` + `ViewModel`
- Password is stored as plain text; for production use hashing (BCrypt)
- Architecture: Activity-based MVC pattern

---

*Built with ❤️ for college project submission*
