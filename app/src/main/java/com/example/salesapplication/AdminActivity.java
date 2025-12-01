package com.example.salesapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private RecyclerView ordersRecyclerView;
    private TextView txtNoOrders;
    private Button btnRefresh, btnLogout;
    private OrderAdapter orderAdapter;
    private List<Order> orderList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);

        // Fix: Use the content view instead of findViewById(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DBHelper
        dbHelper = new DBHelper(this);

        // Initialize views
        initializeViews();

        // Setup RecyclerView
        setupRecyclerView();

        // Load orders
        loadOrders();

        // Setup button listeners
        setupButtonListeners();
    }

    private void initializeViews() {
        ordersRecyclerView = findViewById(R.id.ordersRecyclerView);
        txtNoOrders = findViewById(R.id.txtNoOrders);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnLogout = findViewById(R.id.btnLogout);

        orderList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        orderAdapter = new OrderAdapter(orderList, new OrderAdapter.OnOrderStatusChangeListener() {
            @Override
            public void onStatusChange(int orderId, String newStatus) {
                updateOrderStatus(orderId, newStatus);
            }
        });

        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        ordersRecyclerView.setAdapter(orderAdapter);
    }

    private void loadOrders() {
        orderList.clear();
        Cursor cursor = dbHelper.getOrderData();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String customerName = cursor.getString(cursor.getColumnIndexOrThrow("customer_name"));
                String customerPhone = cursor.getString(cursor.getColumnIndexOrThrow("customer_phone"));
                String customerEmail = cursor.getString(cursor.getColumnIndexOrThrow("customer_email"));
                String deliveryAddress = cursor.getString(cursor.getColumnIndexOrThrow("delivery_address"));
                double totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow("total_amount"));
                String status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                String paymentMethod = cursor.getString(cursor.getColumnIndexOrThrow("payment_method"));
                String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));

                // Get order items
                List<OrderItem> orderItems = getOrderItems(id);

                Order order = new Order(id, customerName, customerPhone, customerEmail,
                        deliveryAddress, totalAmount, status, paymentMethod,
                        createdAt, orderItems);
                orderList.add(order);

            } while (cursor.moveToNext());
            cursor.close();

            txtNoOrders.setVisibility(View.GONE);
            ordersRecyclerView.setVisibility(View.VISIBLE);
        } else {
            txtNoOrders.setVisibility(View.VISIBLE);
            ordersRecyclerView.setVisibility(View.GONE);
        }

        orderAdapter.notifyDataSetChanged();
    }

    private List<OrderItem> getOrderItems(int orderId) {
        List<OrderItem> items = new ArrayList<>();
        Cursor cursor = dbHelper.getOrderItemsByOrderId(orderId);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String productName = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
                int quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                double unitPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("unit_price"));
                double totalPrice = cursor.getDouble(cursor.getColumnIndexOrThrow("total_price"));

                OrderItem item = new OrderItem(productName, quantity, unitPrice, totalPrice);
                items.add(item);

            } while (cursor.moveToNext());
            cursor.close();
        }

        return items;
    }

    private void updateOrderStatus(int orderId, String newStatus) {
        boolean success = dbHelper.updateOrderData(orderId, newStatus);
        if (success) {
            Toast.makeText(this, "Order status updated to: " + newStatus, Toast.LENGTH_SHORT).show();
            loadOrders(); // Refresh the list
        } else {
            Toast.makeText(this, "Failed to update order status", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupButtonListeners() {
        btnRefresh.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadOrders();
                Toast.makeText(AdminActivity.this, "Orders refreshed", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });
    }

    private void logout() {
        // Clear SharedPreferences
        SharedPreferences prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();

        // Navigate to MainActivity
        Intent intent = new Intent(AdminActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}