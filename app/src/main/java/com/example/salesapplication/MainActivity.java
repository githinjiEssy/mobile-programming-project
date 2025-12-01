package com.example.salesapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    EditText signUpName, signUpPhone, signUpEmail, signUpPassword, loginEmail, loginPassword;
    Button toggleSignUp, toggleLogin, createAccount, login;
    RadioGroup signupRoleGroup, loginRoleGroup;
    RadioButton signupUser, signupAdmin, loginUser, loginAdmin;
    LinearLayout signupForm, loginForm;

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize DBHelper
        dbHelper = new DBHelper(this);

        //initialize views
        //toggle buttons
        toggleSignUp = findViewById(R.id.btnToggleSignup);
        toggleLogin = findViewById(R.id.btnToggleLogin);

        //forms
        signupForm = findViewById(R.id.signupForm);
        loginForm = findViewById(R.id.loginForm);

        //signup
        signUpName = findViewById(R.id.txtSignUpName);
        signUpPhone = findViewById(R.id.txtSignUpPhone);
        signUpEmail = findViewById(R.id.txtSignUpEmail);
        signUpPassword = findViewById(R.id.txtSignUpPassword);
        createAccount = findViewById(R.id.btnSignUpForm);

        //login
        loginEmail = findViewById(R.id.txtLoginEmail);
        loginPassword = findViewById(R.id.txtLoginPassword);
        login = findViewById(R.id.btnLoginForm);

        //role selection
        signupRoleGroup = findViewById(R.id.signupRoleGroup);
        signupUser = findViewById(R.id.signupUser);
        signupAdmin = findViewById(R.id.signupAdmin);

        loginRoleGroup = findViewById(R.id.loginRoleGroup);
        loginUser = findViewById(R.id.loginUser);
        loginAdmin = findViewById(R.id.loginAdmin);

        // Show signup form by default
        showSignUpForm();

        // toggle listeners
        toggleSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSignUpForm();
            }
        });

        toggleLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoginForm();
            }
        });

        //signup form submission
        createAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleSignUp();
            }
        });

        //login form submission
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void handleSignUp() {
        // Get form data
        String name = signUpName.getText().toString().trim();
        String phone = signUpPhone.getText().toString().trim();
        String email = signUpEmail.getText().toString().trim();
        String password = signUpPassword.getText().toString().trim();

        // Get selected role
        String role; // default
        if (signupRoleGroup.getCheckedRadioButtonId() == R.id.signupAdmin) {
            role = "admin";
        } else {
            role = "customer";
        }

        // Validate inputs
        if (name.isEmpty()) {
            signUpName.setError("Please enter your name");
            return;
        }

        if (phone.isEmpty()) {
            signUpPhone.setError("Please enter your phone number");
            return;
        }

        if (email.isEmpty()) {
            signUpEmail.setError("Please enter your email");
            return;
        }

        if (password.isEmpty()) {
            signUpPassword.setError("Please enter a password");
            return;
        }

        if (password.length() < 6) {
            signUpPassword.setError("Password must be at least 6 characters");
            return;
        }

        // Check if email already exists
        Cursor emailCheck = dbHelper.getUserByEmail(email);
        if (emailCheck.getCount() > 0) {
            signUpEmail.setError("Email already registered");
            emailCheck.close();
            return;
        }
        emailCheck.close();

        // Show loading or disable button
        createAccount.setEnabled(false);
        createAccount.setText("Creating Account...");

        // Perform sign-up using SQLite
        boolean isSuccess = dbHelper.insertUserData(name, phone, email, password, role);

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                createAccount.setEnabled(true);
                createAccount.setText("Create Account");

                if (isSuccess) {
                    Toast.makeText(MainActivity.this, "Registration successful!", Toast.LENGTH_SHORT).show();

                    // Save user role and email, then navigate
                    saveUserInfo(role, email, name, phone);
                    navigateToApp(role);
                } else {
                    Toast.makeText(MainActivity.this, "Registration failed!", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void handleLogin() {
        //get form data
        String email = loginEmail.getText().toString().trim();
        String password = loginPassword.getText().toString().trim();

        //get selected role
        String selectedRole; // default
        if (loginRoleGroup.getCheckedRadioButtonId() == R.id.loginAdmin) {
            selectedRole = "admin";
        } else {
            selectedRole = "customer";
        }

        //validate inputs
        if (email.isEmpty()) {
            loginEmail.setError("Please enter your email");
            return;
        }

        if (password.isEmpty()) {
            loginPassword.setError("Please enter a password");
            return;
        }

        // Show loading or disable button
        login.setEnabled(false);
        login.setText("Logging in...");

        // Perform login using SQLite
        Cursor cursor = dbHelper.loginUser(email, password);

        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                login.setEnabled(true);
                login.setText("Login");

                if (cursor.getCount() > 0) {
                    // Login successful - get user details from database
                    cursor.moveToFirst();
                    String userRole = cursor.getString(cursor.getColumnIndexOrThrow("role"));
                    String userName = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                    String userPhone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                    String userEmail = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                    cursor.close();

                    // Check if selected role matches database role
                    if (!selectedRole.equals(userRole)) {
                        Toast.makeText(MainActivity.this, "Role mismatch! Please select correct role.", Toast.LENGTH_LONG).show();
                        return;
                    }

                    Toast.makeText(MainActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();

                    // Save user info and navigate
                    saveUserInfo(userRole, userEmail, userName, userPhone);
                    navigateToApp(userRole);
                } else {
                    cursor.close();
                    Toast.makeText(MainActivity.this, "Login failed! Invalid email or password.", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void saveUserInfo(String role, String email, String name, String phone) {
        // Save user information to SharedPreferences for future use
        getSharedPreferences("auth_prefs", MODE_PRIVATE)
                .edit()
                .putString("user_role", role)
                .putString("user_email", email)
                .putString("user_name", name)
                .putString("user_phone", phone)
                .apply();
    }

    private void navigateToApp(String userRole) {
        Intent intent;
        if ("admin".equalsIgnoreCase(userRole)) {
            // Navigate to admin screen
            intent = new Intent(MainActivity.this, AdminActivity.class);
        } else {
            // Navigate to customer screen
            intent = new Intent(MainActivity.this, ProductSalesActivity.class);
        }
        startActivity(intent);
        finish(); // Close login/signup activity
    }

    private void showSignUpForm() {
        // Show sign up form
        signupForm.setVisibility(View.VISIBLE);
        loginForm.setVisibility(View.GONE);

        // Update toggle button colors
        toggleSignUp.setBackgroundTintList(getColorStateList(R.color.purple_500));// Darker color for active
        toggleLogin.setBackgroundTintList(getColorStateList(R.color.blue_500)); // Lighter color for inactive

        // Clear login form
        clearLoginForm();
    }

    private void showLoginForm() {
        loginForm.setVisibility(View.VISIBLE);
        signupForm.setVisibility(View.GONE);

        toggleLogin.setBackgroundTintList(getColorStateList(R.color.blue_700)); // Darker color for active
        toggleSignUp.setBackgroundTintList(getColorStateList(R.color.purple_300)); // Lighter color for inactive

        // Clear sign up form
        clearSignUpForm();
    }

    private void clearSignUpForm() {
        signUpName.setText("");
        signUpPhone.setText("");
        signUpEmail.setText("");
        signUpPassword.setText("");
        signupUser.setChecked(true); // Reset to default role
    }

    private void clearLoginForm() {
        loginEmail.setText("");
        loginPassword.setText("");
        loginUser.setChecked(true); // Reset to default role
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close database connection if needed
    }
}