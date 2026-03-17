package com.financeapp.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String username;
    public String password;
    public String email;
    public String profile; // Student, Businessman, IT Professional, Freelancer, Homemaker
    public boolean reminderEnabled;
    public String reminderTime; // e.g., "20:00"

    public User() {}

    public User(String username, String password, String email, String profile) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.profile = profile;
        this.reminderEnabled = true;
        this.reminderTime = "20:00";
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getProfile() { return profile; }
    public boolean isReminderEnabled() { return reminderEnabled; }
    public String getReminderTime() { return reminderTime; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setEmail(String email) { this.email = email; }
    public void setProfile(String profile) { this.profile = profile; }
    public void setReminderEnabled(boolean reminderEnabled) { this.reminderEnabled = reminderEnabled; }
    public void setReminderTime(String reminderTime) { this.reminderTime = reminderTime; }
}
