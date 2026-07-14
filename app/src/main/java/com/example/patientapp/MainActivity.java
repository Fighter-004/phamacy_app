package com.example.patientapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.patientapp.database.DatabaseHelper;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;

    TextView tvWelcome, tvUsername;
    LinearLayout layoutPharmacies;

    TextView btnSearch, btnFavorites, btnProfile, btnLogout;

    DatabaseHelper db;
    int userId;
    String fullname;
    String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        // VIEWS
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.toolbar);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvUsername = findViewById(R.id.tvUsername);
        layoutPharmacies = findViewById(R.id.layoutPharmacies);

        btnSearch = findViewById(R.id.btnSearch);
        btnFavorites = findViewById(R.id.btnFavorites);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);

        // TOOLBAR
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle =
                new ActionBarDrawerToggle(
                        this,
                        drawerLayout,
                        toolbar,
                        R.string.open_drawer,
                        R.string.close_drawer
                );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // GET DATA FROM LOGIN
        Intent intent = getIntent();

        userId = intent.getIntExtra("userId", 0);
        fullname = intent.getStringExtra("fullname");
        email = intent.getStringExtra("email");

        if (fullname == null || fullname.isEmpty()) {
            fullname = "User";
        }

        // SHOW USER
        tvWelcome.setText("👋 Welcome");
        tvUsername.setText(fullname);

        // SET DRAWER HEADER DATA
        android.view.View headerView = navigationView.getHeaderView(0);
        TextView txtHeaderName = headerView.findViewById(R.id.txtHeaderName);
        TextView txtHeaderEmail = headerView.findViewById(R.id.txtHeaderEmail);
        txtHeaderName.setText(fullname);
        txtHeaderEmail.setText(email != null ? email : "No Email");

        // LOAD PHARMACIES
        loadNearbyPharmacies();

        // =========================
        // QUICK ACTIONS CLICK
        // =========================

        btnSearch.setOnClickListener(v ->
                startActivity(new Intent(this, SearchActivity.class)));

        btnFavorites.setOnClickListener(v -> {
            Intent i = new Intent(this, SavedActivity.class);
            i.putExtra("userId", userId);
            startActivity(i);
        });

        btnProfile.setOnClickListener(v -> {
            Intent i = new Intent(this, ProfileActivity.class);
            i.putExtra("userId", userId);
            i.putExtra("fullname", fullname);
            i.putExtra("email", email);
            startActivity(i);
        });

        btnLogout.setOnClickListener(v -> {
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        // =========================
        // DRAWER MENU CLICK
        // =========================

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_search) {

                Intent searchIntent = new Intent(MainActivity.this, SearchActivity.class);
                searchIntent.putExtra("userId", userId);
                startActivity(searchIntent);

            } else if (id == R.id.nav_favorites) {

                Intent i = new Intent(this, SavedActivity.class);
                i.putExtra("userId", userId);
                startActivity(i);

            } else if (id == R.id.nav_profile) {

                Intent i = new Intent(this, ProfileActivity.class);
                i.putExtra("userId", userId);
                i.putExtra("fullname", fullname);
                i.putExtra("email", email);
                startActivity(i);

            } else if (id == R.id.nav_logout) {

                Intent i = new Intent(this, LoginActivity.class);
                i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }

    private void loadNearbyPharmacies() {
        layoutPharmacies.removeAllViews();
        Cursor cursor = db.getAllPharmacies();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                final String name = cursor.getString(1);
                final String location = cursor.getString(2);
                final String phone = cursor.getString(3);

                View view = LayoutInflater.from(this).inflate(R.layout.item_pharmacy_preview, layoutPharmacies, false);
                TextView tvName = view.findViewById(R.id.tvName);
                TextView tvLoc = view.findViewById(R.id.tvLocation);

                tvName.setText(name);
                tvLoc.setText("📍 " + location);

                view.setOnClickListener(v -> {
                    Intent i = new Intent(this, PharmacyDetailsActivity.class);
                    i.putExtra("name", name);
                    i.putExtra("location", location);
                    i.putExtra("phone", phone);
                    startActivity(i);
                });

                layoutPharmacies.addView(view);

            } while (cursor.moveToNext());
            cursor.close();
        }
    }
}