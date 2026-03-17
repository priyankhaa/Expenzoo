package com.financeapp.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.financeapp.models.Account;

import java.util.List;

@Dao
public interface AccountDao {

    @Insert
    long insert(Account account);

    @Update
    void update(Account account);

    @Delete
    void delete(Account account);

    @Query("SELECT * FROM accounts WHERE userId = :userId ORDER BY name ASC")
    List<Account> getAccountsByUser(int userId);

    @Query("SELECT * FROM accounts WHERE id = :accountId LIMIT 1")
    Account findById(int accountId);

    @Query("UPDATE accounts SET balance = balance + :amount WHERE id = :accountId")
    void addBalance(int accountId, double amount);

    @Query("UPDATE accounts SET balance = balance - :amount WHERE id = :accountId")
    void deductBalance(int accountId, double amount);

    @Query("SELECT SUM(balance) FROM accounts WHERE userId = :userId")
    double getTotalBalanceByUser(int userId);

    @Query("DELETE FROM accounts WHERE userId = :userId")
    void deleteAllByUser(int userId);
}
