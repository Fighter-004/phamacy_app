package com.example.patientapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.example.patientapp.database.DatabaseHelper;
import com.google.android.material.navigation.NavigationView;

public class AdminDashboardActivity extends AppCompatActivity {


    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;


    TextView txtUsers;
    TextView txtMedicines;
    TextView txtPharmacies;
    TextView txtFavorites;


    DatabaseHelper db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);


        // CONNECT VIEWS

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        toolbar = findViewById(R.id.adminToolbar);


        txtUsers = findViewById(R.id.txtUsers);
        txtMedicines = findViewById(R.id.txtMedicines);
        txtPharmacies = findViewById(R.id.txtPharmacies);
        txtFavorites = findViewById(R.id.txtFavorites);


        db = new DatabaseHelper(this);



        // TOOLBAR + DRAWER

        setSupportActionBar(toolbar);


        ActionBarDrawerToggle toggle =
                new ActionBarDrawerToggle(
                        this,
                        drawerLayout,
                        toolbar,
                        R.string.open,
                        R.string.close
                );


        drawerLayout.addDrawerListener(toggle);

        toggle.syncState();



        // LOAD DASHBOARD DATA

        loadDashboardData();




        // DRAWER CLICK EVENTS

        navigationView.setNavigationItemSelectedListener(
                item -> {


                    int id = item.getItemId();


                    if(id == R.id.nav_dashboard){

                        drawerLayout.closeDrawers();

                    }


                    else if(id == R.id.nav_users){


                        startActivity(
                                new Intent(
                                        this,
                                        ManageUsersActivity.class
                                )
                        );

                    }


                    else if(id == R.id.nav_medicines){


                        startActivity(
                                new Intent(
                                        this,
                                        ManageMedicinesActivity.class
                                )
                        );

                    }


                    else if(id == R.id.nav_pharmacy){


                        startActivity(
                                new Intent(
                                        this,
                                        ManagePharmacyActivity.class
                                )
                        );

                    }


                    else if(id == R.id.nav_reports){


                        startActivity(
                                new Intent(
                                        this,
                                        ReportsActivity.class
                                )
                        );

                    }


                    else if(id == R.id.nav_settings){


                        startActivity(
                                new Intent(
                                        this,
                                        SettingsActivity.class
                                )
                        );

                    }


                    else if(id == R.id.nav_logout){


                        Intent intent =
                                new Intent(
                                        this,
                                        LoginActivity.class
                                );


                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );


                        startActivity(intent);

                        finish();

                    }


                    drawerLayout.closeDrawers();

                    return true;

                });


    }



    private void loadDashboardData(){


        // USERS

        Cursor users =
                db.getReadableDatabase()
                        .rawQuery(
                                "SELECT COUNT(*) FROM users",
                                null
                        );


        if(users.moveToFirst()){

            txtUsers.setText(
                    users.getInt(0) + " Users"
            );

        }

        users.close();



        // MEDICINES

        txtMedicines.setText(
                db.countMedicines()
                        + " Medicines"
        );



        // PHARMACIES

        txtPharmacies.setText(
                db.countPharmacies()
                        + " Pharmacies"
        );



        // FAVORITES

        Cursor fav =
                db.getReadableDatabase()
                        .rawQuery(
                                "SELECT COUNT(*) FROM favorites",
                                null
                        );


        if(fav.moveToFirst()){

            txtFavorites.setText(
                    fav.getInt(0)
                            + " Favorites"
            );

        }

        fav.close();


    }


}