package com.example.patientapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.database.DatabaseHelper;


public class LoginActivity extends AppCompatActivity {


    EditText etEmail, etPassword;

    Button btnLogin;

    TextView txtRegister;


    DatabaseHelper databaseHelper;



    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);



        etEmail = findViewById(R.id.etEmail);

        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);

        txtRegister = findViewById(R.id.txtRegister);



        databaseHelper = new DatabaseHelper(this);




        btnLogin.setOnClickListener(v -> {



            String email =
                    etEmail.getText().toString().trim();


            String password =
                    etPassword.getText().toString().trim();




            if(email.isEmpty() || password.isEmpty()){


                Toast.makeText(
                        this,
                        "Please fill all fields",
                        Toast.LENGTH_SHORT
                ).show();


                return;

            }





            // ==========================
            // ADMIN LOGIN
            // ==========================


            if(email.equals("admin@gmail.com")
                    &&
                    password.equals("admin123")){


                Intent intent =
                        new Intent(
                                LoginActivity.this,
                                AdminDashboardActivity.class
                        );


                startActivity(intent);


                finish();


                return;


            }





            // ==========================
            // NORMAL USER LOGIN
            // ==========================


            Cursor cursor =
                    databaseHelper.loginAndGetUser(
                            email,
                            password
                    );



            if(cursor != null && cursor.moveToFirst()){



                int userId =
                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")
                        );



                String fullname =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("fullname")
                        );



                String userEmail =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("email")
                        );

                String role =
                        cursor.getString(
                                cursor.getColumnIndexOrThrow("role")
                        );

                cursor.close();


                Intent intent;

                if ("Pharmacy Owner".equals(role)) {
                    intent = new Intent(LoginActivity.this, PharmacyDashboardActivity.class);
                } else {
                    intent = new Intent(LoginActivity.this, MainActivity.class);
                }

                intent.putExtra(
                        "userId",
                        userId
                );



                intent.putExtra(
                        "fullname",
                        fullname
                );



                intent.putExtra(
                        "email",
                        userEmail
                );



                startActivity(intent);


                finish();





            }else{



                if(cursor != null){

                    cursor.close();

                }



                Toast.makeText(
                        this,
                        "Invalid Email or Password",
                        Toast.LENGTH_SHORT
                ).show();


            }



        });






        txtRegister.setOnClickListener(v -> {


            Intent intent =
                    new Intent(
                            LoginActivity.this,
                            RegisterActivity.class
                    );


            startActivity(intent);



        });



    }


}