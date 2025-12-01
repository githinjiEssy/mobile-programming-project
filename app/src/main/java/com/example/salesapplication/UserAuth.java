package com.example.salesapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class UserAuth {
    private static final String TAG = "UserAuth";
    private static final String BASE_URL = "https://217e6ba0f30f.ngrok-free.app";
    private static final String REGISTER_URL = BASE_URL + "/auth/user/api/register/";
    private static final String LOGIN_URL = BASE_URL + "/auth/user/api/login/";

    // Callback interface
    public interface AuthCallback {
        void onSuccess(String message, String userRole);
        void onError(String error);
    }

    // Register user with phone number
    public void registerUser(String email, String password, String name, String phone, String role, AuthCallback callback) {
        new AuthTask(REGISTER_URL, email, password, name, phone, role, callback).execute();
    }

    // Login user
    public void loginUser(String email, String password, AuthCallback callback) {
        new AuthTask(LOGIN_URL, email, password, null, null, null, callback).execute();
    }

    // AsyncTask to handle network operations
    private static class AuthTask extends AsyncTask<Void, Void, String> {
        private String url;
        private String email;
        private String password;
        private String name;
        private String phone;
        private String role;
        private AuthCallback callback;
        private boolean isSuccess = false;
        private String userRole = "";

        public AuthTask(String url, String email, String password, String name, String phone, String role, AuthCallback callback) {
            this.url = url;
            this.email = email;
            this.password = password;
            this.name = name;
            this.phone = phone;
            this.role = role;
            this.callback = callback;
        }

        @Override
        protected String doInBackground(Void... voids) {
            HttpURLConnection connection = null;
            BufferedReader reader = null;

            try {
                URL url = new URL(this.url);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");
                connection.setConnectTimeout(30000);
                connection.setReadTimeout(30000);
                connection.setDoOutput(true);

                // Create JSON request body
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("email", email);
                jsonObject.put("password", password);

                if (name != null) {
                    jsonObject.put("name", name);
                }
                if (phone != null) {
                    jsonObject.put("phone", phone); // Add phone number to request
                }
                if (role != null) {
                    jsonObject.put("role", role);
                }

                String jsonInputString = jsonObject.toString();

                // Write request body
                try (OutputStream os = connection.getOutputStream()) {
                    byte[] input = jsonInputString.getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                // Get response code
                int responseCode = connection.getResponseCode();

                // Read response
                InputStream inputStream;
                if (responseCode >= 200 && responseCode < 300) {
                    inputStream = connection.getInputStream();
                    isSuccess = true;
                } else {
                    inputStream = connection.getErrorStream();
                }

                StringBuilder response = new StringBuilder();
                reader = new BufferedReader(new InputStreamReader(inputStream));
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                // Parse response to get user role if successful
                if (isSuccess) {
                    try {
                        JSONObject responseJson = new JSONObject(response.toString());
                        if (responseJson.has("user")) {
                            JSONObject userJson = responseJson.getJSONObject("user");
                            userRole = userJson.optString("role", "user");
                            if (userJson.has("is_staff") && userJson.getBoolean("is_staff")) {
                                userRole = "admin";
                            }
                        }
                    } catch (JSONException e) {
                        Log.e(TAG, "Error parsing user role: " + e.getMessage());
                    }
                }

                return response.toString();

            } catch (Exception e) {
                Log.e(TAG, "Network error: " + e.getMessage());
                return "Error: " + e.getMessage();
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
                if (reader != null) {
                    try {
                        reader.close();
                    } catch (IOException e) {
                        Log.e(TAG, "Error closing reader: " + e.getMessage());
                    }
                }
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (isSuccess) {
                callback.onSuccess("Success", userRole);
            } else {
                // Try to parse error message from response
                String errorMessage = "Unknown error";
                try {
                    JSONObject errorJson = new JSONObject(result);
                    if (errorJson.has("error")) {
                        errorMessage = errorJson.getString("error");
                    } else if (errorJson.has("detail")) {
                        errorMessage = errorJson.getString("detail");
                    } else {
                        errorMessage = result;
                    }
                } catch (JSONException e) {
                    errorMessage = result;
                }
                callback.onError(errorMessage);
            }
        }
    }

    // Save user role to SharedPreferences
    public static void saveUserRole(Context context, String role) {
        SharedPreferences prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("user_role", role);
        editor.apply();
    }

    // Get user role from SharedPreferences
    public static String getUserRole(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE);
        return prefs.getString("user_role", "");
    }

    // Check if user is admin
    public static boolean isAdmin(Context context) {
        String role = getUserRole(context);
        return "admin".equalsIgnoreCase(role);
    }

    // Clear auth data (logout)
    public static void logout(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }
}