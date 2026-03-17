package com.financeapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.financeapp.R;
import com.financeapp.database.AppDatabase;
import com.financeapp.models.User;
import com.financeapp.utils.ProfileSetupUtil;
import com.financeapp.utils.SessionManager;

public class RegisterActivity extends AppCompatActivity {

    private EditText etUsername, etEmail, etPassword, etConfirmPassword;
    private Spinner spinnerProfile;
    private Button btnRegister;
    private TextView tvLogin;

    private AppDatabase db;
    private SessionManager session;

    private final String[] PROFILES = {"Student", "Businessman", "IT Professional", "Freelancer", "Homemaker"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        etUsername        = findViewById(R.id.etUsername);
        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        spinnerProfile    = findViewById(R.id.spinnerProfile);
        btnRegister       = findViewById(R.id.btnRegister);
        tvLogin           = findViewById(R.id.tvLogin);

        // Set up profile spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, PROFILES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProfile.setAdapter(adapter);

        btnRegister.setOnClickListener(v -> attemptRegister());
        tvLogin.setOnClickListener(v -> finish()); // go back to login
    }

    private void attemptRegister() {
        String username  = etUsername.getText().toString().trim();
        String email     = etEmail.getText().toString().trim();
        String password  = etPassword.getText().toString().trim();
        String confirm   = etConfirmPassword.getText().toString().trim();
        String profile   = spinnerProfile.getSelectedItem().toString();

        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 4) {
            Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db.userDao().usernameExists(username) > 0) {
            Toast.makeText(this, "Username already taken", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create user
        User newUser = new User(username, password, email, profile);
        long userId = db.userDao().insert(newUser);

        // Setup default accounts based on profile
        ProfileSetupUtil.setupProfile(db.accountDao(), (int) userId, profile);

        // Auto-login
        session.createSession((int) userId, username, profile);

        Toast.makeText(this, "Welcome, " + username + "! Profile: " + profile, Toast.LENGTH_LONG).show();

        startActivity(new Intent(this, DashboardActivity.class));
        finish();
    }
}
