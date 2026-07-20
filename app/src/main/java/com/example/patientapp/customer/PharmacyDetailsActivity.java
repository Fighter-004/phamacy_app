package com.example.patientapp.customer;

import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import java.util.Locale;

public class PharmacyDetailsActivity extends AppCompatActivity {

    WebView mapView;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_details);

        userId = getIntent().getIntExtra("userId", 0);
        String name     = getIntent().getStringExtra("name");
        String address  = getIntent().getStringExtra("address");
        String phone    = getIntent().getStringExtra("phone");
        String medicine = getIntent().getStringExtra("medicine");
        String price    = getIntent().getStringExtra("price");
        double distance = getIntent().getDoubleExtra("distance", -1);
        double lat      = getIntent().getDoubleExtra("lat", 0);
        double lng      = getIntent().getDoubleExtra("lng", 0);

        TextView tvName     = findViewById(R.id.tvPharmacyName);
        TextView tvAddress  = findViewById(R.id.tvPharmacyLocation);
        TextView tvPhone    = findViewById(R.id.tvPharmacyPhone);
        TextView tvMedicine = findViewById(R.id.tvMedicineName);
        TextView tvPrice    = findViewById(R.id.tvMedicinePrice);
        TextView tvDistance = findViewById(R.id.tvDistance);
        mapView             = findViewById(R.id.mapView);

        tvName.setText((name != null ? name : "—"));
        tvAddress.setText("📍 " + (address != null ? address : "—"));
        tvPhone.setText("📞 " + (phone != null ? phone : "—"));
        if (medicine == null || medicine.isEmpty()) {
            findViewById(R.id.cvMedicineCard).setVisibility(android.view.View.GONE);
            findViewById(R.id.tvSearchedMedicineLabel).setVisibility(android.view.View.GONE);
            tvDistance.setVisibility(android.view.View.GONE);
        } else {
            tvMedicine.setText(medicine);
            tvPrice.setText("TZS " + (price != null ? price : "—"));
            
            if (distance >= 0 && distance < Double.MAX_VALUE) {
                tvDistance.setText(String.format(Locale.getDefault(), "📏 %.1f km from your location", distance));
            } else {
                tvDistance.setText("📏 Distance unavailable");
            }
        }

        // Map Setup (Leaflet WebView)
        WebSettings webSettings = mapView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        mapView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                if (lat != 0 || lng != 0) {
                    mapView.evaluateJavascript("initMap(" + lat + ", " + lng + ", 16, false);", null);
                    mapView.evaluateJavascript("setMarker(" + lat + ", " + lng + ", true);", null);
                } else {
                    mapView.evaluateJavascript("initMap(-6.8235, 39.2695, 12, false);", null);
                }
            }
        });
        mapView.loadUrl("file:///android_asset/leaflet_map.html");

        // BOTTOM NAVIGATION
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        if (bottomNavigationView != null) {
            // We aren't exactly on a root page, but we can highlight home or leave it unhighlighted.
            // Let's highlight nothing by default since it's a detail view, but handle clicks.
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_bottom_home) {
                    Intent i = new Intent(this, MainActivity.class);
                    i.putExtra("userId", userId);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_search) {
                    Intent i = new Intent(this, SearchActivity.class);
                    i.putExtra("userId", userId);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_favorites) {
                    Intent i = new Intent(this, SavedActivity.class);
                    i.putExtra("userId", userId);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    overridePendingTransition(0, 0);
                    return true;
                } else if (itemId == R.id.nav_bottom_profile) {
                    Intent i = new Intent(this, com.example.patientapp.auth.ProfileActivity.class);
                    i.putExtra("userId", userId);
                    i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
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
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }
}
