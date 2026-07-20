package com.example.patientapp.auth;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;

public class ProfileActivity extends AppCompatActivity {

    EditText etFullName, etEmail, etPhone;
    EditText etOldPassword, etNewPassword;
    TextView txtStats;
    Button   btnUpdate, btnChangePassword, btnLogout;

    DatabaseHelper db;
    int userId;
    String userRole = "Customer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        db     = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("userId", 1);

        etFullName       = findViewById(R.id.etFullName);
        etEmail          = findViewById(R.id.etEmail);
        etPhone          = findViewById(R.id.etPhone);
        etOldPassword    = findViewById(R.id.etOldPassword);
        etNewPassword    = findViewById(R.id.etNewPassword);
        txtStats         = findViewById(R.id.txtStats);
        btnUpdate        = findViewById(R.id.btnUpdate);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout        = findViewById(R.id.btnLogout);

        loadUser();
        loadStats();

        // UPDATE PROFILE
        btnUpdate.setOnClickListener(v -> {
            boolean ok = db.updateUser(
                userId,
                etFullName.getText().toString(),
                etPhone.getText().toString(),
                etEmail.getText().toString()
            );
            Toast.makeText(this, ok ? "Profile Updated" : "Update Failed", Toast.LENGTH_SHORT).show();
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
            finish();
        });

        // BOTTOM NAVIGATION
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            if ("Pharmacy_Owner".equals(userRole)) {
                bottomNavigationView.getMenu().clear();
                bottomNavigationView.inflateMenu(R.menu.owner_bottom_nav_menu);
                bottomNavigationView.setSelectedItemId(R.id.nav_owner_profile);
                bottomNavigationView.setOnItemSelectedListener(item -> {
                    int itemId = item.getItemId();
                    if (itemId == R.id.nav_owner_dashboard) {
                        Intent i = new Intent(this, com.example.patientapp.pharmacy.PharmacyDashboardActivity.class);
                        i.putExtra("userId", userId);
                        startActivity(i);
                        overridePendingTransition(0, 0);
                        return true;
                    } else if (itemId == R.id.nav_owner_inventory) {
                        Intent i = new Intent(this, com.example.patientapp.pharmacy.MyPharmacyMedicinesActivity.class);
                        i.putExtra("userId", userId);
                        startActivity(i);
                        overridePendingTransition(0, 0);
                        return true;
                    } else if (itemId == R.id.nav_owner_profile) {
                        return true;
                    }
                    return false;
                });
            } else {
                bottomNavigationView.setSelectedItemId(R.id.nav_bottom_profile);
                bottomNavigationView.setOnItemSelectedListener(item -> {
                    int itemId = item.getItemId();
                    if (itemId == R.id.nav_bottom_home) {
                        Intent i = new Intent(this, com.example.patientapp.customer.MainActivity.class);
                        i.putExtra("userId", userId);
                        startActivity(i);
                        overridePendingTransition(0, 0);
                        return true;
                    } else if (itemId == R.id.nav_bottom_search) {
                        Intent i = new Intent(this, com.example.patientapp.customer.SearchActivity.class);
                        i.putExtra("userId", userId);
                        startActivity(i);
                        overridePendingTransition(0, 0);
                        return true;
                    } else if (itemId == R.id.nav_bottom_favorites) {
                        Intent i = new Intent(this, com.example.patientapp.customer.SavedActivity.class);
                        i.putExtra("userId", userId);
                        startActivity(i);
                        overridePendingTransition(0, 0);
                        return true;
                    } else if (itemId == R.id.nav_bottom_profile) {
                        return true;
                    }
                    return false;
                });
            }
        }
    }

    private void loadUser() {
        Cursor c = db.getUserById(userId);
        if (c.moveToFirst()) {
            etFullName.setText(c.getString(c.getColumnIndexOrThrow("fullname")));
            etPhone.setText(c.getString(c.getColumnIndexOrThrow("phone")));
            etEmail.setText(c.getString(c.getColumnIndexOrThrow("email")));
            userRole = c.getString(c.getColumnIndexOrThrow("role"));
        }
        c.close();
    }

    private void loadStats() {
        int fav = db.countFavorites(userId);
        txtStats.setText("Saved Medicines: " + fav);
    }
}
