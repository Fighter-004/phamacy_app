package com.example.patientapp.admin;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;

public class ReportsActivity extends AppCompatActivity {

    TextView txtReportUsers, txtReportMedicine, txtReportPharmacy, txtReportFavorites;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        db = new DatabaseHelper(this);

        txtReportUsers     = findViewById(R.id.txtReportUsers);
        txtReportMedicine  = findViewById(R.id.txtReportMedicine);
        txtReportPharmacy  = findViewById(R.id.txtReportPharmacy);
        txtReportFavorites = findViewById(R.id.txtReportFavorites);

        loadReport();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_admin_reports);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_admin_dashboard) {
                    Intent i = new Intent(this, AdminDashboardActivity.class);
                    startActivity(i);
                    overridePendingTransition(0, 0);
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
                    return true;
                }
                return false;
            });
        }
    }

    private void loadReport() {
        int users      = db.countUsers();
        int pharmacies = db.countPharmacies();
        int medicines  = db.countMedicines();
        int favorites  = db.countAllFavorites();

        txtReportUsers.setText(String.valueOf(users));
        txtReportMedicine.setText(String.valueOf(medicines));
        txtReportPharmacy.setText(String.valueOf(pharmacies));
        txtReportFavorites.setText(String.valueOf(favorites));
    }
}
