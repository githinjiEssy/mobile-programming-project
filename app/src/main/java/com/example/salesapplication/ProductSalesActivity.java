package com.example.salesapplication;

import android.content.Intent;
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

public class ProductSalesActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private RecyclerView productsRecyclerView;
    private TextView txtNoProducts, txtTotalItems, txtTotalAmount;
    private Button btnContinue;
    private ProductAdapter productAdapter;
    private List<Product> productList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_sales);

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

        // Load products from database
        loadProducts();

        // Setup button listeners
        setupButtonListeners();

        // Update order summary
        updateOrderSummary();
    }

    private void initializeViews() {
        productsRecyclerView = findViewById(R.id.productsRecyclerView);
        txtNoProducts = findViewById(R.id.txtNoProducts);
        txtTotalItems = findViewById(R.id.txtTotalItems);
        txtTotalAmount = findViewById(R.id.txtTotalAmount);
        btnContinue = findViewById(R.id.btnContinue);

        productList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        productAdapter = new ProductAdapter(productList, new ProductAdapter.OnQuantityChangeListener() {
            @Override
            public void onQuantityChanged() {
                updateOrderSummary();
            }
        });

        productsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        productsRecyclerView.setAdapter(productAdapter);
    }

    private void loadProducts() {
        productList.clear();
        Cursor cursor = dbHelper.getProductData();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("product_name"));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
                String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));

                Product product = new Product(id, name, price, description);
                productList.add(product);

            } while (cursor.moveToNext());
            cursor.close();

            txtNoProducts.setVisibility(View.GONE);
            productsRecyclerView.setVisibility(View.VISIBLE);
        } else {
            txtNoProducts.setVisibility(View.VISIBLE);
            productsRecyclerView.setVisibility(View.GONE);
        }

        productAdapter.notifyDataSetChanged();
    }

    private void updateOrderSummary() {
        int totalItems = 0;
        double totalAmount = 0.0;

        for (Product product : productList) {
            totalItems += product.getQuantity();
            totalAmount += product.getTotalPrice();
        }

        txtTotalItems.setText(String.valueOf(totalItems));
        txtTotalAmount.setText(String.format("Ksh %,.0f", totalAmount));

        // Enable/disable continue button based on whether there are items
        btnContinue.setEnabled(totalItems > 0);
        btnContinue.setAlpha(totalItems > 0 ? 1.0f : 0.5f);
    }

    private void setupButtonListeners() {
        btnContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                proceedToCheckout();
            }
        });
    }

    private void proceedToCheckout() {
        // Get selected products with quantities > 0
        List<Product> selectedProducts = new ArrayList<>();
        for (Product product : productList) {
            if (product.getQuantity() > 0) {
                selectedProducts.add(product);
            }
        }

        if (selectedProducts.isEmpty()) {
            Toast.makeText(this, "Please add items to cart before proceeding", Toast.LENGTH_SHORT).show();
            return;
        }

        // Calculate totals
        int totalItems = 0;
        double totalAmount = 0.0;
        for (Product product : selectedProducts) {
            totalItems += product.getQuantity();
            totalAmount += product.getTotalPrice();
        }

        // Create intent and pass data
        Intent intent = new Intent(ProductSalesActivity.this, CheckoutActivity.class);

        // Pass individual product data
        for (Product product : selectedProducts) {
            intent.putExtra("product_" + product.getId() + "_quantity", product.getQuantity());
            intent.putExtra("product_" + product.getId() + "_price", product.getPrice());
            intent.putExtra("product_" + product.getId() + "_name", product.getName());
        }

        // Pass totals
        intent.putExtra("total_amount", totalAmount);
        intent.putExtra("total_items", totalItems);
        intent.putExtra("selected_products_count", selectedProducts.size());

        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}