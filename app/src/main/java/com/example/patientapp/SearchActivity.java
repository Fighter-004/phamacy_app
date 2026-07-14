package com.example.patientapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.database.DatabaseHelper;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    EditText etSearch;
    ListView listView;
    TextView txtEmpty;
    Button btnSearch;

    DatabaseHelper db;

    ArrayList<Integer> medicineIds = new ArrayList<>();
    ArrayList<String> pharmacyNames = new ArrayList<>();
    ArrayList<String> pharmacyLocations = new ArrayList<>();
    ArrayList<String> pharmacyPhones = new ArrayList<>();
    ArrayList<String> medicineNames = new ArrayList<>();
    ArrayList<String> medicinePrices = new ArrayList<>();
    ArrayList<String> list;
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        etSearch = findViewById(R.id.etSearchMedicine);
        listView = findViewById(R.id.listMedicines);
        txtEmpty = findViewById(R.id.txtEmpty);
        btnSearch = findViewById(R.id.btnSearchMedicine);

        db = new DatabaseHelper(this);

        list = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                list
        );

        listView.setAdapter(adapter);

        int userId = getIntent().getIntExtra("userId", 0);

        // =========================
        // LIVE SEARCH (TEXT WATCHER)
        // =========================
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchMedicine(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // OPTIONAL BUTTON (still works)
        btnSearch.setOnClickListener(v ->
                searchMedicine(etSearch.getText().toString())
        );

        // =========================
        // CLICK ITEM → CHOOSE ACTION
        // =========================
        listView.setOnItemClickListener((parent, view, position, id) -> {

            int medicineId = medicineIds.get(position);
            String pName = pharmacyNames.get(position);
            String pLoc = pharmacyLocations.get(position);
            String pPhone = pharmacyPhones.get(position);
            String mName = medicineNames.get(position);
            String mPrice = medicinePrices.get(position);

            String[] options = {"View Pharmacy Details", "Save to Favorites"};

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Medicine Options")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // VIEW DETAILS
                            Intent intent = new Intent(this, PharmacyDetailsActivity.class);
                            intent.putExtra("name", pName);
                            intent.putExtra("location", pLoc);
                            intent.putExtra("phone", pPhone);
                            intent.putExtra("medicine", mName);
                            intent.putExtra("price", mPrice);
                            startActivity(intent);
                        } else {
                            // SAVE FAVORITE
                            boolean saved = db.saveMedicine(userId, medicineId);
                            Toast.makeText(this,
                                    saved ? "Saved to Favorites" : "Already Saved",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();

        });
    }

    // =========================
    // SEARCH METHOD
    // =========================
    private void searchMedicine(String keyword) {

        Cursor cursor = db.searchMedicines(keyword);

        list.clear();
        medicineIds.clear();
        pharmacyNames.clear();
        pharmacyLocations.clear();
        pharmacyPhones.clear();
        medicineNames.clear();
        medicinePrices.clear();

        if (cursor != null && cursor.moveToFirst()) {

            do {

                int medicineId = cursor.getInt(0);
                String name = cursor.getString(1);
                String category = cursor.getString(2);
                String price = cursor.getString(3);
                String pharmacy = cursor.getString(4);
                String location = cursor.getString(5);
                String phone = cursor.getString(6);

                medicineIds.add(medicineId);
                pharmacyNames.add(pharmacy);
                pharmacyLocations.add(location);
                pharmacyPhones.add(phone);
                medicineNames.add(name);
                medicinePrices.add(price);

                list.add(
                        "Medicine: " + name +
                                "\nPharmacy: " + pharmacy +
                                "\n📍 " + location
                );

            } while (cursor.moveToNext());

            txtEmpty.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);

        } else {

            listView.setVisibility(View.GONE);
            txtEmpty.setVisibility(View.VISIBLE);
            txtEmpty.setText("❌ No medicine found");
        }

        if (cursor != null)
            cursor.close();

        adapter.notifyDataSetChanged();
    }
}