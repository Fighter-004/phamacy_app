package com.example.patientapp.pharmacy;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.example.patientapp.R;
import com.example.patientapp.database.DatabaseHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.util.Locale;

public class CreatePharmacyActivity extends AppCompatActivity {

    private static final int REQUEST_LOCATION = 101;

    EditText   etPharmacyName, etAddress, etPhone;
    Button     btnGetLocation, btnSave;
    TextView   tvLocationStatus;
    WebView    mapView;

    DatabaseHelper            db;
    FusedLocationProviderClient fusedClient;

    double latitude  = 0;
    double longitude = 0;
    int    userId;
    String fullname, email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_pharmacy);

        userId   = getIntent().getIntExtra("userId", 0);
        fullname = getIntent().getStringExtra("fullname");
        email    = getIntent().getStringExtra("email");

        db           = new DatabaseHelper(this);
        fusedClient  = LocationServices.getFusedLocationProviderClient(this);

        etPharmacyName   = findViewById(R.id.etPharmacyName);
        etAddress        = findViewById(R.id.etAddress);
        etPhone          = findViewById(R.id.etPharmacyPhone);
        btnGetLocation   = findViewById(R.id.btnGetLocation);
        btnSave          = findViewById(R.id.btnSavePharmacy);
        tvLocationStatus = findViewById(R.id.tvLocationStatus);
        mapView          = findViewById(R.id.mapView);

        // Setup MapView (Leaflet WebView)
        WebSettings webSettings = mapView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        mapView.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public void onMapTap(double lat, double lng) {
                runOnUiThread(() -> setPharmacyLocation(lat, lng));
            }
        }, "Android");
        
        mapView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Default center (e.g. Dar es Salaam)
                mapView.evaluateJavascript("initMap(-6.8235, 39.2695, 12, true);", null);
            }
        });
        mapView.loadUrl("file:///android_asset/leaflet_map.html");

        // ——— GET GPS LOCATION ———
        btnGetLocation.setOnClickListener(v -> requestLocation());

        // ——— SAVE PHARMACY ———
        btnSave.setOnClickListener(v -> savePharmacy());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    // ====================================================
    // SET PIN LOCATION
    // ====================================================
    private void setPharmacyLocation(double lat, double lng) {
        latitude = lat;
        longitude = lng;

        mapView.evaluateJavascript("setMarker(" + lat + ", " + lng + ", true);", null);
        tvLocationStatus.setText(String.format(Locale.getDefault(), "✅ Location set! (%.5f, %.5f)", lat, lng));
    }

    // ====================================================
    // REQUEST LOCATION PERMISSION + FETCH GPS
    // ====================================================
    private void requestLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION);
            return;
        }
        fetchLocation();
    }

    private void fetchLocation() {
        tvLocationStatus.setText("📍 Getting location...");

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                setPharmacyLocation(location.getLatitude(), location.getLongitude());
            } else {
                tvLocationStatus.setText("⚠️ Could not get location. Try moving outdoors and retry.");
            }
        }).addOnFailureListener(e ->
            tvLocationStatus.setText("❌ Location error: " + e.getMessage())
        );
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION &&
            grantResults.length > 0 &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            fetchLocation();
        } else {
            Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    // ====================================================
    // SAVE PHARMACY
    // ====================================================
    private void savePharmacy() {
        String name    = etPharmacyName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String phone   = etPhone.getText().toString().trim();

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (latitude == 0 && longitude == 0) {
            Toast.makeText(this, "Please capture GPS location first", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean saved = db.createPharmacy(userId, name, address, phone, latitude, longitude);

        if (saved) {
            Toast.makeText(this, "🏥 Pharmacy created successfully!", Toast.LENGTH_SHORT).show();

            // Get the new pharmacy ID
            android.database.Cursor c = db.getPharmacyByOwnerId(userId);
            int pharmacyId = 0;
            if (c != null && c.moveToFirst()) {
                pharmacyId = c.getInt(c.getColumnIndexOrThrow("id"));
                c.close();
            }

            Intent intent = new Intent(this, PharmacyDashboardActivity.class);
            intent.putExtra("userId",     userId);
            intent.putExtra("fullname",   fullname);
            intent.putExtra("email",      email);
            intent.putExtra("pharmacyId", pharmacyId);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to save pharmacy. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
}
