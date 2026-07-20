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

public class ManageMedicinesActivity extends AppCompatActivity {

    class MedicineItem {
        int id;
        String name;
        String category;
        int qty;
        double price;
        String pharmacyName;
        public MedicineItem(int id, String name, String category, int qty, double price, String pharmacyName) {
            this.id = id; this.name = name; this.category = category; this.qty = qty; this.price = price; this.pharmacyName = pharmacyName;
        }
    }

    ListView                listMedicines;
    Button                  btnAddMedicine;
    DatabaseHelper          db;
    ArrayList<MedicineItem> medicineList;
    MedicineAdapter         adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_medicines);

        listMedicines  = findViewById(R.id.listMedicines);
        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        db             = new DatabaseHelper(this);
        medicineList   = new ArrayList<>();

        adapter = new MedicineAdapter();
        listMedicines.setAdapter(adapter);

        loadMedicines();

        btnAddMedicine.setOnClickListener(v -> showMedicineDialog(false, 0));

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_admin_medicines);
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
        loadMedicines();
    }

    // ====================================================
    // LOAD ALL MEDICINES (admin sees all)
    // ====================================================
    private void loadMedicines() {
        medicineList.clear();

        Cursor c = db.getAllMedicines();
        while (c.moveToNext()) {
            int id = c.getInt(c.getColumnIndexOrThrow("id"));
            String name = c.getString(c.getColumnIndexOrThrow("name"));
            String category = c.getString(c.getColumnIndexOrThrow("category"));
            int qty = c.getInt(c.getColumnIndexOrThrow("quantity"));
            double price = c.getDouble(c.getColumnIndexOrThrow("price"));
            String pharmacyName = c.getString(c.getColumnIndexOrThrow("pharmacy_name"));
            
            medicineList.add(new MedicineItem(id, name, category, qty, price, pharmacyName));
        }
        c.close();
        adapter.notifyDataSetChanged();
    }

    // ====================================================
    // ADD / EDIT DIALOG
    // ====================================================
    private void showMedicineDialog(boolean update, int id) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText etName     = new EditText(this); etName.setHint("Medicine Name");
        EditText etCategory = new EditText(this); etCategory.setHint("Category");
        EditText etQty      = new EditText(this); etQty.setHint("Quantity");
        etQty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText etPrice    = new EditText(this); etPrice.setHint("Price (TZS)");
        etPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        layout.addView(etName);
        layout.addView(etCategory);
        layout.addView(etQty);
        layout.addView(etPrice);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(update ? "Update Medicine" : "Add Medicine")
            .setView(layout)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel", null)
            .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> {
                String name     = etName.getText().toString().trim();
                String category = etCategory.getText().toString().trim();
                String qtyStr   = etQty.getText().toString().trim();
                String priceStr = etPrice.getText().toString().trim();

                if (name.isEmpty() || category.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                int    qty   = Integer.parseInt(qtyStr);
                double price = Double.parseDouble(priceStr);

                if (update) {
                    db.updateMedicine(id, name, category, qty, price);
                    Toast.makeText(this, "Medicine Updated", Toast.LENGTH_SHORT).show();
                } else {
                    // Admin adds to pharmacy 1 by default
                    db.addMedicine(1, name, category, qty, price);
                    Toast.makeText(this, "Medicine Added", Toast.LENGTH_SHORT).show();
                }

                loadMedicines();
                dialog.dismiss();
            }));

        dialog.show();
    }

    // ====================================================
    // CUSTOM ADAPTER
    // ====================================================
    class MedicineAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return medicineList.size();
        }

        @Override
        public Object getItem(int position) {
            return medicineList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ManageMedicinesActivity.this).inflate(R.layout.item_medicine, parent, false);
            }

            TextView tvMedicineName = convertView.findViewById(R.id.tvMedicineName);
            TextView tvMedicinePharmacy = convertView.findViewById(R.id.tvMedicinePharmacy);
            TextView tvMedicineDetails = convertView.findViewById(R.id.tvMedicineDetails);
            ImageButton btnEditMedicine = convertView.findViewById(R.id.btnEditMedicine);
            ImageButton btnDeleteMedicine = convertView.findViewById(R.id.btnDeleteMedicine);

            MedicineItem medicine = medicineList.get(position);

            tvMedicineName.setText(medicine.name);
            tvMedicinePharmacy.setText("🏥 " + medicine.pharmacyName);
            tvMedicineDetails.setText("🏷️ Category: " + medicine.category + "\n📦 Stock: " + medicine.qty + " | Price: TZS " + (int)medicine.price);

            btnEditMedicine.setOnClickListener(v -> showMedicineDialog(true, medicine.id));

            btnDeleteMedicine.setOnClickListener(v -> {
                new AlertDialog.Builder(ManageMedicinesActivity.this)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete " + medicine.name + "?")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.deleteMedicine(medicine.id);
                        loadMedicines();
                        Toast.makeText(ManageMedicinesActivity.this, "Medicine Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });

            return convertView;
        }
    }
}
