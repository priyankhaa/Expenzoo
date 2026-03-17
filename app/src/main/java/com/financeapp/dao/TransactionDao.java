package com.financeapp.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.financeapp.models.Transaction;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert
    long insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    // All transactions for a user in a month, newest first
    @Query("SELECT * FROM transactions WHERE userId = :userId AND month = :month ORDER BY timestamp DESC")
    List<Transaction> getTransactionsByMonth(int userId, String month);

    // All transactions for a user on a specific date
    @Query("SELECT * FROM transactions WHERE userId = :userId AND date = :date ORDER BY timestamp DESC")
    List<Transaction> getTransactionsByDate(int userId, String date);

    // Check if user has any transaction today (for reminder)
    @Query("SELECT COUNT(*) FROM transactions WHERE userId = :userId AND date = :today")
    int countTodayTransactions(int userId, String today);

    // Total income for a user in a month
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = :userId AND month = :month AND type = 'Income'")
    double getTotalIncome(int userId, String month);

    // Total expense for a user in a month
    @Query("SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE userId = :userId AND month = :month AND type = 'Expense'")
    double getTotalExpense(int userId, String month);

    // Category-wise expense breakdown for pie chart
    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE userId = :userId AND month = :month AND type = 'Expense' GROUP BY category ORDER BY total DESC")
    List<CategoryTotal> getCategoryBreakdown(int userId, String month);

    // All transactions for a specific account
    @Query("SELECT * FROM transactions WHERE accountId = :accountId ORDER BY timestamp DESC")
    List<Transaction> getTransactionsByAccount(int accountId);

    // Recent transactions (last 10 for dashboard)
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY timestamp DESC LIMIT 10")
    List<Transaction> getRecentTransactions(int userId);

    // Inner class for category aggregation result
    class CategoryTotal {
        public String category;
        public double total;
    }
}
