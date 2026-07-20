package com.example.patientapp.pharmacy;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import com.example.patientapp.auth.ProfileActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;

import java.util.ArrayList;

public class MyPharmacyMedicinesActivity extends AppCompatActivity {

    ListView             listMedicines;
    Button               btnAddMedicine;
    DatabaseHelper       db;
    ArrayList<String>    medicineList;
    ArrayList<Integer>   medicineIds;
    ArrayAdapter<String> adapter;
    int pharmacyId;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_pharmacy_medicines);

        pharmacyId     = getIntent().getIntExtra("pharmacyId", 0);
        userId         = getIntent().getIntExtra("userId", 0);
        listMedicines  = findViewById(R.id.listMedicines);
        btnAddMedicine = findViewById(R.id.btnAddMedicine);
        db             = new DatabaseHelper(this);
        medicineList   = new ArrayList<>();
        medicineIds    = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, medicineList);
        listMedicines.setAdapter(adapter);

        loadMedicines();

        btnAddMedicine.setOnClickListener(v -> showMedicineDialog(false, 0));

        listMedicines.setOnItemLongClickListener((parent, view, position, id) -> {
            showActionDialog(position);
            return true;
        });

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_owner_inventory);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_owner_dashboard) {
                    Intent i = new Intent(this, PharmacyDashboardActivity.class);
                    i.putExtra("pharmacyId", pharmacyId);
                    i.putExtra("userId", userId);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_owner_inventory) {
                    return true;
                } else if (itemId == R.id.nav_owner_profile) {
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
        loadMedicines();
    }

    // ====================================================
    // LOAD MEDICINES FOR THIS PHARMACY ONLY
    // ====================================================
    private void loadMedicines() {
        medicineList.clear();
        medicineIds.clear();

        Cursor c = db.getMedicinesByPharmacy(pharmacyId);
        while (c.moveToNext()) {
            int    id       = c.getInt(0);
            String name     = c.getString(1);
            String category = c.getString(2);
            int    qty      = c.getInt(3);
            double price    = c.getDouble(4);

            medicineIds.add(id);

            String stock = qty < 10 ? " ⚠️ Low Stock" : "";
            medicineList.add(
                "💊 " + name +
                "\nCategory: " + category +
                "\nQty: " + qty + stock +
                " | Price: TZS " + (int) price
            );
        }
        c.close();

        if (medicineList.isEmpty()) {
            medicineList.add("No medicines added yet.\nTap '+ Add Medicine' to get started.");
        }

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
        EditText etCategory = new EditText(this); etCategory.setHint("Category (e.g. Tablets, Syrup)");
        EditText etQty      = new EditText(this); etQty.setHint("Quantity in Stock");
        etQty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        EditText etPrice    = new EditText(this); etPrice.setHint("Price (TZS)");
        etPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        layout.addView(etName);
        layout.addView(etCategory);
        layout.addView(etQty);
        layout.addView(etPrice);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(update ? "✏️ Edit Medicine" : "➕ Add Medicine")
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

                try {
                    int    qty   = Integer.parseInt(qtyStr);
                    double price = Double.parseDouble(priceStr);

                    if (update) {
                        db.updateMedicine(id, name, category, qty, price);
                        Toast.makeText(this, "✅ Medicine Updated", Toast.LENGTH_SHORT).show();
                    } else {
                        db.addMedicine(pharmacyId, name, category, qty, price);
                        Toast.makeText(this, "✅ Medicine Added", Toast.LENGTH_SHORT).show();
                    }

                    loadMedicines();
                    dialog.dismiss();

                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid quantity or price", Toast.LENGTH_SHORT).show();
                }
            }));

        dialog.show();
    }

    // ====================================================
    // LONG PRESS: EDIT / DELETE
    // ====================================================
    private void showActionDialog(int position) {
        // Guard against the "no medicines" placeholder row
        if (medicineIds.isEmpty()) return;

        new AlertDialog.Builder(this)
            .setTitle("Medicine Action")
            .setItems(new String[]{"✏️ Edit", "🗑️ Delete"}, (dialog, which) -> {
                int id = medicineIds.get(position);
                if (which == 0) {
                    showMedicineDialog(true, id);
                } else {
                    new AlertDialog.Builder(this)
                        .setTitle("Confirm Delete")
                        .setMessage("Remove this medicine from your pharmacy?")
                        .setPositiveButton("Delete", (d2, w) -> {
                            db.deleteMedicine(id);
                            loadMedicines();
                            Toast.makeText(this, "Medicine Deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                }
            })
            .show();
    }
}
