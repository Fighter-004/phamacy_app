package com.example.patientapp.auth;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.R;
import com.example.patientapp.admin.AdminDashboardActivity;
import com.example.patientapp.customer.MainActivity;
import com.example.patientapp.database.DatabaseHelper;
import com.example.patientapp.pharmacy.CreatePharmacyActivity;
import com.example.patientapp.pharmacy.PharmacyDashboardActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button   btnLogin;
    TextView txtRegister;

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin   = findViewById(R.id.btnLogin);
        txtRegister = findViewById(R.id.txtRegister);

        db = new DatabaseHelper(this);

        // ——— LOGIN ———
        btnLogin.setOnClickListener(v -> {
            String email    = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Cursor cursor = db.loginAndGetUser(email, password);

            if (cursor != null && cursor.moveToFirst()) {

                int    userId   = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String fullname = cursor.getString(cursor.getColumnIndexOrThrow("fullname"));
                String role     = cursor.getString(cursor.getColumnIndexOrThrow("role"));
                cursor.close();

                routeByRole(userId, fullname, email, role);

            } else {
                if (cursor != null) cursor.close();
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
        });

        // ——— GO TO REGISTER ———
        txtRegister.setOnClickListener(v ->
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class))
        );
    }

    // ====================================================
    // ROLE-BASED ROUTING
    // ====================================================
    private void routeByRole(int userId, String fullname, String email, String role) {

        Intent intent;

        switch (role) {

            case "System_Admin":
                intent = new Intent(this, AdminDashboardActivity.class);
                intent.putExtra("userId",   userId);
                intent.putExtra("fullname", fullname);
                break;

            case "Pharmacy_Owner":
                // Check if this owner already created their pharmacy
                Cursor phCursor = db.getPharmacyByOwnerId(userId);
                boolean hasPharmacy = phCursor != null && phCursor.moveToFirst();
                int pharmacyId = hasPharmacy ? phCursor.getInt(phCursor.getColumnIndexOrThrow("id")) : 0;
                if (phCursor != null) phCursor.close();

                if (hasPharmacy) {
                    intent = new Intent(this, PharmacyDashboardActivity.class);
                    intent.putExtra("pharmacyId", pharmacyId);
                } else {
                    intent = new Intent(this, CreatePharmacyActivity.class);
                }
                intent.putExtra("userId",   userId);
                intent.putExtra("fullname", fullname);
                intent.putExtra("email",    email);
                break;

            default: // Customer
                intent = new Intent(this, MainActivity.class);
                intent.putExtra("userId",   userId);
                intent.putExtra("fullname", fullname);
                intent.putExtra("email",    email);
                break;
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
