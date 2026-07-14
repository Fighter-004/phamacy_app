package com.example.menupractices;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;
    TextView txtInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);
        txtInfo = findViewById(R.id.txtInfo);

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.open,
                R.string.close
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_first) {

                txtInfo.setText("FIRST YEAR\n\nSubjects:\n• Programming\n• Mathematics\n• English");

            } else if (id == R.id.nav_second) {

                txtInfo.setText("SECOND YEAR\n\nSubjects:\n• Data Structures\n• Database\n• Object Oriented Programming");

            } else if (id == R.id.nav_third) {

                txtInfo.setText("THIRD YEAR\n\nSubjects:\n• Mobile Application Development\n• Networking\n• Software Engineering");
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }
}