package com.example.patientapp;


import android.database.Cursor;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;


import com.example.patientapp.database.DatabaseHelper;


import java.util.ArrayList;



public class ManageUsersActivity extends AppCompatActivity {



    ListView listUsers;


    DatabaseHelper db;


    ArrayList<String> userList;

    ArrayList<Integer> userIds;


    ArrayAdapter<String> adapter;





    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_manage_users);



        listUsers=findViewById(R.id.listUsers);


        db=new DatabaseHelper(this);



        userList=new ArrayList<>();

        userIds=new ArrayList<>();



        adapter=new ArrayAdapter<>(

                this,

                android.R.layout.simple_list_item_1,

                userList

        );



        listUsers.setAdapter(adapter);



        getUsers();




        listUsers.setOnItemLongClickListener(

                (parent,view,position,id)->{


                    showUserOptions(position);


                    return true;


                });


    }






    //=========================
    // GET USERS
    //=========================


    private void getUsers(){


        userList.clear();

        userIds.clear();



        Cursor cursor=db.getReadableDatabase()

                .rawQuery(

                        "SELECT * FROM users",

                        null);



        while(cursor.moveToNext()){



            userIds.add(

                    cursor.getInt(0)

            );



            userList.add(


                    "👤 Name: "

                            +cursor.getString(1)

                            +

                            "\n📞 Phone: "

                            +cursor.getString(2)

                            +

                            "\n📧 Email: "

                            +cursor.getString(3)



            );



        }



        cursor.close();


        adapter.notifyDataSetChanged();



    }







    //=========================
    // EDIT USER
    //=========================


    private void editUser(int id){



        LinearLayout layout=new LinearLayout(this);

        layout.setOrientation(

                LinearLayout.VERTICAL

        );



        EditText name=new EditText(this);

        name.setHint("Full Name");



        EditText phone=new EditText(this);

        phone.setHint("Phone");



        EditText email=new EditText(this);

        email.setHint("Email");



        layout.addView(name);

        layout.addView(phone);

        layout.addView(email);






        new AlertDialog.Builder(this)

                .setTitle("Update User")

                .setView(layout)


                .setPositiveButton("Update",(d,w)->{



                    db.adminUpdateUser(

                            id,

                            name.getText().toString(),

                            phone.getText().toString(),

                            email.getText().toString()

                    );



                    getUsers();



                })


                .setNegativeButton("Cancel",null)


                .show();



    }







    //=========================
    // DELETE / EDIT MENU
    //=========================


    private void showUserOptions(int position){



        String[] options={

                "Edit User",

                "Delete User"

        };



        new AlertDialog.Builder(this)

                .setTitle("User Action")

                .setItems(options,(dialog,which)->{



                    int id=userIds.get(position);



                    if(which==0){


                        editUser(id);


                    }

                    else{


                        db.deleteUser(id);


                        getUsers();



                        Toast.makeText(

                                this,

                                "User Deleted",

                                Toast.LENGTH_SHORT

                        ).show();


                    }



                })

                .show();



    }




}