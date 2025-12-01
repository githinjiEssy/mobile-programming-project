package com.example.salesapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class CheckoutActivity extends AppCompatActivity {

    private DBHelper dbHelper;

    // TextViews for order summary
    private TextView txtCheckoutTotalItems, txtCheckoutTotalAmount;

    // Layout containers
    private LinearLayout productsSummaryLayout, customerInfoLayout;

    // Input fields
    private EditText txtCity, txtAddressLine, txtPostalCode;
    private RadioButton radioMpesa;

    // Buttons
    private Button btnBack, btnPayNow;

    // Order data
    private List<Product> selectedProducts;
    private double totalAmount;
    private int totalItems;

    // Customer information from SharedPreferences
    private String customerName, customerPhone, customerEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_checkout);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize DBHelper
        dbHelper = new DBHelper(this);

        // Get customer information from SharedPreferences
        loadCustomerInfo();

        // Get data from intent
        getIntentData();

        // Initialize views
        initializeViews();

        // Setup button listeners
        setupButtonListeners();

        // Update UI with order data
        updateOrderSummary();

        // Display customer information
        displayCustomerInfo();
    }

    private void loadCustomerInfo() {
        SharedPreferences prefs = getSharedPreferences("auth_prefs", MODE_PRIVATE);
        customerName = prefs.getString("user_name", "");
        customerPhone = prefs.getString("user_phone", "");
        customerEmail = prefs.getString("user_email", "");

        if (customerName.isEmpty() || customerPhone.isEmpty() || customerEmail.isEmpty()) {
            Toast.makeText(this, "Customer information not found. Please login again.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void displayCustomerInfo() {
        TextView txtCustomerInfo = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dpToPx(16));
        txtCustomerInfo.setLayoutParams(params);

        txtCustomerInfo.setText("Customer: " + customerName + "\nPhone: " + customerPhone + "\nEmail: " + customerEmail);
        txtCustomerInfo.setTextSize(14);
        txtCustomerInfo.setTextColor(getColor(android.R.color.darker_gray));

        if (customerInfoLayout != null) {
            customerInfoLayout.addView(txtCustomerInfo, 1);
        }
    }

    private void getIntentData() {
        Intent intent = getIntent();
        selectedProducts = new ArrayList<>();

        int productCount = intent.getIntExtra("selected_products_count", 0);

        // Create a set to track processed product IDs to avoid duplicates
        java.util.Set<Integer> processedIds = new java.util.HashSet<>();

        // Get all products from database and check which ones have quantities
        Cursor productCursor = dbHelper.getProductData();
        if (productCursor != null && productCursor.moveToFirst()) {
            do {
                int productId = productCursor.getInt(productCursor.getColumnIndexOrThrow("id"));

                // Skip if we've already processed this product
                if (processedIds.contains(productId)) {
                    continue;
                }

                // Get quantity from intent
                int quantity = intent.getIntExtra("product_" + productId + "_quantity", 0);

                if (quantity > 0) {
                    String productName = productCursor.getString(productCursor.getColumnIndexOrThrow("product_name"));
                    double price = productCursor.getDouble(productCursor.getColumnIndexOrThrow("price"));
                    String description = productCursor.getString(productCursor.getColumnIndexOrThrow("description"));

                    Product product = new Product(productId, productName, price, description);
                    product.setQuantity(quantity);
                    selectedProducts.add(product);

                    processedIds.add(productId);
                }
            } while (productCursor.moveToNext());
            productCursor.close();
        }

        totalAmount = intent.getDoubleExtra("total_amount", 0.0);
        totalItems = intent.getIntExtra("total_items", 0);
    }

    private void initializeViews() {
        // Layout containers
        productsSummaryLayout = findViewById(R.id.productsSummaryLayout);
        customerInfoLayout = findViewById(R.id.customerInfoLayout);

        // Total views
        txtCheckoutTotalItems = findViewById(R.id.txtCheckoutTotalItems);
        txtCheckoutTotalAmount = findViewById(R.id.txtCheckoutTotalAmount);

        // Input fields
        txtCity = findViewById(R.id.txtCity);
        txtAddressLine = findViewById(R.id.txtAddressLine);
        txtPostalCode = findViewById(R.id.txtPostalCode);
        radioMpesa = findViewById(R.id.radioMpesa);

        // Buttons
        btnBack = findViewById(R.id.btnBack);
        btnPayNow = findViewById(R.id.btnPayNow);
    }

    private void setupButtonListeners() {
        btnBack.setOnClickListener(v -> onBackPressed());

        btnPayNow.setOnClickListener(v -> processPayment());
    }

    private void updateOrderSummary() {
        // Clear existing product summaries
        productsSummaryLayout.removeAllViews();

        // Add dynamic product summaries for all selected products
        for (Product product : selectedProducts) {
            if (product.getQuantity() > 0) {
                addProductSummaryView(product);
            }
        }

        // Update totals
        txtCheckoutTotalItems.setText(String.valueOf(totalItems));
        txtCheckoutTotalAmount.setText(String.format("Ksh %,.0f", totalAmount));
    }

    private void addProductSummaryView(Product product) {
        // Create product summary layout
        LinearLayout productLayout = new LinearLayout(this);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(0, 0, 0, dpToPx(8));
        productLayout.setLayoutParams(layoutParams);
        productLayout.setOrientation(LinearLayout.HORIZONTAL);

        // Product name
        TextView txtProductName = new TextView(this);
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        );
        txtProductName.setLayoutParams(nameParams);
        txtProductName.setText(product.getName());
        txtProductName.setTextColor(getColor(android.R.color.darker_gray));
        txtProductName.setTextSize(14);

        // Quantity
        TextView txtQuantity = new TextView(this);
        LinearLayout.LayoutParams qtyParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        txtQuantity.setLayoutParams(qtyParams);
        txtQuantity.setText(String.valueOf(product.getQuantity()));
        txtQuantity.setTextColor(getColor(android.R.color.black));
        txtQuantity.setTypeface(null, android.graphics.Typeface.BOLD);
        txtQuantity.setTextSize(14);

        // "x Price = " text
        TextView txtMultiplier = new TextView(this);
        LinearLayout.LayoutParams multParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        txtMultiplier.setLayoutParams(multParams);
        txtMultiplier.setText(" x " + String.format("Ksh %,.0f", product.getPrice()) + " = ");
        txtMultiplier.setTextColor(getColor(android.R.color.darker_gray));
        txtMultiplier.setTextSize(14);

        // Product total
        TextView txtProductTotal = new TextView(this);
        LinearLayout.LayoutParams totalParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        txtProductTotal.setLayoutParams(totalParams);
        txtProductTotal.setText(String.format("Ksh %,.0f", product.getTotalPrice()));
        txtProductTotal.setTextColor(getColor(android.R.color.black));
        txtProductTotal.setTypeface(null, android.graphics.Typeface.BOLD);
        txtProductTotal.setTextSize(14);

        // Add views to layout
        productLayout.addView(txtProductName);
        productLayout.addView(txtQuantity);
        productLayout.addView(txtMultiplier);
        productLayout.addView(txtProductTotal);

        // Add to main layout
        productsSummaryLayout.addView(productLayout);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void processPayment() {
        // Validate address inputs
        String city = txtCity.getText().toString().trim();
        String addressLine = txtAddressLine.getText().toString().trim();
        String postalCode = txtPostalCode.getText().toString().trim();

        if (city.isEmpty()) {
            txtCity.setError("Please enter your city");
            return;
        }

        if (addressLine.isEmpty()) {
            txtAddressLine.setError("Please enter your address");
            return;
        }

        if (postalCode.isEmpty()) {
            txtPostalCode.setError("Please enter postal code");
            return;
        }

        if (totalItems == 0) {
            Toast.makeText(this, "No items in cart", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get user ID from database
        int userId = 0;
        Cursor userCursor = dbHelper.getUserByEmail(customerEmail);
        if (userCursor != null && userCursor.moveToFirst()) {
            userId = userCursor.getInt(userCursor.getColumnIndexOrThrow("id"));
            userCursor.close();
        }

        // Determine payment method
        String paymentMethod = "mpesa";
        if (!radioMpesa.isChecked()) {
            paymentMethod = "mpesa";
        }

        // Create delivery address string
        String deliveryAddress = city + ", " + addressLine + ", " + postalCode;

        // Insert order into database
        boolean orderSuccess = dbHelper.insertOrderData(
                userId,
                customerName,
                customerPhone,
                customerEmail,
                deliveryAddress,
                totalAmount,
                paymentMethod
        );

        if (orderSuccess) {
            // Get the order ID of the newly created order
            Cursor orderCursor = dbHelper.getOrderData();
            int orderId = -1;
            if (orderCursor != null && orderCursor.moveToFirst()) {
                orderId = orderCursor.getInt(orderCursor.getColumnIndexOrThrow("id"));
                orderCursor.close();
            }

            // Insert order items for all selected products
            boolean itemsSuccess = true;
            if (orderId != -1) {
                for (Product product : selectedProducts) {
                    if (product.getQuantity() > 0) {
                        boolean itemSuccess = dbHelper.insertOrderItemData(
                                orderId,
                                product.getId(),
                                product.getName(),
                                product.getQuantity(),
                                product.getPrice(),
                                product.getTotalPrice()
                        );
                        itemsSuccess = itemsSuccess && itemSuccess;
                    }
                }
            }

            if (itemsSuccess) {
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(CheckoutActivity.this, ProductSalesActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Error adding order items", Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(this, "Error placing order", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}