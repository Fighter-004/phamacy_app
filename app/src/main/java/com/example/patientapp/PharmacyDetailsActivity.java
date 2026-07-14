package com.example.patientapp;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;

public class PharmacyDetailsActivity extends AppCompatActivity implements OnMapReadyCallback {

    TextView tvName, tvLocation, tvPhone, tvMedicineInfo;
    Button btnCall, btnMaps;
    String pName, pLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_details);

        tvName = findViewById(R.id.tvDetailPharmacyName);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvPhone = findViewById(R.id.tvDetailPhone);
        tvMedicineInfo = findViewById(R.id.tvMedicineInfo);
        btnCall = findViewById(R.id.btnCallPharmacy);
        btnMaps = findViewById(R.id.btnOpenMaps);

        Intent intent = getIntent();
        pName = intent.getStringExtra("name");
        pLocation = intent.getStringExtra("location");
        String phone = intent.getStringExtra("phone");
        String medicine = intent.getStringExtra("medicine");
        String price = intent.getStringExtra("price");

        tvName.setText(pName);
        tvLocation.setText(pLocation);
        tvPhone.setText(phone);

        if (medicine != null && price != null) {
            tvMedicineInfo.setText("💊 " + medicine + "\nPrice: TZS " + price);
        } else {
            tvMedicineInfo.setText("Browse medicines in search to see stock.");
        }

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnCall.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + phone));
            startActivity(callIntent);
        });

        btnMaps.setOnClickListener(v -> {
            String query = Uri.encode(pName + " " + pLocation);
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + query);
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback to web browser
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + query));
                startActivity(webIntent);
            }
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        LatLng pharmacyLatLng = null;

        // Try to find exact location using Geocoder
        Geocoder geocoder = new Geocoder(this);
        try {
            String fullAddress = pName + ", " + pLocation;
            List<Address> addresses = geocoder.getFromLocationName(fullAddress, 1);

            if (addresses != null && !addresses.isEmpty()) {
                Address address = addresses.get(0);
                pharmacyLatLng = new LatLng(address.getLatitude(), address.getLongitude());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Fallback to city-based coordinates if Geocoder failed
        if (pharmacyLatLng == null) {
            if (pLocation.contains("Dar es Salaam")) {
                pharmacyLatLng = new LatLng(-6.7924, 39.2083);
            } else if (pLocation.contains("Mwanza")) {
                pharmacyLatLng = new LatLng(-2.5167, 32.9000);
            } else if (pLocation.contains("Arusha")) {
                pharmacyLatLng = new LatLng(-3.3731, 36.6853);
            } else {
                pharmacyLatLng = new LatLng(-6.3690, 34.8888); // Default Tanzania center
            }
        }

        googleMap.addMarker(new MarkerOptions()
                .position(pharmacyLatLng)
                .title(pName)
                .snippet(pLocation));
        
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(pharmacyLatLng, 15f));
        googleMap.getUiSettings().setZoomControlsEnabled(true);
    }
}
