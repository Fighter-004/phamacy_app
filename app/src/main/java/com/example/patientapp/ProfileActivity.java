package com.example.patientapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.database.DatabaseHelper;

public class ProfileActivity extends AppCompatActivity {

    EditText etFullName, etEmail, etPhone;
    EditText etOldPassword, etNewPassword;
    TextView txtStats;
    Button btnUpdate, btnChangePassword, btnLogout;

    DatabaseHelper db;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db = new DatabaseHelper(this);

        // GET USER ID FROM INTENT
        userId = getIntent().getIntExtra("userId", 1);

        // MATCHED IDS (IMPORTANT FIX)
        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);

        etOldPassword = findViewById(R.id.etOldPassword);
        etNewPassword = findViewById(R.id.etNewPassword);

        txtStats = findViewById(R.id.txtStats);

        btnUpdate = findViewById(R.id.btnUpdate);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout = findViewById(R.id.btnLogout);

        loadUser();
        loadStats();

        // UPDATE PROFILE
        btnUpdate.setOnClickListener(v -> {
            boolean ok = db.updateUser(
                    userId,
                    etFullName.getText().toString(),
                    etEmail.getText().toString(),
                    etPhone.getText().toString()
            );

            Toast.makeText(this,
                    ok ? "Updated" : "Failed",
                    Toast.LENGTH_SHORT).show();
        });

        // CHANGE PASSWORD
        btnChangePassword.setOnClickListener(v -> {
            boolean ok = db.changePassword(
                    userId,
                    etOldPassword.getText().toString(),
                    etNewPassword.getText().toString()
            );

            Toast.makeText(this,
                    ok ? "Password Changed" : "Wrong Old Password",
                    Toast.LENGTH_SHORT).show();
        });

        // LOGOUT
        btnLogout.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void loadUser() {

        Cursor c = db.getUserById(userId);

        if (c.moveToFirst()) {
            etFullName.setText(c.getString(1));
            etEmail.setText(c.getString(2));
            etPhone.setText(c.getString(3));
        }

        c.close();
    }

    private void loadStats() {
        int fav = db.countFavorites(userId);
        txtStats.setText("Favorites: " + fav);
    }
}