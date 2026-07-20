package com.example.patientapp.customer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

public class SearchActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION = 102;

    EditText   etSearch;
    Button     btnSearch;
    ListView   listView;
    TextView   txtEmpty;

    DatabaseHelper            db;
    FusedLocationProviderClient fusedClient;

    double userLat = 0, userLng = 0;
    int    userId;

    SearchAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        db          = new DatabaseHelper(this);
        fusedClient = LocationServices.getFusedLocationProviderClient(this);
        userId      = getIntent().getIntExtra("userId", 0);

        etSearch = findViewById(R.id.etSearchMedicine);
        listView = findViewById(R.id.listMedicines);
        txtEmpty = findViewById(R.id.txtEmpty);
        btnSearch = findViewById(R.id.btnSearchMedicine);

        adapter = new SearchAdapter();
        listView.setAdapter(adapter);

        // Try to get location on launch (best-effort)
        fetchUserLocation();

        // Live search as user types
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int i, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                doSearch(s.toString().trim());
            }
        });

        btnSearch.setOnClickListener(v -> doSearch(etSearch.getText().toString().trim()));

        // Tap result → options dialog
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (adapter.medicineIds.isEmpty()) return;
            showMedicineOptions(position);
        });

        // BOTTOM NAVIGATION
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_bottom_search);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_bottom_home) {
                    Intent i = new Intent(this, MainActivity.class);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_search) {
                    return true;
                } else if (itemId == R.id.nav_bottom_favorites) {
                    Intent i = new Intent(this, SavedActivity.class);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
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

    // ====================================================
    // FETCH USER GPS (best-effort, silent)
    // ====================================================
    private void fetchUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedClient.getLastLocation().addOnSuccessListener(loc -> {
                if (loc != null) {
                    userLat = loc.getLatitude();
                    userLng = loc.getLongitude();
                    // Re-run last search with distance if field not empty
                    String q = etSearch.getText().toString().trim();
                    if (!q.isEmpty()) doSearch(q);
                }
            });
        } else {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchUserLocation();
        }
    }

    // ====================================================
    // SEARCH + DISTANCE CALCULATION
    // ====================================================
    private void doSearch(String keyword) {
        clearResults();

        if (keyword.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("🔍 Type a medicine name to search");
            listView.setVisibility(View.GONE);
            return;
        }

        Cursor c = db.searchMedicinesWithCoords(keyword);

        // Temporary holder for sorting
        ArrayList<SearchResult> results = new ArrayList<>();

        if (c != null && c.moveToFirst()) {
            do {
                SearchResult r = new SearchResult();
                r.medicineId     = c.getInt(0);
                r.medicineName   = c.getString(1);
                r.category       = c.getString(2);
                r.price          = c.getString(3);
                r.pharmacyName   = c.getString(4);
                r.pharmacyAddress = c.getString(5);
                r.pharmacyPhone  = c.getString(6);
                r.pharmacyLat    = c.getDouble(7);
                r.pharmacyLng    = c.getDouble(8);

                // Calculate distance if user location available
                if (userLat != 0 || userLng != 0) {
                    r.distanceKm = haversine(userLat, userLng, r.pharmacyLat, r.pharmacyLng);
                } else {
                    r.distanceKm = Double.MAX_VALUE;
                }

                results.add(r);

            } while (c.moveToNext());
            c.close();
        }

        if (results.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("❌ No medicine found for \"" + keyword + "\"");
            listView.setVisibility(View.GONE);
            return;
        }

        // Sort by distance (closest first)
        Collections.sort(results, Comparator.comparingDouble(r -> r.distanceKm));

        // Fill display lists (adapter reads from the parallel lists)
        for (SearchResult r : results) {
            adapter.medicineIds.add(r.medicineId);
            adapter.pharmacyNames.add(r.pharmacyName);
            adapter.pharmacyAddresses.add(r.pharmacyAddress);
            adapter.pharmacyPhones.add(r.pharmacyPhone);
            adapter.medicineNames.add(r.medicineName);
            adapter.categories.add(r.category);
            adapter.medicinePrices.add(r.price);
            adapter.distances.add(r.distanceKm);
            adapter.pharmacyLats.add(r.pharmacyLat);
            adapter.pharmacyLngs.add(r.pharmacyLng);
        }

        txtEmpty.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);
        adapter.notifyDataSetChanged();
    }

    // ====================================================
    // OPTIONS DIALOG ON ITEM TAP
    // ====================================================
    private void showMedicineOptions(int position) {
        int    medicineId = adapter.medicineIds.get(position);
        String pName      = adapter.pharmacyNames.get(position);
        String pAddress   = adapter.pharmacyAddresses.get(position);
        String pPhone     = adapter.pharmacyPhones.get(position);
        String mName      = adapter.medicineNames.get(position);
        String mPrice     = adapter.medicinePrices.get(position);
        double dist       = adapter.distances.get(position);

        String distStr = (userLat != 0) && dist < Double.MAX_VALUE
            ? String.format(Locale.getDefault(), "%.1f km from you", dist)
            : pAddress;

        new AlertDialog.Builder(this)
            .setTitle("💊 " + mName)
            .setMessage(
                "🏥 " + pName + "\n" +
                "📍 " + distStr + "\n" +
                "📞 " + pPhone + "\n" +
                "💰 TZS " + mPrice
            )
            .setPositiveButton("📖 View Pharmacy", (d, w) -> {
                Intent i = new Intent(this, PharmacyDetailsActivity.class);
                i.putExtra("userId",  userId);
                i.putExtra("name",    pName);
                i.putExtra("address", pAddress);
                i.putExtra("phone",   pPhone);
                i.putExtra("medicine", mName);
                i.putExtra("price",   mPrice);
                i.putExtra("distance", dist);
                i.putExtra("lat", adapter.pharmacyLats.get(position));
                i.putExtra("lng", adapter.pharmacyLngs.get(position));
                startActivity(i);
            })
            .setNeutralButton("❤️ Save", (d, w) -> {
                boolean saved = db.saveMedicine(userId, medicineId);
                Toast.makeText(this,
                    saved ? "Saved to Favorites ❤️" : "Already saved",
                    Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Close", null)
            .show();
    }

    // ====================================================
    // HAVERSINE DISTANCE (km)
    // ====================================================
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private void clearResults() {
        adapter.clearAll();
    }

    // ====================================================
    // CUSTOM ADAPTER
    // ====================================================
    private class SearchAdapter extends BaseAdapter {
        ArrayList<Integer> medicineIds     = new ArrayList<>();
        ArrayList<String>  pharmacyNames   = new ArrayList<>();
        ArrayList<String>  pharmacyAddresses = new ArrayList<>();
        ArrayList<String>  pharmacyPhones  = new ArrayList<>();
        ArrayList<String>  medicineNames   = new ArrayList<>();
        ArrayList<String>  categories      = new ArrayList<>();
        ArrayList<String>  medicinePrices  = new ArrayList<>();
        ArrayList<Double>  distances       = new ArrayList<>();
        ArrayList<Double>  pharmacyLats    = new ArrayList<>();
        ArrayList<Double>  pharmacyLngs    = new ArrayList<>();

        public void clearAll() {
            medicineIds.clear();
            pharmacyNames.clear();
            pharmacyAddresses.clear();
            pharmacyPhones.clear();
            medicineNames.clear();
            categories.clear();
            medicinePrices.clear();
            distances.clear();
            pharmacyLats.clear();
            pharmacyLngs.clear();
            notifyDataSetChanged();
        }

        @Override public int getCount() { return medicineIds.size(); }
        @Override public Object getItem(int i) { return null; }
        @Override public long getItemId(int i) { return i; }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            if (view == null) {
                view = LayoutInflater.from(SearchActivity.this).inflate(R.layout.item_search_result, viewGroup, false);
            }

            TextView tvMedicineName = view.findViewById(R.id.tvMedicineName);
            TextView tvCategory = view.findViewById(R.id.tvCategory);
            TextView tvPrice = view.findViewById(R.id.tvPrice);
            TextView tvPharmacyName = view.findViewById(R.id.tvPharmacyName);
            TextView tvDistance = view.findViewById(R.id.tvDistance);

            tvMedicineName.setText(medicineNames.get(i));
            tvCategory.setText(categories.get(i));
            tvPrice.setText("TZS " + medicinePrices.get(i));
            tvPharmacyName.setText(pharmacyNames.get(i));

            double d = distances.get(i);
            if ((userLat != 0 || userLng != 0) && d < Double.MAX_VALUE) {
                tvDistance.setText(String.format(Locale.getDefault(), "📏 %.1f km away", d));
            } else {
                tvDistance.setText("📍 " + pharmacyAddresses.get(i));
            }

            return view;
        }
    }

    // ====================================================
    // INNER CLASS: search result holder
    // ====================================================
    private static class SearchResult {
        int    medicineId;
        String medicineName, category, price;
        String pharmacyName, pharmacyAddress, pharmacyPhone;
        double pharmacyLat, pharmacyLng, distanceKm;
    }
}
