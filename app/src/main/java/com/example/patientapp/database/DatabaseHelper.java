package com.example.patientapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "patient_app.db";
    private static final int DATABASE_VERSION = 2;

    // TABLES
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PHARMACY = "pharmacy";
    public static final String TABLE_MEDICINES = "medicines";
    public static final String TABLE_FAVORITES = "favorites";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // USERS
        db.execSQL(
                "CREATE TABLE " + TABLE_USERS + "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "fullname TEXT," +
                        "phone TEXT," +
                        "email TEXT UNIQUE," +
                        "password TEXT," +
                        "role TEXT)"
        );

        // PHARMACY
        db.execSQL(
                "CREATE TABLE " + TABLE_PHARMACY + "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT," +
                        "location TEXT," +
                        "phone TEXT)"
        );

        // MEDICINES
        db.execSQL(
                "CREATE TABLE " + TABLE_MEDICINES + "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "pharmacy_id INTEGER," +
                        "name TEXT," +
                        "category TEXT," +
                        "quantity INTEGER," +
                        "price REAL)"
        );

        // FAVORITES
        db.execSQL(
                "CREATE TABLE " + TABLE_FAVORITES + "(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "user_id INTEGER," +
                        "medicine_id INTEGER)"
        );

        insertDummyData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PHARMACY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        onCreate(db);
    }

    //==========================
    // REGISTER USER
    //==========================

    public boolean registerUser(String fullname,
                                String phone,
                                String email,
                                String password,
                                String role) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE email=?",
                new String[]{email}
        );

        if (cursor.moveToFirst()) {
            cursor.close();
            return false;
        }

        cursor.close();

        ContentValues values = new ContentValues();
        values.put("fullname", fullname);
        values.put("phone", phone);
        values.put("email", email);
        values.put("password", password);
        values.put("role", role);

        long result = db.insert(TABLE_USERS, null, values);

        return result != -1;
    }

    //==========================
    // LOGIN
    //==========================

    public boolean loginUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE email=? AND password=?",
                new String[]{email, password}
        );

        boolean exists = cursor.moveToFirst();

        cursor.close();

        return exists;
    }

    //==========================
    // LOGIN + USER DATA
    //==========================

    public Cursor loginAndGetUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM users WHERE email=? AND password=?",
                new String[]{email, password}
        );
    }
    //====================================
    // INSERT DUMMY DATA
    //====================================

    private void insertDummyData(SQLiteDatabase db) {

        db.execSQL(
                "INSERT INTO users(fullname, phone, email, password, role) VALUES" +
                        "('Hiba Pharmacy Owner', '0712345678', 'hiba@gmail.com', 'hirmi', 'Pharmacy Owner')"
        );

        db.execSQL(
                "INSERT INTO pharmacy(name,location,phone) VALUES" +
                        "('ABC Pharmacy','Dar es Salaam','0711111111')," +
                        "('Upendo Pharmacy','Mwanza','0722222222')," +
                        "('Afya Pharmacy','Arusha','0733333333')"
        );

        db.execSQL(
                "INSERT INTO medicines(pharmacy_id,name,category,quantity,price) VALUES" +

                        "(1,'Paracetamol 500mg','Tablets',100,500)," +
                        "(1,'Paracetamol Syrup','Syrup',50,2500)," +
                        "(1,'Amoxicillin 500mg','Capsules',80,1500)," +
                        "(1,'Azithromycin','Tablets',60,3500)," +
                        "(1,'Diclofenac','Tablets',70,1200)," +
                        "(1,'Omeprazole','Capsules',90,1800)," +

                        "(2,'Vitamin C','Vitamins',120,1000)," +
                        "(2,'Vitamin B Complex','Vitamins',100,2000)," +
                        "(2,'Zinc Tablets','Supplements',90,1500)," +
                        "(2,'Cough Syrup','Syrup',50,3000)," +
                        "(2,'Cetirizine','Tablets',70,1000)," +
                        "(2,'Loratadine','Tablets',80,1200)," +

                        "(3,'Ibuprofen 400mg','Tablets',90,800)," +
                        "(3,'Metronidazole','Tablets',70,1200)," +
                        "(3,'Artemether Lumefantrine','Tablets',60,4500)," +
                        "(3,'ORS','Powder',150,700)," +
                        "(3,'Aspirin','Tablets',100,600)," +
                        "(3,'Salbutamol','Inhaler',40,8000)," +
                        "(3,'Albendazole','Tablets',75,1000)," +
                        "(3,'Fluconazole','Capsules',55,2500)"
        );
    }

    //====================================
    // SEARCH MEDICINES
    //====================================

    public Cursor searchMedicines(String keyword) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(

                "SELECT medicines.id," +
                        "medicines.name," +
                        "medicines.category," +
                        "medicines.price," +
                        "pharmacy.name," +
                        "pharmacy.location," +
                        "pharmacy.phone " +

                        "FROM medicines " +

                        "INNER JOIN pharmacy " +

                        "ON medicines.pharmacy_id = pharmacy.id " +

                        "WHERE medicines.name LIKE ?",

                new String[]{
                        "%" + keyword + "%"
                });

    }

    //====================================
    // SAVE FAVORITE
    //====================================

    public boolean saveMedicine(int userId, int medicineId) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(

                "SELECT * FROM favorites WHERE user_id=? AND medicine_id=?",

                new String[]{
                        String.valueOf(userId),
                        String.valueOf(medicineId)
                });

        if (cursor.moveToFirst()) {

            cursor.close();
            return false;

        }

        cursor.close();

        ContentValues values = new ContentValues();

        values.put("user_id", userId);
        values.put("medicine_id", medicineId);

        long result = db.insert("favorites", null, values);

        return result != -1;

    }

    //====================================
    // GET SAVED MEDICINES
    //====================================

    public Cursor getSavedMedicines(int userId) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(

                "SELECT medicines.name," +
                        "medicines.category," +
                        "medicines.price," +
                        "pharmacy.name " +

                        "FROM favorites " +

                        "INNER JOIN medicines " +
                        "ON favorites.medicine_id = medicines.id " +

                        "INNER JOIN pharmacy " +
                        "ON medicines.pharmacy_id = pharmacy.id " +

                        "WHERE favorites.user_id=?",

                new String[]{
                        String.valueOf(userId)
                });

    }

    //====================================
    // REMOVE FAVORITE
    //====================================

    public boolean removeFavorite(int userId, int medicineId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(

                "favorites",

                "user_id=? AND medicine_id=?",

                new String[]{
                        String.valueOf(userId),
                        String.valueOf(medicineId)
                });

        return result > 0;

    }

    //====================================
    // COUNT FAVORITES
    //====================================

    public int countFavorites(int userId) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(

                "SELECT COUNT(*) FROM favorites WHERE user_id=?",

                new String[]{
                        String.valueOf(userId)
                });

        int count = 0;

        if (cursor.moveToFirst()) {

            count = cursor.getInt(0);

        }

        cursor.close();

        return count;

    }
    //====================================
    // GET USER BY ID
    //====================================

    public Cursor getUserById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM users WHERE id=?",
                new String[]{String.valueOf(id)}
        );
    }

    //====================================
    // GET USER BY EMAIL
    //====================================

    public Cursor getUserByEmail(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM users WHERE email=?",
                new String[]{email}
        );
    }

    //====================================
    // UPDATE USER
    //====================================

    public boolean updateUser(int id,
                              String fullname,
                              String phone,
                              String email) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("fullname", fullname);
        values.put("phone", phone);
        values.put("email", email);

        int result = db.update(
                TABLE_USERS,
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    //====================================
    // CHANGE PASSWORD
    //====================================

    public boolean changePassword(int id,
                                  String oldPassword,
                                  String newPassword) {

        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM users WHERE id=? AND password=?",
                new String[]{
                        String.valueOf(id),
                        oldPassword
                });

        if (!cursor.moveToFirst()) {
            cursor.close();
            return false;
        }

        cursor.close();

        ContentValues values = new ContentValues();
        values.put("password", newPassword);

        int result = db.update(
                TABLE_USERS,
                values,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    //====================================
    // COUNT MEDICINES
    //====================================

    public int countMedicines() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM medicines",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    //====================================
    // COUNT PHARMACIES
    //====================================

    public int countPharmacies() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM pharmacy",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    //====================================
    // GET ALL PHARMACIES
    //====================================

    public Cursor getAllPharmacies() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM pharmacy", null);
    }

    //====================================
// ADD MEDICINE
//====================================

    public boolean addMedicine(int pharmacyId,
                               String name,
                               String category,
                               int quantity,
                               double price){

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("pharmacy_id", pharmacyId);
        values.put("name", name);
        values.put("category", category);
        values.put("quantity", quantity);
        values.put("price", price);


        long result = db.insert(
                TABLE_MEDICINES,
                null,
                values
        );


        return result != -1;
    }



//====================================
// UPDATE MEDICINE
//====================================

    public boolean updateMedicine(int id,
                                  String name,
                                  String category,
                                  int quantity,
                                  double price){


        SQLiteDatabase db=this.getWritableDatabase();


        ContentValues values=new ContentValues();


        values.put("name",name);
        values.put("category",category);
        values.put("quantity",quantity);
        values.put("price",price);



        int result=db.update(

                TABLE_MEDICINES,

                values,

                "id=?",

                new String[]{
                        String.valueOf(id)
                }

        );


        return result>0;

    }



//====================================
// DELETE MEDICINE
//====================================

    public boolean deleteMedicine(int id){


        SQLiteDatabase db=this.getWritableDatabase();


        int result=db.delete(

                TABLE_MEDICINES,

                "id=?",

                new String[]{
                        String.valueOf(id)
                }

        );


        return result>0;

    }

    //====================================
// ADD PHARMACY
//====================================

    public boolean addPharmacy(String name,
                               String location,
                               String phone){


        SQLiteDatabase db=this.getWritableDatabase();


        ContentValues values=new ContentValues();


        values.put("name",name);
        values.put("location",location);
        values.put("phone",phone);



        long result=db.insert(

                TABLE_PHARMACY,

                null,

                values

        );


        return result!=-1;

    }



//====================================
// UPDATE PHARMACY
//====================================


    public boolean updatePharmacy(int id,
                                  String name,
                                  String location,
                                  String phone){


        SQLiteDatabase db=this.getWritableDatabase();


        ContentValues values=new ContentValues();


        values.put("name",name);
        values.put("location",location);
        values.put("phone",phone);



        int result=db.update(

                TABLE_PHARMACY,

                values,

                "id=?",

                new String[]{
                        String.valueOf(id)
                }

        );



        return result>0;


    }



//====================================
// DELETE PHARMACY
//====================================


    public boolean deletePharmacy(int id){


        SQLiteDatabase db=this.getWritableDatabase();


        int result=db.delete(

                TABLE_PHARMACY,

                "id=?",

                new String[]{
                        String.valueOf(id)
                }

        );


        return result>0;


    }

    //====================================
// UPDATE USER BY ADMIN
//====================================

    public boolean adminUpdateUser(int id,
                                   String fullname,
                                   String phone,
                                   String email){

        SQLiteDatabase db=this.getWritableDatabase();


        ContentValues values=new ContentValues();

        values.put("fullname",fullname);
        values.put("phone",phone);
        values.put("email",email);



        int result=db.update(

                TABLE_USERS,

                values,

                "id=?",

                new String[]{
                        String.valueOf(id)
                }

        );


        return result>0;

    }



//====================================
// DELETE USER
//====================================

    public boolean deleteUser(int id){


        SQLiteDatabase db=this.getWritableDatabase();


        int result=db.delete(

                TABLE_USERS,

                "id=?",

                new String[]{
                        String.valueOf(id)
                }

        );


        return result>0;

    }

}