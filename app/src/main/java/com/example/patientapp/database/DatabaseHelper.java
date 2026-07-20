package com.example.patientapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "pharmacy_app.db";
    private static final int DATABASE_VERSION = 3;

    // TABLE NAMES
    public static final String TABLE_USERS     = "users";
    public static final String TABLE_PHARMACY  = "pharmacy";
    public static final String TABLE_MEDICINES = "medicines";
    public static final String TABLE_FAVORITES = "favorites";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ====================================================
    // CREATE TABLES
    // ====================================================
    @Override
    public void onCreate(SQLiteDatabase db) {

        // USERS: id, fullname, phone, email, password, role
        db.execSQL(
            "CREATE TABLE " + TABLE_USERS + "(" +
                "id       INTEGER PRIMARY KEY AUTOINCREMENT," +
                "fullname TEXT," +
                "phone    TEXT," +
                "email    TEXT UNIQUE," +
                "password TEXT," +
                "role     TEXT)"
        );

        // PHARMACY: id, owner_id → users.id, name, address, phone, latitude, longitude
        db.execSQL(
            "CREATE TABLE " + TABLE_PHARMACY + "(" +
                "id        INTEGER PRIMARY KEY AUTOINCREMENT," +
                "owner_id  INTEGER," +
                "name      TEXT," +
                "address   TEXT," +
                "phone     TEXT," +
                "latitude  REAL DEFAULT 0," +
                "longitude REAL DEFAULT 0)"
        );

        // MEDICINES: id, pharmacy_id, name, category, quantity, price
        db.execSQL(
            "CREATE TABLE " + TABLE_MEDICINES + "(" +
                "id          INTEGER PRIMARY KEY AUTOINCREMENT," +
                "pharmacy_id INTEGER," +
                "name        TEXT," +
                "category    TEXT," +
                "quantity    INTEGER," +
                "price       REAL)"
        );

        // FAVORITES: id, user_id, medicine_id
        db.execSQL(
            "CREATE TABLE " + TABLE_FAVORITES + "(" +
                "id          INTEGER PRIMARY KEY AUTOINCREMENT," +
                "user_id     INTEGER," +
                "medicine_id INTEGER)"
        );

        seedInitialData(db);
    }

    // ====================================================
    // UPGRADE
    // ====================================================
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PHARMACY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ====================================================
    // SEED INITIAL DATA
    // ====================================================
    private void seedInitialData(SQLiteDatabase db) {

        // System Admin (auto-inserted, never shown on register)
        db.execSQL(
            "INSERT INTO users(fullname,phone,email,password,role) VALUES" +
            "('System Admin','0700000000','admin@pharmacy.com','admin123','System_Admin')"
        );

        // Sample Pharmacy Owner
        db.execSQL(
            "INSERT INTO users(fullname,phone,email,password,role) VALUES" +
            "('Hiba Pharmacy Owner','0712345678','hiba@gmail.com','hirmi','Pharmacy_Owner')"
        );

        // Sample pharmacies linked to owner_id=2 (Hiba), with real-ish coords for Dar es Salaam
        db.execSQL(
            "INSERT INTO pharmacy(owner_id,name,address,phone,latitude,longitude) VALUES" +
            "(2,'ABC Pharmacy','Kariakoo, Dar es Salaam','0711111111',-6.8147,39.2798)," +
            "(2,'Upendo Pharmacy','Mwanza City','0722222222',-2.5164,32.9175)," +
            "(2,'Afya Pharmacy','Arusha Town','0733333333',-3.3869,36.6830)"
        );

        // Sample medicines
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
            "(3,'Salbutamol','Inhaler',8,8000)," +
            "(3,'Albendazole','Tablets',75,1000)," +
            "(3,'Fluconazole','Capsules',55,2500)"
        );
    }

    // ====================================================
    // AUTH: REGISTER USER
    // ====================================================
    public boolean registerUser(String fullname, String phone,
                                String email, String password, String role) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor c = db.rawQuery("SELECT id FROM users WHERE email=?", new String[]{email});
        if (c.moveToFirst()) { c.close(); return false; }
        c.close();

        ContentValues v = new ContentValues();
        v.put("fullname", fullname);
        v.put("phone",    phone);
        v.put("email",    email);
        v.put("password", password);
        v.put("role",     role);

        return db.insert(TABLE_USERS, null, v) != -1;
    }

    // ====================================================
    // AUTH: LOGIN → returns Cursor with user row or null
    // ====================================================
    public Cursor loginAndGetUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
            "SELECT * FROM users WHERE email=? AND password=?",
            new String[]{email, password}
        );
    }

    // ====================================================
    // USER: GET BY ID
    // ====================================================
    public Cursor getUserById(int id) {
        return getReadableDatabase().rawQuery(
            "SELECT * FROM users WHERE id=?", new String[]{String.valueOf(id)}
        );
    }

    // ====================================================
    // USER: GET BY EMAIL
    // ====================================================
    public Cursor getUserByEmail(String email) {
        return getReadableDatabase().rawQuery(
            "SELECT * FROM users WHERE email=?", new String[]{email}
        );
    }

    // ====================================================
    // USER: GET ALL (for admin)
    // ====================================================
    public Cursor getAllUsers() {
        return getReadableDatabase().rawQuery("SELECT * FROM users", null);
    }

    // ====================================================
    // USER: UPDATE (self)
    // ====================================================
    public boolean updateUser(int id, String fullname, String phone, String email) {
        ContentValues v = new ContentValues();
        v.put("fullname", fullname);
        v.put("phone",    phone);
        v.put("email",    email);
        return getWritableDatabase().update(TABLE_USERS, v, "id=?",
            new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // USER: UPDATE BY ADMIN
    // ====================================================
    public boolean adminUpdateUser(int id, String fullname, String phone, String email) {
        return updateUser(id, fullname, phone, email);
    }

    // ====================================================
    // USER: CHANGE PASSWORD
    // ====================================================
    public boolean changePassword(int id, String oldPassword, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM users WHERE id=? AND password=?",
            new String[]{String.valueOf(id), oldPassword});
        if (!c.moveToFirst()) { c.close(); return false; }
        c.close();

        ContentValues v = new ContentValues();
        v.put("password", newPassword);
        return db.update(TABLE_USERS, v, "id=?", new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // USER: DELETE
    // ====================================================
    public boolean deleteUser(int id) {
        return getWritableDatabase().delete(TABLE_USERS, "id=?",
            new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // USER: COUNT
    // ====================================================
    public int countUsers() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM users", null);
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    // ====================================================
    // PHARMACY: CREATE (by owner, with GPS)
    // ====================================================
    public boolean createPharmacy(int ownerId, String name, String address,
                                   String phone, double latitude, double longitude) {
        ContentValues v = new ContentValues();
        v.put("owner_id",   ownerId);
        v.put("name",       name);
        v.put("address",    address);
        v.put("phone",      phone);
        v.put("latitude",   latitude);
        v.put("longitude",  longitude);
        return getWritableDatabase().insert(TABLE_PHARMACY, null, v) != -1;
    }

    // ====================================================
    // PHARMACY: GET BY OWNER ID
    // ====================================================
    public Cursor getPharmacyByOwnerId(int ownerId) {
        return getReadableDatabase().rawQuery(
            "SELECT * FROM pharmacy WHERE owner_id=?",
            new String[]{String.valueOf(ownerId)}
        );
    }

    // ====================================================
    // PHARMACY: GET ALL (admin view)
    // ====================================================
    public Cursor getAllPharmacies() {
        return getReadableDatabase().rawQuery("SELECT * FROM pharmacy", null);
    }

    // ====================================================
    // PHARMACY: ADD (admin / legacy)
    // ====================================================
    public boolean addPharmacy(String name, String address, String phone) {
        ContentValues v = new ContentValues();
        v.put("name",    name);
        v.put("address", address);
        v.put("phone",   phone);
        return getWritableDatabase().insert(TABLE_PHARMACY, null, v) != -1;
    }

    // ====================================================
    // PHARMACY: UPDATE (with GPS)
    // ====================================================
    public boolean updatePharmacy(int id, String name, String address,
                                   String phone, double latitude, double longitude) {
        ContentValues v = new ContentValues();
        v.put("name",      name);
        v.put("address",   address);
        v.put("phone",     phone);
        v.put("latitude",  latitude);
        v.put("longitude", longitude);
        return getWritableDatabase().update(TABLE_PHARMACY, v, "id=?",
            new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // PHARMACY: UPDATE (admin - no GPS change)
    // ====================================================
    public boolean updatePharmacy(int id, String name, String address, String phone) {
        ContentValues v = new ContentValues();
        v.put("name",    name);
        v.put("address", address);
        v.put("phone",   phone);
        return getWritableDatabase().update(TABLE_PHARMACY, v, "id=?",
            new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // PHARMACY: DELETE
    // ====================================================
    public boolean deletePharmacy(int id) {
        return getWritableDatabase().delete(TABLE_PHARMACY, "id=?",
            new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // PHARMACY: COUNT ALL
    // ====================================================
    public int countPharmacies() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM pharmacy", null);
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    // ====================================================
    // MEDICINES: ADD
    // ====================================================
    public boolean addMedicine(int pharmacyId, String name, String category,
                                int quantity, double price) {
        ContentValues v = new ContentValues();
        v.put("pharmacy_id", pharmacyId);
        v.put("name",        name);
        v.put("category",    category);
        v.put("quantity",    quantity);
        v.put("price",       price);
        return getWritableDatabase().insert(TABLE_MEDICINES, null, v) != -1;
    }

    // ====================================================
    // MEDICINES: UPDATE
    // ====================================================
    public boolean updateMedicine(int id, String name, String category,
                                   int quantity, double price) {
        ContentValues v = new ContentValues();
        v.put("name",     name);
        v.put("category", category);
        v.put("quantity", quantity);
        v.put("price",    price);
        return getWritableDatabase().update(TABLE_MEDICINES, v, "id=?",
            new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // MEDICINES: DELETE
    // ====================================================
    public boolean deleteMedicine(int id) {
        return getWritableDatabase().delete(TABLE_MEDICINES, "id=?",
            new String[]{String.valueOf(id)}) > 0;
    }

    // ====================================================
    // MEDICINES: COUNT ALL
    // ====================================================
    public int countMedicines() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM medicines", null);
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    // ====================================================
    // MEDICINES: COUNT BY PHARMACY
    // ====================================================
    public int countMedicinesByPharmacy(int pharmacyId) {
        Cursor c = getReadableDatabase().rawQuery(
            "SELECT COUNT(*) FROM medicines WHERE pharmacy_id=?",
            new String[]{String.valueOf(pharmacyId)}
        );
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    public Cursor getAllMedicines() {
        return getReadableDatabase().rawQuery(
            "SELECT m.id, m.name, m.category, m.quantity, m.price, p.name AS pharmacy_name " +
            "FROM medicines m INNER JOIN pharmacy p ON m.pharmacy_id = p.id", null
        );
    }

    // ====================================================
    // MEDICINES: GET BY PHARMACY (owner view)
    // ====================================================
    public Cursor getMedicinesByPharmacy(int pharmacyId) {
        return getReadableDatabase().rawQuery(
            "SELECT id,name,category,quantity,price FROM medicines WHERE pharmacy_id=?",
            new String[]{String.valueOf(pharmacyId)}
        );
    }

    // ====================================================
    // MEDICINES: LOW STOCK COUNT BY PHARMACY (qty < 10)
    // ====================================================
    public int countLowStockByPharmacy(int pharmacyId) {
        Cursor c = getReadableDatabase().rawQuery(
            "SELECT COUNT(*) FROM medicines WHERE pharmacy_id=? AND quantity < 10",
            new String[]{String.valueOf(pharmacyId)}
        );
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    // ====================================================
    // SEARCH: medicines + pharmacy with GPS coords
    // Columns: 0=medicine.id, 1=medicine.name, 2=category,
    //          3=price, 4=pharmacy.name, 5=pharmacy.address,
    //          6=pharmacy.phone, 7=latitude, 8=longitude
    // ====================================================
    public Cursor searchMedicinesWithCoords(String keyword) {
        return getReadableDatabase().rawQuery(
            "SELECT m.id, m.name, m.category, m.price," +
            "       p.name, p.address, p.phone, p.latitude, p.longitude " +
            "FROM medicines m " +
            "INNER JOIN pharmacy p ON m.pharmacy_id = p.id " +
            "WHERE m.name LIKE ?",
            new String[]{"%" + keyword + "%"}
        );
    }

    // ====================================================
    // SEARCH: legacy (no coords) — kept for compatibility
    // ====================================================
    public Cursor searchMedicines(String keyword) {
        return searchMedicinesWithCoords(keyword);
    }

    // ====================================================
    // FAVORITES: SAVE
    // ====================================================
    public boolean saveMedicine(int userId, int medicineId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery(
            "SELECT id FROM favorites WHERE user_id=? AND medicine_id=?",
            new String[]{String.valueOf(userId), String.valueOf(medicineId)}
        );
        if (c.moveToFirst()) { c.close(); return false; }
        c.close();

        ContentValues v = new ContentValues();
        v.put("user_id",     userId);
        v.put("medicine_id", medicineId);
        return db.insert(TABLE_FAVORITES, null, v) != -1;
    }

    // ====================================================
    // FAVORITES: GET SAVED MEDICINES FOR USER
    // ====================================================
    public Cursor getSavedMedicines(int userId) {
        return getReadableDatabase().rawQuery(
            "SELECT m.id, m.name, m.category, m.price, p.name " +
            "FROM favorites f " +
            "INNER JOIN medicines m ON f.medicine_id = m.id " +
            "INNER JOIN pharmacy  p ON m.pharmacy_id = p.id " +
            "WHERE f.user_id=?",
            new String[]{String.valueOf(userId)}
        );
    }

    // ====================================================
    // FAVORITES: REMOVE
    // ====================================================
    public boolean removeFavorite(int userId, int medicineId) {
        return getWritableDatabase().delete(TABLE_FAVORITES,
            "user_id=? AND medicine_id=?",
            new String[]{String.valueOf(userId), String.valueOf(medicineId)}) > 0;
    }

    // ====================================================
    // FAVORITES: COUNT FOR USER
    // ====================================================
    public int countFavorites(int userId) {
        Cursor c = getReadableDatabase().rawQuery(
            "SELECT COUNT(*) FROM favorites WHERE user_id=?",
            new String[]{String.valueOf(userId)}
        );
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }

    // ====================================================
    // FAVORITES: COUNT ALL (for admin dashboard)
    // ====================================================
    public int countAllFavorites() {
        Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM favorites", null);
        int count = c.moveToFirst() ? c.getInt(0) : 0;
        c.close();
        return count;
    }
}