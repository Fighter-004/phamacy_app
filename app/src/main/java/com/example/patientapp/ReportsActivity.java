package com.example.patientapp;


import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;


import androidx.appcompat.app.AppCompatActivity;


import com.example.patientapp.database.DatabaseHelper;



public class ReportsActivity extends AppCompatActivity {



    TextView txtReportUsers;
    TextView txtReportMedicine;
    TextView txtReportPharmacy;
    TextView txtReportFavorites;


    DatabaseHelper db;




    @Override
    protected void onCreate(Bundle savedInstanceState){


        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_reports);



        txtReportUsers=findViewById(R.id.txtReportUsers);

        txtReportMedicine=findViewById(R.id.txtReportMedicine);

        txtReportPharmacy=findViewById(R.id.txtReportPharmacy);

        txtReportFavorites=findViewById(R.id.txtReportFavorites);



        db=new DatabaseHelper(this);



        loadReports();



    }





    private void loadReports(){



        Cursor users =

                db.getReadableDatabase()

                        .rawQuery(

                                "SELECT COUNT(*) FROM users",

                                null);



        users.moveToFirst();


        txtReportUsers.setText(

                "👥 Total Users : "

                        + users.getInt(0)

        );



        users.close();




        txtReportMedicine.setText(

                "💊 Total Medicines : "

                        + db.countMedicines()

        );




        txtReportPharmacy.setText(

                "🏥 Total Pharmacies : "

                        + db.countPharmacies()

        );




        Cursor fav =

                db.getReadableDatabase()

                        .rawQuery(

                                "SELECT COUNT(*) FROM favorites",

                                null);



        fav.moveToFirst();



        txtReportFavorites.setText(

                "⭐ Total Favorites : "

                        + fav.getInt(0)

        );



        fav.close();



    }


}