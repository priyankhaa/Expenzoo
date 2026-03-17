package com.financeapp.models;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "accounts",
    foreignKeys = @ForeignKey(
        entity = User.class,
        parentColumns = "id",
        childColumns = "userId",
        onDelete = ForeignKey.CASCADE
    )
)
public class Account {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int userId;
    public String name;
    public String type; // Savings, Current, Credit, Investment, Wallet, Business
    public double balance;
    public String currency;

    public Account() {}

    public Account(int userId, String name, String type, double balance) {
        this.userId = userId;
        this.name = name;
        this.type = type;
        this.balance = balance;
        this.currency = "INR";
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public double getBalance() { return balance; }
    public String getCurrency() { return currency; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUserId(int userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setType(String type) { this.type = type; }
    public void setBalance(double balance) { this.balance = balance; }
    public void setCurrency(String currency) { this.currency = currency; }
}
