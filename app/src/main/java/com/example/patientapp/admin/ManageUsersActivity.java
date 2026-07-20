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

public class ManageUsersActivity extends AppCompatActivity {

    class UserItem {
        int id;
        String name;
        String phone;
        String email;
        String role;
        public UserItem(int id, String name, String phone, String email, String role) {
            this.id = id; this.name = name; this.phone = phone; this.email = email; this.role = role;
        }
    }

    ListView              listUsers;
    Button                btnAddUser;
    DatabaseHelper        db;
    ArrayList<UserItem>   userList;
    UserAdapter           adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        listUsers  = findViewById(R.id.listUsers);
        btnAddUser = findViewById(R.id.btnAddUser);
        db         = new DatabaseHelper(this);
        userList   = new ArrayList<>();

        adapter = new UserAdapter();
        listUsers.setAdapter(adapter);

        loadUsers();

        btnAddUser.setOnClickListener(v -> showAddUserDialog());

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_admin_users);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_admin_dashboard) {
                    Intent i = new Intent(this, AdminDashboardActivity.class);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_admin_users) {
                    return true;
                } else if (itemId == R.id.nav_admin_pharmacy) {
                    Intent i = new Intent(this, ManagePharmacyActivity.class);
                    startActivity(i);
                    overridePendingTransition(0, 0);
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
        loadUsers();
    }

    // ====================================================
    // LOAD ALL USERS (excluding System_Admin)
    // ====================================================
    private void loadUsers() {
        userList.clear();

        Cursor c = db.getAllUsers();
        while (c.moveToNext()) {
            int    id       = c.getInt(c.getColumnIndexOrThrow("id"));
            String fullname = c.getString(c.getColumnIndexOrThrow("fullname"));
            String phone    = c.getString(c.getColumnIndexOrThrow("phone"));
            String email    = c.getString(c.getColumnIndexOrThrow("email"));
            String role     = c.getString(c.getColumnIndexOrThrow("role"));

            if ("System_Admin".equals(role)) continue;

            userList.add(new UserItem(id, fullname, phone, email, role));
        }
        c.close();
        adapter.notifyDataSetChanged();
    }

    // ====================================================
    // ADD USER DIALOG
    // ====================================================
    private void showAddUserDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText etName  = new EditText(this); etName.setHint("Full Name");
        EditText etPhone = new EditText(this); etPhone.setHint("Phone");
        EditText etEmail = new EditText(this); etEmail.setHint("Email");
        EditText etPass  = new EditText(this); etPass.setHint("Password");
        
        Spinner spinnerRole = new Spinner(this);
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, new String[]{"Customer", "Pharmacy_Owner"});
        spinnerRole.setAdapter(roleAdapter);

        layout.addView(etName);
        layout.addView(etPhone);
        layout.addView(etEmail);
        layout.addView(etPass);
        layout.addView(spinnerRole);

        new AlertDialog.Builder(this)
            .setTitle("Add New User")
            .setView(layout)
            .setPositiveButton("Save", (d, w) -> {
                String name = etName.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String pass = etPass.getText().toString().trim();
                String role = spinnerRole.getSelectedItem().toString();

                if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean registered = db.registerUser(name, phone, email, pass, role);
                if (registered) {
                    Toast.makeText(this, "User added successfully", Toast.LENGTH_SHORT).show();
                    loadUsers();
                } else {
                    Toast.makeText(this, "Email already exists", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // ====================================================
    // EDIT USER DIALOG
    // ====================================================
    private void editUser(int id) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        EditText etName  = new EditText(this); etName.setHint("Full Name");
        EditText etPhone = new EditText(this); etPhone.setHint("Phone");
        EditText etEmail = new EditText(this); etEmail.setHint("Email");

        Cursor c = db.getUserById(id);
        if (c.moveToFirst()) {
            etName.setText(c.getString(c.getColumnIndexOrThrow("fullname")));
            etPhone.setText(c.getString(c.getColumnIndexOrThrow("phone")));
            etEmail.setText(c.getString(c.getColumnIndexOrThrow("email")));
        }
        c.close();

        layout.addView(etName);
        layout.addView(etPhone);
        layout.addView(etEmail);

        new AlertDialog.Builder(this)
            .setTitle("Update User")
            .setView(layout)
            .setPositiveButton("Update", (d, w) -> {
                db.adminUpdateUser(id,
                    etName.getText().toString(),
                    etPhone.getText().toString(),
                    etEmail.getText().toString());
                loadUsers();
                Toast.makeText(this, "User Updated", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // ====================================================
    // CUSTOM ADAPTER
    // ====================================================
    class UserAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return userList.size();
        }

        @Override
        public Object getItem(int position) {
            return userList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ManageUsersActivity.this).inflate(R.layout.item_user, parent, false);
            }

            TextView tvUserIcon = convertView.findViewById(R.id.tvUserIcon);
            TextView tvUserName = convertView.findViewById(R.id.tvUserName);
            TextView tvUserRole = convertView.findViewById(R.id.tvUserRole);
            TextView tvUserContact = convertView.findViewById(R.id.tvUserContact);
            ImageButton btnEditUser = convertView.findViewById(R.id.btnEditUser);
            ImageButton btnDeleteUser = convertView.findViewById(R.id.btnDeleteUser);

            UserItem user = userList.get(position);

            tvUserName.setText(user.name);
            tvUserRole.setText(user.role);
            tvUserContact.setText("📧 " + user.email + "\n📞 " + user.phone);
            
            if (user.name != null && !user.name.isEmpty()) {
                tvUserIcon.setText(String.valueOf(user.name.charAt(0)).toUpperCase());
            }

            if ("Pharmacy_Owner".equals(user.role)) {
                tvUserRole.setTextColor(getResources().getColor(R.color.secondary, null));
                tvUserIcon.setBackgroundTintList(getResources().getColorStateList(R.color.secondary, null));
            } else {
                tvUserRole.setTextColor(getResources().getColor(R.color.primary, null));
                tvUserIcon.setBackgroundTintList(getResources().getColorStateList(R.color.medical_blue_light, null));
            }

            btnEditUser.setOnClickListener(v -> editUser(user.id));

            btnDeleteUser.setOnClickListener(v -> {
                new AlertDialog.Builder(ManageUsersActivity.this)
                    .setTitle("Confirm Delete")
                    .setMessage("Are you sure you want to delete user: " + user.name + "?")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.deleteUser(user.id);
                        loadUsers();
                        Toast.makeText(ManageUsersActivity.this, "User Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            });

            return convertView;
        }
    }
}
