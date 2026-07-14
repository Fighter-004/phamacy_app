package com.example.patientapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.patientapp.database.DatabaseHelper;
import com.google.android.material.navigation.NavigationView;

public class PharmacyDashboardActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;

    TextView tvPharmacyName, tvTotalMedicines, tvLowStock;
    Button btnAddMedicine, btnManageStock, btnReports;

    DatabaseHelper db;
    int userId;
    String fullname, email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_dashboard);

        db = new DatabaseHelper(this);
        userId = getIntent().getIntExtra("userId", 0);
        fullname = getIntent().getStringExtra("fullname");
        email = getIntent().getStringExtra("email");

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.pharmacyToolbar);

        tvPharmacyName = findViewById(R.id.tvPharmacyName);
        tvTotalMedicines = findViewById(R.id.tvTotalMedicines);
        tvLowStock = findViewById(R.id.tvLowStock);

        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        btnManageStock = findViewById(R.id.btnManageStock);
        btnReports = findViewById(R.id.btnReports);

        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // SET DRAWER HEADER DATA
        android.view.View headerView = navigationView.getHeaderView(0);
        TextView txtHeaderName = headerView.findViewById(R.id.txtHeaderName);
        TextView txtHeaderEmail = headerView.findViewById(R.id.txtHeaderEmail);
        txtHeaderName.setText(fullname != null ? fullname : "Pharmacy Owner");
        txtHeaderEmail.setText(email != null ? email : "No Email");

        loadStats();

        btnAddMedicine.setOnClickListener(v -> {
            startActivity(new Intent(this, ManageMedicinesActivity.class));
        });

        btnManageStock.setOnClickListener(v -> {
            startActivity(new Intent(this, ManageMedicinesActivity.class));
        });

        btnReports.setOnClickListener(v -> {
            startActivity(new Intent(this, ReportsActivity.class));
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_manage_medicines) {
                startActivity(new Intent(this, ManageMedicinesActivity.class));
            } else if (id == R.id.nav_reports) {
                startActivity(new Intent(this, ReportsActivity.class));
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.putExtra("userId", userId);
                startActivity(intent);
            } else if (id == R.id.nav_logout) {
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void loadStats() {
        int total = db.countMedicines();
        tvTotalMedicines.setText(String.valueOf(total));
        
        // Simulating low stock count for now
        tvLowStock.setText("5");
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}