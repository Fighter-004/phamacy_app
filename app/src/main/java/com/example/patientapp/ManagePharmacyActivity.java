package com.example.patientapp;


import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


import com.example.patientapp.database.DatabaseHelper;


import java.util.ArrayList;



public class ManagePharmacyActivity extends AppCompatActivity {



    ListView listPharmacy;

    Button btnAddPharmacy;


    DatabaseHelper db;


    ArrayList<String> pharmacyList;

    ArrayList<Integer> pharmacyIds;


    ArrayAdapter<String> adapter;




    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_manage_pharmacy);



        listPharmacy=findViewById(R.id.listPharmacy);

        btnAddPharmacy=findViewById(R.id.btnAddPharmacy);



        db=new DatabaseHelper(this);



        pharmacyList=new ArrayList<>();

        pharmacyIds=new ArrayList<>();



        adapter=new ArrayAdapter<>(

                this,

                android.R.layout.simple_list_item_1,

                pharmacyList

        );



        listPharmacy.setAdapter(adapter);



        getPharmacy();




        btnAddPharmacy.setOnClickListener(v -> {


            showPharmacyDialog(false,0);


        });





        listPharmacy.setOnItemLongClickListener(

                (parent,view,position,id)->{


                    showActionDialog(position);


                    return true;


                });


    }






    //==========================
    // READ / GET PHARMACY
    //==========================


    private void getPharmacy(){


        pharmacyList.clear();

        pharmacyIds.clear();



        Cursor cursor=db.getReadableDatabase()

                .rawQuery(

                        "SELECT * FROM pharmacy",

                        null);



        while(cursor.moveToNext()){


            pharmacyIds.add(

                    cursor.getInt(0)

            );



            pharmacyList.add(

                    "🏥 "+cursor.getString(1)

                            +

                            "\nLocation: "

                            +cursor.getString(2)

                            +

                            "\nPhone: "

                            +cursor.getString(3)

            );


        }



        cursor.close();


        adapter.notifyDataSetChanged();



    }







    //==========================
    // ADD + UPDATE
    //==========================


    private void showPharmacyDialog(boolean update,int id){



        LinearLayout layout=new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);



        EditText name=new EditText(this);

        name.setHint("Pharmacy Name");



        EditText location=new EditText(this);

        location.setHint("Location");



        EditText phone=new EditText(this);

        phone.setHint("Phone");





        layout.addView(name);

        layout.addView(location);

        layout.addView(phone);






        AlertDialog dialog=new AlertDialog.Builder(this)


                .setTitle(

                        update ?

                                "Update Pharmacy"

                                :

                                "Add Pharmacy"

                )


                .setView(layout)


                .setPositiveButton(

                        "Save",

                        null

                )


                .setNegativeButton(

                        "Cancel",

                        null

                )


                .create();





        dialog.setOnShowListener(d->{


            dialog.getButton(

                    AlertDialog.BUTTON_POSITIVE

            ).setOnClickListener(v->{



                if(update){



                    db.updatePharmacy(

                            id,

                            name.getText().toString(),

                            location.getText().toString(),

                            phone.getText().toString()

                    );



                }

                else{


                    db.addPharmacy(

                            name.getText().toString(),

                            location.getText().toString(),

                            phone.getText().toString()

                    );


                }




                getPharmacy();



                dialog.dismiss();



            });


        });




        dialog.show();


    }







    //==========================
    // EDIT / DELETE
    //==========================


    private void showActionDialog(int position){



        String[] options={

                "Edit",

                "Delete"

        };



        new AlertDialog.Builder(this)

                .setTitle("Pharmacy Action")

                .setItems(options,(dialog,which)->{



                    int id=pharmacyIds.get(position);



                    if(which==0){



                        showPharmacyDialog(

                                true,

                                id

                        );



                    }

                    else{


                        db.deletePharmacy(id);



                        getPharmacy();



                        Toast.makeText(

                                this,

                                "Pharmacy Deleted",

                                Toast.LENGTH_SHORT

                        ).show();



                    }



                })

                .show();



    }



}