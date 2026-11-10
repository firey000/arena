package com.example.arenaapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "arena.db";
    private static final int DATABASE_VERSION = 1;

    // Таблица пользователей
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";

    // Таблица категорий
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COLUMN_CATEGORY_ID = "id";
    public static final String COLUMN_CATEGORY_NAME = "name";

    // Таблица товаров
    public static final String TABLE_PRODUCTS = "products";
    public static final String COLUMN_PRODUCT_ID = "id";
    public static final String COLUMN_PRODUCT_NAME = "name";
    public static final String COLUMN_PRODUCT_CATEGORY = "category";
    public static final String COLUMN_PRODUCT_QUANTITY = "quantity";
    public static final String COLUMN_PRODUCT_ACTIVE = "is_active";
    public static final String COLUMN_PRODUCT_PHOTO = "photo_path";

    public static final String COLUMN_PRODUCT_DESCRIPTION = "description";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USERNAME + " TEXT UNIQUE,"
                + COLUMN_PASSWORD + " TEXT"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_CATEGORIES_TABLE = "CREATE TABLE " + TABLE_CATEGORIES + "("
                + COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CATEGORY_NAME + " TEXT"
                + ")";
        db.execSQL(CREATE_CATEGORIES_TABLE);

        String CREATE_PRODUCTS_TABLE = "CREATE TABLE " + TABLE_PRODUCTS + "("
                + COLUMN_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_PRODUCT_NAME + " TEXT,"
                + COLUMN_PRODUCT_CATEGORY + " TEXT,"
                + COLUMN_PRODUCT_QUANTITY + " INTEGER,"
                + COLUMN_PRODUCT_ACTIVE + " INTEGER,"
                + COLUMN_PRODUCT_PHOTO + " TEXT,"
                + COLUMN_PRODUCT_DESCRIPTION + " TEXT"
                + ")";
        db.execSQL(CREATE_PRODUCTS_TABLE);

        // Seed data: default user
        ContentValues userValues = new ContentValues();
        userValues.put(COLUMN_USERNAME, "admin");
        userValues.put(COLUMN_PASSWORD, "1234");
        db.insert(TABLE_USERS, null, userValues);

        // Seed categories
        String[] categories = {"Электроника", "Одежда", "Продукты"};
        for (String cat : categories) {
            ContentValues cv = new ContentValues();
            cv.put(COLUMN_CATEGORY_NAME, cat);
            db.insert(TABLE_CATEGORIES, null, cv);
        }

        // Seed products (2-3 per category)
        Object[][] products = {
                {"Смартфон X", "Электроника", 15, 1, null, "Современный смартфон с хорошей камерой"},
                {"Ноутбук Pro", "Электроника", 8, 1, null, "Ноутбук для работы и игр"},
                {"Наушники", "Электроника", 25, 1, null, "Беспроводные наушники с шумоподавлением"},
                {"Футболка", "Одежда", 50, 1, null, "Хлопковая футболка"},
                {"Джинсы", "Одежда", 30, 1, null, "Классические джинсы"},
                {"Куртка", "Одежда", 12, 1, null, "Зимняя куртка"},
                {"Хлеб", "Продукты", 100, 1, null, "Свежий хлеб"},
                {"Молоко", "Продукты", 60, 1, null, "Молоко 2.5% жирности"},
                {"Яблоки", "Продукты", 200, 1, null, "Свежие яблоки"}
        };
        for (Object[] p : products) {
            ContentValues cv = new ContentValues();
            cv.put(COLUMN_PRODUCT_NAME, (String) p[0]);
            cv.put(COLUMN_PRODUCT_CATEGORY, (String) p[1]);
            cv.put(COLUMN_PRODUCT_QUANTITY, (Integer) p[2]);
            cv.put(COLUMN_PRODUCT_ACTIVE, (Integer) p[3] == 1 ? 1 : 0);
            cv.put(COLUMN_PRODUCT_PHOTO, (String) p[4]);
            db.insert(TABLE_PRODUCTS, null, cv);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        onCreate(db);
    }

    // ---------- Users ----------
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?",
                new String[]{username, password}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // ---------- Categories ----------
    public long addCategory(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_CATEGORY_NAME, name);
        long id = db.insert(TABLE_CATEGORIES, null, cv);
        db.close();
        return id;
    }

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Category c = new Category();
                c.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_ID)));
                c.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY_NAME)));
                list.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<String> getCategoryNames() {
        List<String> names = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES,
                new String[]{COLUMN_CATEGORY_NAME}, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                names.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return names;
    }

    // ---------- Products ----------
    public long addProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_PRODUCT_NAME, product.getName());
        cv.put(COLUMN_PRODUCT_CATEGORY, product.getCategory());
        cv.put(COLUMN_PRODUCT_QUANTITY, product.getQuantity());
        cv.put(COLUMN_PRODUCT_ACTIVE, product.isActive() ? 1 : 0);
        cv.put(COLUMN_PRODUCT_PHOTO, product.getPhotoPath());
        cv.put(COLUMN_PRODUCT_DESCRIPTION, product.getDescription());
        long id = db.insert(TABLE_PRODUCTS, null, cv);
        db.close();
        return id;
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)));
                p.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)));
                p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_CATEGORY)));
                p.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_QUANTITY)));
                p.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ACTIVE)) == 1);
                p.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PHOTO)));
                p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION)));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Product> getProductsSorted(String orderBy) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS, null, null, null, null, null, orderBy);
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)));
                p.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)));
                p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_CATEGORY)));
                p.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_QUANTITY)));
                p.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ACTIVE)) == 1);
                p.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PHOTO)));
                p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION)));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Product> getProductsFilteredByCategory(String category) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS,
                null,
                COLUMN_PRODUCT_CATEGORY + " = ?",
                new String[]{category}, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Product p = new Product();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)));
                p.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)));
                p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_CATEGORY)));
                p.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_QUANTITY)));
                p.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ACTIVE)) == 1);
                p.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PHOTO)));
                p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION)));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Product getProductById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTS,
                null, COLUMN_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Product p = null;
        if (cursor.moveToFirst()) {
            p = new Product();
            p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID)));
            p.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME)));
            p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_CATEGORY)));
            p.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_QUANTITY)));
            p.setActive(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ACTIVE)) == 1);
            p.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PHOTO)));
            p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESCRIPTION)));
        }
        cursor.close();
        db.close();
        return p;
    }

    public int updateProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COLUMN_PRODUCT_NAME, product.getName());
        cv.put(COLUMN_PRODUCT_CATEGORY, product.getCategory());
        cv.put(COLUMN_PRODUCT_QUANTITY, product.getQuantity());
        cv.put(COLUMN_PRODUCT_ACTIVE, product.isActive() ? 1 : 0);
        cv.put(COLUMN_PRODUCT_PHOTO, product.getPhotoPath());
        cv.put(COLUMN_PRODUCT_DESCRIPTION, product.getDescription());
        int rows = db.update(TABLE_PRODUCTS, cv, COLUMN_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(product.getId())});
        db.close();
        return rows;
    }

    public int deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PRODUCTS, COLUMN_PRODUCT_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }
}
