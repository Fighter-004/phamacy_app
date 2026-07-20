package com.example.patientapp.pharmacy;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.patientapp.R;
import com.example.patientapp.auth.LoginActivity;
import com.example.patientapp.auth.ProfileActivity;
import com.example.patientapp.database.DatabaseHelper;
import com.google.android.material.navigation.NavigationView;

public class PharmacyDashboardActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;

    TextView tvPharmacyName, tvPharmacyAddress, tvTotalMedicines, tvLowStock;
    Button   btnManageMedicines, btnMyPharmacy;

    DatabaseHelper db;
    int userId, pharmacyId;
    String fullname, email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_dashboard);

        db         = new DatabaseHelper(this);
        userId     = getIntent().getIntExtra("userId", 0);
        pharmacyId = getIntent().getIntExtra("pharmacyId", 0);
        fullname   = getIntent().getStringExtra("fullname");
        email      = getIntent().getStringExtra("email");

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        tvPharmacyName    = findViewById(R.id.tvPharmacyName);
        tvPharmacyAddress = findViewById(R.id.tvPharmacyAddress);
        tvTotalMedicines  = findViewById(R.id.tvTotalMedicines);
        tvLowStock        = findViewById(R.id.tvLowStock);
        btnManageMedicines = findViewById(R.id.btnAddMedicine);
        btnMyPharmacy      = findViewById(R.id.btnManageStock);

        if (fullname != null) tvPharmacyName.setText(fullname);

        loadStats();

        btnManageMedicines.setOnClickListener(v -> {
            Intent i = new Intent(this, MyPharmacyMedicinesActivity.class);
            i.putExtra("pharmacyId", pharmacyId);
            i.putExtra("userId", userId);
            startActivity(i);
        });

        // View/edit my pharmacy info
        btnMyPharmacy.setOnClickListener(v -> {
            Intent i = new Intent(this, MyPharmacyMedicinesActivity.class);
            i.putExtra("pharmacyId", pharmacyId);
            i.putExtra("userId", userId);
            startActivity(i);
        });

        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_owner_dashboard);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_owner_dashboard) {
                    return true;
                } else if (id == R.id.nav_owner_inventory) {
                    Intent i = new Intent(this, MyPharmacyMedicinesActivity.class);
                    i.putExtra("pharmacyId", pharmacyId);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (id == R.id.nav_owner_profile) {
                    Intent i = new Intent(this, ProfileActivity.class);
                    i.putExtra("userId", userId);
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
        loadStats();
    }

    private void loadStats() {
        // Reload pharmacy info (in case updated)
        Cursor c = db.getPharmacyByOwnerId(userId);
        if (c != null && c.moveToFirst()) {
            pharmacyId = c.getInt(c.getColumnIndexOrThrow("id"));
            String name    = c.getString(c.getColumnIndexOrThrow("name"));
            String address = c.getString(c.getColumnIndexOrThrow("address"));
            tvPharmacyName.setText("🏥 " + name);
            tvPharmacyAddress.setText("📍 " + address);
            c.close();
        }

        int total    = db.countMedicinesByPharmacy(pharmacyId);
        int lowStock = db.countLowStockByPharmacy(pharmacyId);

        tvTotalMedicines.setText(String.valueOf(total));
        tvLowStock.setText(String.valueOf(lowStock));
    }
}
