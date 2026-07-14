package com.example.patientapp;


import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.patientapp.database.DatabaseHelper;

import java.util.ArrayList;



public class ManageMedicinesActivity extends AppCompatActivity {


    ListView listMedicines;

    Button btnAddMedicine;


    DatabaseHelper db;


    ArrayList<String> medicineList;

    ArrayList<Integer> medicineIds;


    ArrayAdapter<String> adapter;



    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_manage_medicines);



        listMedicines=findViewById(R.id.listMedicines);

        btnAddMedicine=findViewById(R.id.btnAddMedicine);



        db=new DatabaseHelper(this);



        medicineList=new ArrayList<>();

        medicineIds=new ArrayList<>();



        adapter=new ArrayAdapter<>(

                this,

                android.R.layout.simple_list_item_1,

                medicineList

        );



        listMedicines.setAdapter(adapter);



        getMedicines();



        btnAddMedicine.setOnClickListener(v -> {

            showMedicineDialog(false,0);

        });



        listMedicines.setOnItemLongClickListener(

                (parent,view,position,id)->{


                    showActionDialog(position);


                    return true;

                });


    }



    //=========================
    // READ / GET MEDICINES
    //=========================


    private void getMedicines(){


        medicineList.clear();

        medicineIds.clear();



        Cursor cursor=db.getReadableDatabase()

                .rawQuery(

                        "SELECT id,name,category,quantity,price FROM medicines",

                        null);



        while(cursor.moveToNext()){


            medicineIds.add(

                    cursor.getInt(0)

            );



            medicineList.add(

                    "💊 "+cursor.getString(1)

                            +

                            "\nCategory: "+cursor.getString(2)

                            +

                            "\nQuantity: "+cursor.getInt(3)

                            +

                            "\nPrice: "+cursor.getDouble(4)

            );

        }



        cursor.close();


        adapter.notifyDataSetChanged();


    }






    //=========================
    // CREATE + UPDATE DIALOG
    //=========================


    private void showMedicineDialog(boolean update,int id){



        LinearLayout layout=new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);



        EditText name=new EditText(this);

        name.setHint("Medicine Name");



        EditText category=new EditText(this);

        category.setHint("Category");



        EditText quantity=new EditText(this);

        quantity.setHint("Quantity");

        quantity.setInputType(2);



        EditText price=new EditText(this);

        price.setHint("Price");

        price.setInputType(2);



        layout.addView(name);

        layout.addView(category);

        layout.addView(quantity);

        layout.addView(price);





        AlertDialog dialog=new AlertDialog.Builder(this)

                .setTitle(update?

                        "Update Medicine":

                        "Add Medicine")

                .setView(layout)

                .setPositiveButton("Save",null)

                .setNegativeButton("Cancel",null)

                .create();




        dialog.setOnShowListener(d->{


            dialog.getButton(

                    AlertDialog.BUTTON_POSITIVE

            ).setOnClickListener(v->{



                if(update){


                    db.updateMedicine(

                            id,

                            name.getText().toString(),

                            category.getText().toString(),

                            Integer.parseInt(
                                    quantity.getText().toString()),

                            Double.parseDouble(
                                    price.getText().toString())

                    );



                }

                else{


                    db.addMedicine(

                            1,

                            name.getText().toString(),

                            category.getText().toString(),

                            Integer.parseInt(
                                    quantity.getText().toString()),

                            Double.parseDouble(
                                    price.getText().toString())

                    );


                }



                getMedicines();


                dialog.dismiss();



            });


        });



        dialog.show();


    }







    //=========================
    // UPDATE / DELETE MENU
    //=========================


    private void showActionDialog(int position){


        String[] options={

                "Edit",

                "Delete"

        };



        new AlertDialog.Builder(this)

                .setTitle("Medicine Action")

                .setItems(options,(dialog,which)->{


                    int id=medicineIds.get(position);



                    if(which==0){


                        showMedicineDialog(

                                true,

                                id

                        );


                    }



                    else{


                        db.deleteMedicine(id);


                        getMedicines();



                        Toast.makeText(

                                this,

                                "Deleted",

                                Toast.LENGTH_SHORT

                        ).show();


                    }


                })

                .show();



    }



}