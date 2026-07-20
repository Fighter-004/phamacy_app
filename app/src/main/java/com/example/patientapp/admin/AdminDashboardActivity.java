package com.example.patientapp.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.patientapp.R;
import com.example.patientapp.auth.LoginActivity;
import com.example.patientapp.database.DatabaseHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AdminDashboardActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;

    TextView txtUsers, txtMedicines, txtPharmacies, txtFavorites;

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = new DatabaseHelper(this);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        txtUsers     = findViewById(R.id.txtUsers);
        txtMedicines = findViewById(R.id.txtMedicines);
        txtPharmacies = findViewById(R.id.txtPharmacies);
        txtFavorites = findViewById(R.id.txtFavorites);

        loadDashboard();

        Button btnLogout = findViewById(R.id.btnAdminLogout);
        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                Intent i = new Intent(this, LoginActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            });
        }

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_admin_dashboard);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_admin_dashboard) {
                    return true;
                } else if (itemId == R.id.nav_admin_users) {
                    Intent i = new Intent(this, ManageUsersActivity.class);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_admin_pharmacy) {
                    Intent i = new Intent(this, ManagePharmacyActivity.class);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_admin_medicines) {
                    Intent i = new Intent(this, ManageMedicinesActivity.class);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_admin_reports) {
                    Intent i = new Intent(this, ReportsActivity.class);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                }
                return false;
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboard();
    }

    private void loadDashboard() {
        txtUsers.setText(db.countUsers() + " Users");
        txtMedicines.setText(db.countMedicines() + " Medicines");
        txtPharmacies.setText(db.countPharmacies() + " Pharmacies");
        txtFavorites.setText(db.countAllFavorites() + " Favorites");
    }
}
