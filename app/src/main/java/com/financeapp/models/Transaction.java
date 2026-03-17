package com.financeapp.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "transactions",
    foreignKeys = {
        @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "userId", onDelete = ForeignKey.CASCADE),
        @ForeignKey(entity = Account.class, parentColumns = "id", childColumns = "accountId", onDelete = ForeignKey.CASCADE)
    }
)
public class Transaction {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public int accountId;
    public String type; // "Income" or "Expense"
    public double amount;
    public String category;
    public String note;
    public String date;      // "yyyy-MM-dd"
    public String month;     // "yyyy-MM"
    public long timestamp;

    public Transaction() {}

    public Transaction(int userId, int accountId, String type, double amount,
                       String category, String note, String date) {
        this.userId = userId;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.note = note;
        this.date = date;
        this.month = date.substring(0, 7); // Extract "yyyy-MM"
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getAccountId() { return accountId; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getNote() { return note; }
    public String getDate() { return date; }
    public String getMonth() { return month; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }
    public void setType(String type) { this.type = type; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategory(String category) { this.category = category; }
    public void setNote(String note) { this.note = note; }
    public void setDate(String date) { this.date = date; this.month = date.substring(0, 7); }
    public void setMonth(String month) { this.month = month; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
