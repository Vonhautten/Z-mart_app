package com.zufar.android_z_mart.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.zufar.android_z_mart.R;
import com.zufar.android_z_mart.utils.ApiUrl;
import com.zufar.android_z_mart.utils.SessionManager;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {
    TextView tvUsername, tvEmail, tvBalance;
    Button btnTopUp, btnChangePassword;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvUsername = findViewById(R.id.tv_username);
        tvEmail = findViewById(R.id.tv_email);
        tvBalance = findViewById(R.id.tv_balance);
        btnTopUp = findViewById(R.id.btn_topup);
        btnChangePassword = findViewById(R.id.btn_change_password);

        SessionManager sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();
        Log.d("CEK_USER_ID", "User ID dari SessionManager: " + userId);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Profil");

        // Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_nav);
        bottomNavigationView.getMenu().setGroupCheckable(0, true, false);
        for (int i = 0; i < bottomNavigationView.getMenu().size(); i++) {
            bottomNavigationView.getMenu().getItem(i).setChecked(false);
        }


        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.menu_home) {
                startActivity(new Intent(getApplicationContext(), HomeActivity.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.menu_orders) {
                startActivity(new Intent(getApplicationContext(), OrderHistoryActivity.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.menu_profile) {
                return true;
            }else if (itemId == R.id.menu_cart) {
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });


        loadProfileData();

        btnTopUp.setOnClickListener(v -> {
            showTopUpDialog();
        });

        btnChangePassword.setOnClickListener(v -> {
            // Buat tampilan input untuk dialog
            LayoutInflater inflater = LayoutInflater.from(this);
            View view = inflater.inflate(R.layout.dialog_change_password, null);

            EditText currentPassword = view.findViewById(R.id.edtCurrentPassword);
            EditText newPassword = view.findViewById(R.id.edtNewPassword);
            EditText confirmPassword = view.findViewById(R.id.edtConfirmPassword);

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Ubah Password");
            builder.setView(view);
            builder.setPositiveButton("Simpan", (dialog, which) -> {
                String current = currentPassword.getText().toString().trim();
                String newPass = newPassword.getText().toString().trim();
                String confirm = confirmPassword.getText().toString().trim();

                if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
                    Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!newPass.equals(confirm)) {
                    Toast.makeText(this, "Password baru tidak cocok", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Kirim ke API ubah password
                changePassword(current, newPass);
            });
            builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

            builder.create().show();
        });


    }

    private void loadProfileData() {
        String url = ApiUrl.GET_USERS + "?id=" + userId;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        Log.d("RESPONSE_PROFILE", response);
                        JSONObject object = new JSONObject(response);
                        tvUsername.setText(object.getString("name")); // Ganti "username" ke "name"
                        tvEmail.setText(object.getString("email"));
                        double saldo = object.getDouble("saldo");
                        tvBalance.setText("Saldo: Rp" + String.format("%,.0f", saldo));
                    } catch (Exception e) {
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                        Log.e("PARSE_ERROR", e.getMessage());
                    }
                },
                error -> Toast.makeText(this, "Gagal mengambil data", Toast.LENGTH_SHORT).show()
        );
        Volley.newRequestQueue(this).add(request);
    }

    private void showTopUpDialog() {
        EditText input = new EditText(this);
        input.setHint("Masukkan jumlah saldo");

        new AlertDialog.Builder(this)
                .setTitle("Top Up Saldo")
                .setView(input)
                .setPositiveButton("Kirim", (dialog, which) -> {
                    int amount = Integer.parseInt(input.getText().toString());
                    topUpBalance(amount);
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void topUpBalance(int amount) {
        String url = ApiUrl.TOPUP;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);
                        boolean status = json.getBoolean("status");

                        if (status) {
                            Toast.makeText(this, "Permintaan top up berhasil dikirim. Menunggu konfirmasi admin.", Toast.LENGTH_SHORT).show();
                        } else {
                            String message = json.getString("message");
                            Toast.makeText(this, "Top up gagal: " + message, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        Toast.makeText(this, "Error parsing data", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error koneksi", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> param = new HashMap<>();
                param.put("id", String.valueOf(userId));
                param.put("amount", String.valueOf(amount));
                return param;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }


    private void changePassword(String currentPassword, String newPassword) {
        String url = ApiUrl.CHANGE_PASSWORD;

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("RESPONSE", response); // tambahkan ini
                    try {
                        JSONObject res = new JSONObject(response);
                        if (res.getBoolean("status")) {
                            Toast.makeText(this, "Password berhasil diubah", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, res.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error parsing", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Koneksi gagal", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> param = new HashMap<>();
                param.put("id", String.valueOf(userId));
                param.put("current_password", currentPassword);
                param.put("new_password", newPassword);
                return param;
            }
        };

        Volley.newRequestQueue(this).add(request);

    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            finish();
            overridePendingTransition(0, 0);
            return true;
        } else if (id == R.id.menu_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Apakah Anda yakin ingin logout?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        SessionManager sessionManager = new SessionManager(this);
                        sessionManager.logout();
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
