package com.zufar.android_z_mart.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.zufar.android_z_mart.R;
import com.zufar.android_z_mart.adapters.CategoryAdapter;
import com.zufar.android_z_mart.adapters.ProductAdapter;
import com.zufar.android_z_mart.models.Category;
import com.zufar.android_z_mart.models.Product;
import com.zufar.android_z_mart.utils.ApiUrl;
import com.zufar.android_z_mart.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {
    RecyclerView rvCategory, rvProduct;
    List<Category> categoryList = new ArrayList<>();
    List<Product> productList = new ArrayList<>();
    CategoryAdapter categoryAdapter;
    ProductAdapter productAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Home");

        // Init RecyclerViews
        rvCategory = findViewById(R.id.rvCategory);
        rvProduct = findViewById(R.id.rvProduct);

        rvCategory.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvProduct.setLayoutManager(new GridLayoutManager(this, 2));
        rvProduct.setNestedScrollingEnabled(false);
        rvProduct.setHasFixedSize(true);

        // Setup Adapters
        categoryAdapter = new CategoryAdapter(categoryList, this, this::onCategorySelected);
        rvCategory.setAdapter(categoryAdapter);

        productAdapter = new ProductAdapter(productList, this);
        rvProduct.setAdapter(productAdapter);

        // Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.menu_home) {
                return true;
            } else if (itemId == R.id.menu_cart) {
                startActivity(new Intent(this, CartActivity.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.menu_orders) {
                startActivity(new Intent(this, OrderHistoryActivity.class));
                finish();
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });

        // Load data
        loadCategories();
        loadProducts(ApiUrl.GET_PRODUCTS); // load semua produk awal
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.menu_cart) {
            startActivity(new Intent(this, CartActivity.class));
            finish();
            overridePendingTransition(0, 0);
            return true;
        }
        if (itemId == R.id.menu_orders) {
            startActivity(new Intent(this, OrderHistoryActivity.class));
            finish();
            overridePendingTransition(0, 0);
            return true;
        }
        if (itemId == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            finish();
            overridePendingTransition(0, 0);
            return true;
        }
        if (itemId == R.id.menu_home) {
            return true; // Sudah di halaman home
        }
        if (itemId == R.id.menu_logout) {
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

    private void loadCategories() {
        StringRequest request = new StringRequest(Request.Method.GET, ApiUrl.GET_CATEGORIES,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("status")) {
                            JSONArray arr = obj.getJSONArray("data");
                            categoryList.clear();
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject c = arr.getJSONObject(i);
                                Category cat = new Category();
                                cat.id_categories = c.getInt("id_categories");
                                cat.name = c.getString("name");
                                categoryList.add(cat);
                            }
                            categoryAdapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memuat kategori", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            error.printStackTrace();
            Toast.makeText(this, "Gagal memuat kategori", Toast.LENGTH_SHORT).show();
        });
        Volley.newRequestQueue(this).add(request);
    }

    private void loadProducts(String url) {
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("status")) {
                            JSONArray arr = obj.getJSONArray("data");
                            productList.clear();
                            for (int i = 0; i < arr.length(); i++) {
                                JSONObject p = arr.getJSONObject(i);
                                Product product = new Product();
                                product.id_products = p.getInt("id_products");
                                product.name = p.getString("name");
                                product.description = p.getString("description");
                                product.price = p.getDouble("price");
                                product.stock = p.getInt("stock");
                                product.image = p.getString("image");
                                product.image_url = ApiUrl.getImageUrl(product.image);
                                product.id_categories = p.getInt("id_categories");
                                productList.add(product);
                            }
                            productAdapter.notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal memuat produk", Toast.LENGTH_SHORT).show();
                    }
                }, error -> {
            error.printStackTrace();
            Toast.makeText(this, "Gagal memuat produk", Toast.LENGTH_SHORT).show();
        });
        Volley.newRequestQueue(this).add(request);
    }

    private void onCategorySelected(Category category) {
        String url = ApiUrl.GET_PRODUCTS + "?id_categories=" + category.id_categories;
        loadProducts(url);
    }
}
