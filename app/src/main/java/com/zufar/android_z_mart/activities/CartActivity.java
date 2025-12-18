package com.zufar.android_z_mart.activities;


import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.zufar.android_z_mart.adapters.CartAdapter;
import com.zufar.android_z_mart.models.CartItem;
import com.zufar.android_z_mart.R;
import com.zufar.android_z_mart.utils.ApiUrl;
import android.widget.Button;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.widget.Button;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.zufar.android_z_mart.utils.SessionManager;

import java.util.HashMap;
import java.util.Map;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView totalTextView;

    private CartAdapter cartAdapter;
    private List<CartItem> cartList;
    private int userId;
    private EditText edtAlamat;


    private Button btnCheckout, btnDeleteCart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerView = findViewById(R.id.recycler_cart);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        cartList = new ArrayList<>();
        cartAdapter = new CartAdapter(cartList);
        recyclerView.setAdapter(cartAdapter);

        btnCheckout = findViewById(R.id.btn_checkout); // ✅ Tidak dideklarasi ulang
        btnDeleteCart = findViewById(R.id.btn_delete_cart);
        totalTextView = findViewById(R.id.totalTextView);

        SessionManager sessionManager = new SessionManager(this);
        userId = sessionManager.getUserId();

        edtAlamat = findViewById(R.id.edtAlamat);

        if (userId == -1) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        getCartItems();

        btnCheckout.setOnClickListener(v -> {
            Log.d("Checkout", "Checkout ditekan untuk user_id: " + userId); // ✅ log bantu debug
            checkoutCart();
        });

        btnDeleteCart.setOnClickListener(v -> deleteCartItems());

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Keranjang");

        // Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_nav);
        bottomNavigationView.setSelectedItemId(R.id.menu_cart);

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
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            }else if (itemId == R.id.menu_cart) {
                return true;
            }

            return false;
        });

    }


    private void updateTotal() {
        double total = 0;
        for (CartItem item : cartList) {
            total += item.getTotalPrice(); // Pastikan method getTotalPrice() sudah ada
        }
        totalTextView.setText("Total: Rp" + String.format("%,.0f", total));
    }

    private void getCartItems() {
        SessionManager sessionManager = new SessionManager(this);
        int userId = sessionManager.getUserId();

        if (userId == -1) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        // Gunakan GET_CART dari ApiUrl
        String url = ApiUrl.GET_CART + "?user_id=" + userId;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    cartList.clear();
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);
                            int id = obj.getInt("id");
                            String name = obj.getString("name");
                            String imageName = obj.getString("image");
                            String imageUrl = ApiUrl.getImageUrl(imageName); // ← ini akan menghasilkan URL lengkap
                            double price = obj.getDouble("price");
                            int quantity = obj.getInt("quantity");

                            CartItem item = new CartItem(id, name, imageUrl, price, quantity);

                            cartList.add(item);
                        }
                        cartAdapter.notifyDataSetChanged();
                        updateTotal();
                    } catch (Exception e) {
                        Toast.makeText(this, "Parsing error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Volley error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void deleteCartItems() {
        String url = ApiUrl.DELETE_CART;
        Log.d("DeleteCart", "Menghapus cart untuk user_id: " + userId);

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(this, "Keranjang berhasil dikosongkan", Toast.LENGTH_SHORT).show();
                    cartList.clear();
                    cartAdapter.notifyDataSetChanged();
                    getCartItems(); // Refresh data dari server
                    edtAlamat.setText(""); // Optional: bersihkan input alamat
                },
                error -> Toast.makeText(this, "Gagal menghapus: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId)); // kirim user_id lewat POST
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void checkoutCart() {
        String url = ApiUrl.CHECKOUT;
        String alamat = edtAlamat.getText().toString().trim();

        if (alamat.isEmpty()) {
            Toast.makeText(this, "Alamat pengiriman harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    if (response.equals("SALDO_TIDAK_CUKUP")) {
                        Toast.makeText(this, "Saldo tidak cukup, silakan top up terlebih dahulu", Toast.LENGTH_LONG).show();
                    } else if (response.equals("Checkout berhasil")) {
                        Toast.makeText(this, "Checkout berhasil!", Toast.LENGTH_SHORT).show();
                        cartList.clear();
                        cartAdapter.notifyDataSetChanged();
                        getCartItems();
                        edtAlamat.setText("");
                    } else {
                        Toast.makeText(this, "Gagal: " + response, Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("user_id", String.valueOf(userId));
                params.put("alamat", alamat);
                return params;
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