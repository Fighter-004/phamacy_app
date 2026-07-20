package com.example.patientapp.customer;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;

import java.util.ArrayList;

public class SavedActivity extends AppCompatActivity {

    ListView             listView;
    TextView             txtEmpty;
    DatabaseHelper       db;
    ArrayList<String>    list;
    ArrayList<Integer>   savedMedicineIds;
    ArrayAdapter<String> adapter;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved);

        listView         = findViewById(R.id.listSaved);
        txtEmpty         = findViewById(R.id.txtEmptySaved);
        db               = new DatabaseHelper(this);
        list             = new ArrayList<>();
        savedMedicineIds = new ArrayList<>();
        userId           = getIntent().getIntExtra("userId", 0);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        listView.setAdapter(adapter);

        loadFavorites();

        // Long press to remove from favorites
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (savedMedicineIds.isEmpty()) return false;
            int medicineId = savedMedicineIds.get(position);
            new AlertDialog.Builder(this)
                .setTitle("Remove Favorite")
                .setMessage("Remove this medicine from your saved list?")
                .setPositiveButton("Remove", (d, w) -> {
                    db.removeFavorite(userId, medicineId);
                    loadFavorites();
                    Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
            return true;
        });

        // BOTTOM NAVIGATION
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_bottom_favorites);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_bottom_home) {
                    Intent i = new Intent(this, MainActivity.class);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_search) {
                    Intent i = new Intent(this, SearchActivity.class);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_favorites) {
                    return true;
                } else if (itemId == R.id.nav_bottom_profile) {
                    Intent i = new Intent(this, com.example.patientapp.auth.ProfileActivity.class);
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
        loadFavorites();
    }

    private void loadFavorites() {
        list.clear();
        savedMedicineIds.clear();

        Cursor c = db.getSavedMedicines(userId);

        if (c == null || !c.moveToFirst()) {
            txtEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
            if (c != null) c.close();
            adapter.notifyDataSetChanged();
            return;
        }

        do {
            int    medId    = c.getInt(0);
            String medicine = c.getString(1);
            String category = c.getString(2);
            String price    = c.getString(3);
            String pharmacy = c.getString(4);

            savedMedicineIds.add(medId);
            list.add(
                "💊 " + medicine +
                "\nCategory: " + category +
                "\n💰 TZS " + price +
                "\n🏥 " + pharmacy
            );
        } while (c.moveToNext());
        c.close();

        txtEmpty.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);
        adapter.notifyDataSetChanged();
    }
}
