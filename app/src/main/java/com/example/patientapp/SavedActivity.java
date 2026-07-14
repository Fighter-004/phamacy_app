package com.example.patientapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.database.DatabaseHelper;

import java.util.ArrayList;

public class SavedActivity extends AppCompatActivity {

    ListView listView;
    TextView txtEmpty;

    DatabaseHelper db;

    ArrayList<String> list;
    ArrayAdapter<String> adapter;

    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved);

        listView = findViewById(R.id.listSaved);
        txtEmpty = findViewById(R.id.txtEmptySaved);

        db = new DatabaseHelper(this);

        list = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                list
        );

        listView.setAdapter(adapter);

        userId = getIntent().getIntExtra("userId", 0);

        loadFavorites(userId);
    }

    private void loadFavorites(int userId) {

        list.clear();

        Cursor cursor = db.getSavedMedicines(userId);

        if (cursor == null || !cursor.moveToFirst()) {

            txtEmpty.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);

            if (cursor != null) cursor.close();

            adapter.notifyDataSetChanged();
            return;
        }

        do {

            String medicine = cursor.getString(0);
            String category = cursor.getString(1);
            String price = cursor.getString(2);
            String pharmacy = cursor.getString(3);

            list.add(
                    medicine +
                            "\nCategory: " + category +
                            "\nPrice: " + price +
                            "\nPharmacy: " + pharmacy
            );

        } while (cursor.moveToNext());

        cursor.close();

        txtEmpty.setVisibility(View.GONE);
        listView.setVisibility(View.VISIBLE);

        adapter.notifyDataSetChanged();
    }
}