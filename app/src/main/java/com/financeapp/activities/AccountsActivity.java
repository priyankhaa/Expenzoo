package com.financeapp.activities;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.financeapp.R;
import com.financeapp.adapters.AccountAdapter;
import com.financeapp.database.AppDatabase;
import com.financeapp.models.Account;
import com.financeapp.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class AccountsActivity extends AppCompatActivity implements AccountAdapter.AccountClickListener {

    private RecyclerView rvAccounts;
    private FloatingActionButton fabAddAccount;
    private AccountAdapter adapter;

    private AppDatabase db;
    private SessionManager session;

    private final String[] ACCOUNT_TYPES = {"Savings", "Current", "Wallet", "Investment", "Credit", "Business"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accounts);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("My Accounts");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        rvAccounts    = findViewById(R.id.rvAccounts);
        fabAddAccount = findViewById(R.id.fabAddAccount);

        rvAccounts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AccountAdapter(this, this);
        rvAccounts.setAdapter(adapter);

        fabAddAccount.setOnClickListener(v -> showAddAccountDialog(null));

        loadAccounts();
    }

    private void loadAccounts() {
        List<Account> accounts = db.accountDao().getAccountsByUser(session.getUserId());
        adapter.setAccounts(accounts);
    }

    private void showAddAccountDialog(Account existingAccount) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_account, null);

        EditText etName    = dialogView.findViewById(R.id.etAccountName);
        EditText etBalance = dialogView.findViewById(R.id.etInitialBalance);
        Spinner  spType    = dialogView.findViewById(R.id.spinnerAccountType);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, ACCOUNT_TYPES);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(typeAdapter);

        boolean isEdit = (existingAccount != null);
        if (isEdit) {
            etName.setText(existingAccount.getName());
            etBalance.setText(String.valueOf(existingAccount.getBalance()));
            // pre-select type
            for (int i = 0; i < ACCOUNT_TYPES.length; i++) {
                if (ACCOUNT_TYPES[i].equals(existingAccount.getType())) {
                    spType.setSelection(i);
                    break;
                }
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Account" : "Add New Account")
                .setView(dialogView)
                .setPositiveButton(isEdit ? "Update" : "Add", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String balStr = etBalance.getText().toString().trim();
                    String type = spType.getSelectedItem().toString();

                    if (name.isEmpty()) {
                        Toast.makeText(this, "Enter account name", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double balance = balStr.isEmpty() ? 0 : Double.parseDouble(balStr);

                    if (isEdit) {
                        existingAccount.setName(name);
                        existingAccount.setType(type);
                        existingAccount.setBalance(balance);
                        db.accountDao().update(existingAccount);
                        Toast.makeText(this, "Account updated", Toast.LENGTH_SHORT).show();
                    } else {
                        Account newAcc = new Account(session.getUserId(), name, type, balance);
                        db.accountDao().insert(newAcc);
                        Toast.makeText(this, "Account added", Toast.LENGTH_SHORT).show();
                    }
                    loadAccounts();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onEditClick(Account account) {
        showAddAccountDialog(account);
    }

    @Override
    public void onDeleteClick(Account account) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Delete \"" + account.getName() + "\"? All transactions linked to this account will also be deleted.")
                .setPositiveButton("Delete", (d, w) -> {
                    db.accountDao().delete(account);
                    loadAccounts();
                    Toast.makeText(this, "Account deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
