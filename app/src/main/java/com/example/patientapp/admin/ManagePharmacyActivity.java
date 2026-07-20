package com.example.patientapp.admin;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

public class ManagePharmacyActivity extends AppCompatActivity {

    class PharmacyItem {
        int id;
        String name;
        String address;
        String phone;
        double lat;
        double lng;
        public PharmacyItem(int id, String name, String address, String phone, double lat, double lng) {
            this.id = id; this.name = name; this.address = address; this.phone = phone; this.lat = lat; this.lng = lng;
        }
    }

    ListView                listPharmacy;
    Button                  btnAddPharmacy;
    DatabaseHelper          db;
    ArrayList<PharmacyItem> pharmacyList;
    PharmacyAdapter         adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_pharmacy);

        listPharmacy   = findViewById(R.id.listPharmacy);
        btnAddPharmacy = findViewById(R.id.btnAddPharmacy);
        db             = new DatabaseHelper(this);
        pharmacyList   = new ArrayList<>();

        adapter = new PharmacyAdapter();
        listPharmacy.setAdapter(adapter);

        loadPharmacies();

        btnAddPharmacy.setOnClickListener(v -> showPharmacyDialog(false, 0));

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_admin_pharmacy);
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
        loadPharmacies();
    }

    // ====================================================
    // LOAD ALL PHARMACIES
    // ====================================================
    private void loadPharmacies() {
        pharmacyList.clear();

        Cursor c = db.getAllPharmacies();
        while (c.moveToNext()) {
            int id = c.getInt(c.getColumnIndexOrThrow("id"));
            String name = c.getString(c.getColumnIndexOrThrow("name"));
            String address = c.getString(c.getColumnIndexOrThrow("address"));
            String phone = c.getString(c.getColumnIndexOrThrow("phone"));
            double lat = c.getDouble(c.getColumnIndexOrThrow("latitude"));
            double lng = c.getDouble(c.getColumnIndexOrThrow("longitude"));
            
            pharmacyList.add(new PharmacyItem(id, name, address, phone, lat, lng));
        }
        c.close();
        adapter.notifyDataSetChanged();
    }

    // ====================================================
    // ADD / EDIT DIALOG
    // ====================================================
    private void showPharmacyDialog(boolean update, int id) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText etName    = new EditText(this); etName.setHint("Pharmacy Name");
        EditText etAddress = new EditText(this); etAddress.setHint("Address");
        EditText etPhone   = new EditText(this); etPhone.setHint("Phone");
        etPhone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);

        layout.addView(etName);
        layout.addView(etAddress);
        layout.addView(etPhone);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(update ? "Update Pharmacy" : "Add Pharmacy")
            .setView(layout)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {
                String name    = etName.getText().toString().trim();
                String address = etAddress.getText().toString().trim();
                String phone   = etPhone.getText().toString().trim();

                if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (update) {
                    db.updatePharmacy(id, name, address, phone);
                } else {
                    db.addPharmacy(name, address, phone);
                }

                loadPharmacies();
                dialog.dismiss();
                Toast.makeText(this, update ? "Pharmacy Updated" : "Pharmacy Added", Toast.LENGTH_SHORT).show();
            }));

        dialog.show();
    }

    // ====================================================
    // CUSTOM ADAPTER
    // ====================================================
    class PharmacyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return pharmacyList.size();
        }

        @Override
        public Object getItem(int position) {
            return pharmacyList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ManagePharmacyActivity.this).inflate(R.layout.item_pharmacy, parent, false);
            }

            TextView tvPharmacyName = convertView.findViewById(R.id.tvPharmacyName);
            TextView tvPharmacyAddress = convertView.findViewById(R.id.tvPharmacyAddress);
            TextView tvPharmacyContact = convertView.findViewById(R.id.tvPharmacyContact);
            ImageButton btnEditPharmacy = convertView.findViewById(R.id.btnEditPharmacy);
            ImageButton btnDeletePharmacy = convertView.findViewById(R.id.btnDeletePharmacy);

            PharmacyItem pharmacy = pharmacyList.get(position);

            tvPharmacyName.setText(pharmacy.name);
            tvPharmacyAddress.setText("📍 " + pharmacy.address);
            String latStr = String.format("%.4f", pharmacy.lat);
            String lngStr = String.format("%.4f", pharmacy.lng);
            tvPharmacyContact.setText("📞 " + pharmacy.phone + "\n🌐 GPS: " + latStr + ", " + lngStr);

            btnEditPharmacy.setOnClickListener(v -> showPharmacyDialog(true, pharmacy.id));

            btnDeletePharmacy.setOnClickListener(v -> {
                new AlertDialog.Builder(ManagePharmacyActivity.this)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete " + pharmacy.name + "?")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.deletePharmacy(pharmacy.id);
                        loadPharmacies();
                        Toast.makeText(ManagePharmacyActivity.this, "Pharmacy Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });

            return convertView;
        }
    }
}
