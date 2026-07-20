package com.example.patientapp.customer;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.patientapp.R;
import com.example.patientapp.auth.LoginActivity;
import com.example.patientapp.auth.ProfileActivity;
import com.example.patientapp.database.DatabaseHelper;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    Toolbar        toolbar;
    BottomNavigationView bottomNavigationView;

    TextView      tvWelcome, tvUsername;
    LinearLayout  layoutPharmacies;
    TextView      btnSearch, btnLogout;

    DatabaseHelper db;
    int    userId;
    String fullname, email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        toolbar          = findViewById(R.id.toolbar);
        tvWelcome        = findViewById(R.id.tvWelcome);
        tvUsername       = findViewById(R.id.tvUsername);
        layoutPharmacies = findViewById(R.id.layoutPharmacies);
        btnSearch        = findViewById(R.id.btnSearch);
        btnLogout        = findViewById(R.id.btnLogout);

        setSupportActionBar(toolbar);

        userId   = getIntent().getIntExtra("userId", 0);
        fullname = getIntent().getStringExtra("fullname");
        email    = getIntent().getStringExtra("email");
        if (fullname == null || fullname.isEmpty()) fullname = "User";

        tvWelcome.setText("👋 Welcome");
        tvUsername.setText(fullname);

        loadPharmacies();

        // Quick action buttons
        if (btnSearch != null) {
            btnSearch.setOnClickListener(v -> {
                Intent i = new Intent(this, SearchActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);
            });
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                Intent i = new Intent(this, LoginActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
            });
        }

        // Bottom navigation replaces drawer

        // BOTTOM NAVIGATION
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_bottom_home);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_bottom_home) {
                    return true;
                } else if (itemId == R.id.nav_bottom_search) {
                    Intent i = new Intent(this, SearchActivity.class);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_favorites) {
                    Intent i = new Intent(this, SavedActivity.class);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_profile) {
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

    // ====================================================
    // LOAD PHARMACIES PREVIEW LIST
    // ====================================================
    private void loadPharmacies() {
        layoutPharmacies.removeAllViews();
        Cursor c = db.getAllPharmacies();

        if (c != null && c.moveToFirst()) {
            do {
                String name    = c.getString(c.getColumnIndexOrThrow("name"));
                String address = c.getString(c.getColumnIndexOrThrow("address"));
                String phone   = c.getString(c.getColumnIndexOrThrow("phone"));
                double lat     = c.getDouble(c.getColumnIndexOrThrow("latitude"));
                double lng     = c.getDouble(c.getColumnIndexOrThrow("longitude"));

                View card = LayoutInflater.from(this)
                    .inflate(R.layout.item_pharmacy_preview, layoutPharmacies, false);

                TextView tvName = card.findViewById(R.id.tvName);
                TextView tvLoc  = card.findViewById(R.id.tvLocation);

                tvName.setText(name);
                tvLoc.setText("📍 " + address);

                card.setOnClickListener(v -> {
                    Intent i = new Intent(this, PharmacyDetailsActivity.class);
                    i.putExtra("userId",  userId);
                    i.putExtra("name",    name);
                    i.putExtra("address", address);
                    i.putExtra("phone",   phone);
                    i.putExtra("lat",     lat);
                    i.putExtra("lng",     lng);
                    startActivity(i);
                });

                layoutPharmacies.addView(card);

            } while (c.moveToNext());
            c.close();
        }
    }
}
