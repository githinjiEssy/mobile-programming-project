package com.example.salesapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {
    public DBHelper(Context context) {
        super(context, "ProductSales.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase DB) {
        // Create Users table
        DB.execSQL("create Table Users(id INTEGER primary key AUTOINCREMENT, name TEXT, phone TEXT, email TEXT, password TEXT, role TEXT)");

        // Create Products table
        DB.execSQL("create Table Products(id INTEGER primary key AUTOINCREMENT, product_name TEXT, price REAL, description TEXT)");

        // Create Orders table
        DB.execSQL("create Table Orders(id INTEGER primary key AUTOINCREMENT, user_id INTEGER, customer_name TEXT, customer_phone TEXT, customer_email TEXT, delivery_address TEXT, total_amount REAL, status TEXT, payment_method TEXT, created_at DATETIME DEFAULT CURRENT_TIMESTAMP)");

        // Create OrderItems table
        DB.execSQL("create Table OrderItems(id INTEGER primary key AUTOINCREMENT, order_id INTEGER, product_id INTEGER, product_name TEXT, quantity INTEGER, unit_price REAL, total_price REAL)");

        // Insert sample data using direct SQLiteDatabase operations
        insertSampleData(DB);
    }

    private void insertSampleData(SQLiteDatabase DB) {
        // Insert sample admin user
        ContentValues adminValues = new ContentValues();
        adminValues.put("name", "Admin User");
        adminValues.put("phone", "0712345678");
        adminValues.put("email", "admin@example.com");
        adminValues.put("password", "admin123");
        adminValues.put("role", "admin");
        DB.insert("Users", null, adminValues);

        // Insert sample customer user
        ContentValues customerValues = new ContentValues();
        customerValues.put("name", "John Doe");
        customerValues.put("phone", "0712345679");
        customerValues.put("email", "customer@example.com");
        customerValues.put("password", "customer123");
        customerValues.put("role", "customer");
        DB.insert("Users", null, customerValues);

        // Insert sample products
        ContentValues penValues = new ContentValues();
        penValues.put("product_name", "Ball Pen");
        penValues.put("price", 20.0);
        penValues.put("description", "High quality ball point pen");
        DB.insert("Products", null, penValues);

        ContentValues phoneValues = new ContentValues();
        phoneValues.put("product_name", "Smartphone");
        phoneValues.put("price", 15000.0);
        phoneValues.put("description", "Latest smartphone model");
        DB.insert("Products", null, phoneValues);

        ContentValues watchValues = new ContentValues();
        watchValues.put("product_name", "Smart Watch");
        watchValues.put("price", 5000.0);
        watchValues.put("description", "Feature-rich smart watch");
        DB.insert("Products", null, watchValues);
    }

    @Override
    public void onUpgrade(SQLiteDatabase DB, int oldVersion, int newVersion) {
        DB.execSQL("drop Table if exists OrderItems");
        DB.execSQL("drop Table if exists Orders");
        DB.execSQL("drop Table if exists Products");
        DB.execSQL("drop Table if exists Users");
        onCreate(DB);
    }

    // User operations
    public Boolean insertUserData(String name, String phone, String email, String password, String role){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("name", name);
        contentValues.put("phone", phone);
        contentValues.put("email", email);
        contentValues.put("password", password);
        contentValues.put("role", role);
        long result = DB.insert("Users", null, contentValues);

        return result != -1;
    }

    public Boolean updateUserData(String email, String name, String phone, String password, String role){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("name", name);
        contentValues.put("phone", phone);
        contentValues.put("password", password);
        contentValues.put("role", role);

        Cursor cursor = DB.rawQuery("select * from Users where email = ?", new String[] {email});
        if(cursor.getCount() > 0){
            long result = DB.update("Users", contentValues, "email=?", new String[] {email});
            cursor.close();
            return result != -1;
        } else {
            cursor.close();
            return false;
        }
    }

    public Boolean deleteUserData(String email){
        SQLiteDatabase DB = this.getWritableDatabase();

        // First get user id to delete related orders
        Cursor userCursor = DB.rawQuery("select id from Users where email = ?", new String[] {email});
        if(userCursor.moveToFirst()){
            int userId = userCursor.getInt(0);
            userCursor.close();

            // Delete order items and orders for this user
            Cursor orderCursor = DB.rawQuery("select id from Orders where user_id = ?", new String[] {String.valueOf(userId)});
            while(orderCursor.moveToNext()){
                int orderId = orderCursor.getInt(0);
                DB.delete("OrderItems", "order_id=?", new String[] {String.valueOf(orderId)});
            }
            orderCursor.close();
            DB.delete("Orders", "user_id=?", new String[] {String.valueOf(userId)});
        } else {
            userCursor.close();
        }

        // Then delete user
        long result = DB.delete("Users", "email=?", new String[] {email});
        return result != -1;
    }

    public Cursor getUserData(){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Users", null);
    }

    public Cursor getUserByEmail(String email){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Users where email = ?", new String[]{email});
    }

    public Cursor loginUser(String email, String password){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Users where email = ? and password = ?", new String[]{email, password});
    }

    // Product operations
    public Boolean insertProductData(String product_name, double price, String description){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("product_name", product_name);
        contentValues.put("price", price);
        contentValues.put("description", description);
        long result = DB.insert("Products", null, contentValues);

        return result != -1;
    }

    public Boolean updateProductData(int id, String product_name, double price, String description){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("product_name", product_name);
        contentValues.put("price", price);
        contentValues.put("description", description);

        Cursor cursor = DB.rawQuery("select * from Products where id = ?", new String[] {String.valueOf(id)});
        if(cursor.getCount() > 0){
            long result = DB.update("Products", contentValues, "id=?", new String[] {String.valueOf(id)});
            cursor.close();
            return result != -1;
        } else {
            cursor.close();
            return false;
        }
    }

    public Boolean deleteProductData(int id){
        SQLiteDatabase DB = this.getWritableDatabase();

        // First delete related order items
        DB.delete("OrderItems", "product_id=?", new String[] {String.valueOf(id)});

        // Then delete product
        long result = DB.delete("Products", "id=?", new String[] {String.valueOf(id)});
        return result != -1;
    }

    public Cursor getProductData(){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Products", null);
    }

    public Cursor getProductById(int id){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Products where id = ?", new String[]{String.valueOf(id)});
    }

    // Order operations
    public Boolean insertOrderData(int user_id, String customer_name, String customer_phone, String customer_email, String delivery_address, double total_amount, String payment_method){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("user_id", user_id);
        contentValues.put("customer_name", customer_name);
        contentValues.put("customer_phone", customer_phone);
        contentValues.put("customer_email", customer_email);
        contentValues.put("delivery_address", delivery_address);
        contentValues.put("total_amount", total_amount);
        contentValues.put("payment_method", payment_method);
        contentValues.put("status", "pending");
        long result = DB.insert("Orders", null, contentValues);

        return result != -1;
    }

    public Boolean updateOrderData(int id, String status){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("status", status);

        Cursor cursor = DB.rawQuery("select * from Orders where id = ?", new String[] {String.valueOf(id)});
        if(cursor.getCount() > 0){
            long result = DB.update("Orders", contentValues, "id=?", new String[] {String.valueOf(id)});
            cursor.close();
            return result != -1;
        } else {
            cursor.close();
            return false;
        }
    }

    public Boolean deleteOrderData(int id){
        SQLiteDatabase DB = this.getWritableDatabase();

        // First delete order items
        DB.delete("OrderItems", "order_id=?", new String[] {String.valueOf(id)});

        // Then delete order
        long result = DB.delete("Orders", "id=?", new String[] {String.valueOf(id)});
        return result != -1;
    }

    public Cursor getOrderData(){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Orders order by created_at desc", null);
    }

    public Cursor getOrderById(int id){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Orders where id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getOrdersByUserId(int user_id){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from Orders where user_id = ? order by created_at desc", new String[]{String.valueOf(user_id)});
    }

    // OrderItems operations
    public Boolean insertOrderItemData(int order_id, int product_id, String product_name, int quantity, double unit_price, double total_price){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("order_id", order_id);
        contentValues.put("product_id", product_id);
        contentValues.put("product_name", product_name);
        contentValues.put("quantity", quantity);
        contentValues.put("unit_price", unit_price);
        contentValues.put("total_price", total_price);
        long result = DB.insert("OrderItems", null, contentValues);

        return result != -1;
    }

    public Boolean updateOrderItemData(int id, int quantity, double unit_price, double total_price){
        SQLiteDatabase DB = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        contentValues.put("quantity", quantity);
        contentValues.put("unit_price", unit_price);
        contentValues.put("total_price", total_price);

        Cursor cursor = DB.rawQuery("select * from OrderItems where id = ?", new String[] {String.valueOf(id)});
        if(cursor.getCount() > 0){
            long result = DB.update("OrderItems", contentValues, "id=?", new String[] {String.valueOf(id)});
            cursor.close();
            return result != -1;
        } else {
            cursor.close();
            return false;
        }
    }

    public Boolean deleteOrderItemData(int id){
        SQLiteDatabase DB = this.getWritableDatabase();
        long result = DB.delete("OrderItems", "id=?", new String[] {String.valueOf(id)});
        return result != -1;
    }

    public Cursor getOrderItemData(){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from OrderItems", null);
    }

    public Cursor getOrderItemsByOrderId(int order_id){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery("select * from OrderItems where order_id = ?", new String[]{String.valueOf(order_id)});
    }

    // Combined data methods
    public Cursor getOrderWithItemsData(){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery(
                "SELECT o.id, o.customer_name, o.customer_phone, o.delivery_address, o.total_amount, o.status, o.created_at, " +
                        "oi.product_name, oi.quantity, oi.unit_price, oi.total_price " +
                        "FROM Orders o " +
                        "LEFT JOIN OrderItems oi ON o.id = oi.order_id " +
                        "ORDER BY o.created_at DESC",
                null
        );
    }

    public Cursor getCompleteOrderData(int order_id){
        SQLiteDatabase DB = this.getWritableDatabase();
        return DB.rawQuery(
                "SELECT o.*, oi.product_name, oi.quantity, oi.unit_price, oi.total_price " +
                        "FROM Orders o " +
                        "LEFT JOIN OrderItems oi ON o.id = oi.order_id " +
                        "WHERE o.id = ?",
                new String[]{String.valueOf(order_id)}
        );
    }
}