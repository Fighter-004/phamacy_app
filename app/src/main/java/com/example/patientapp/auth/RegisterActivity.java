package com.example.patientapp.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;

public class RegisterActivity extends AppCompatActivity {

    EditText    etFullName, etPhone, etEmail, etPassword;
    RadioGroup  rgRole;
    RadioButton rbCustomer, rbPharmacyOwner;
    Button      btnRegister;
    TextView    txtLogin;

    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etFullName     = findViewById(R.id.etFullName);
        etPhone        = findViewById(R.id.etPhone);
        etEmail        = findViewById(R.id.etEmail);
        etPassword     = findViewById(R.id.etPassword);
        rgRole         = findViewById(R.id.rgRole);
        rbCustomer     = findViewById(R.id.rbCustomer);
        rbPharmacyOwner = findViewById(R.id.rbPharmacyOwner);
        btnRegister    = findViewById(R.id.btnRegister);
        txtLogin       = findViewById(R.id.txtLogin);

        db = new DatabaseHelper(this);

        // Default: Customer selected
        rbCustomer.setChecked(true);

        // ——— GO TO LOGIN ———
        txtLogin.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });

        // ——— REGISTER ———
        btnRegister.setOnClickListener(v -> {

            String fullname  = etFullName.getText().toString().trim();
            String phone     = etPhone.getText().toString().trim();
            String email     = etEmail.getText().toString().trim();
            String password  = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(fullname) || TextUtils.isEmpty(phone) ||
                TextUtils.isEmpty(email)    || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 4) {
                Toast.makeText(this, "Password must be at least 4 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // Determine selected role
            String role = rbPharmacyOwner.isChecked() ? "Pharmacy_Owner" : "Customer";

            boolean inserted = db.registerUser(fullname, phone, email, password, role);

            if (inserted) {
                String msg = role.equals("Pharmacy_Owner")
                    ? "Registered! Please login to set up your pharmacy."
                    : "Registration successful! Please login.";
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Email already registered", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
