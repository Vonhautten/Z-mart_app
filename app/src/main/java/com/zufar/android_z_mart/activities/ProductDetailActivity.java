package com.zufar.android_z_mart.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.gson.Gson;
import com.zufar.android_z_mart.R;
import com.zufar.android_z_mart.models.Product;
import com.zufar.android_z_mart.utils.ApiUrl;
import com.zufar.android_z_mart.utils.SessionManager;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ProductDetailActivity extends AppCompatActivity {

    TextView txtProductName, txtPrice, txtDescription;
    Button btnAddToCart, btnBuyNow;
    ImageView imgProduct;
    TextView txtStock;
    Product product;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        // Inisialisasi view
        txtProductName = findViewById(R.id.txtProductName);
        txtPrice = findViewById(R.id.txtPrice);
        txtDescription = findViewById(R.id.txtDescription);
        btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBuyNow = findViewById(R.id.btnBuyNow);
        imgProduct = findViewById(R.id.imgProduct);
        session = new SessionManager(this);

        // Ambil data dari intent
        String jsonProduct = getIntent().getStringExtra("product");
        product = new Gson().fromJson(jsonProduct, Product.class);

        // Tampilkan data produk
        txtProductName.setText(product.name);
        double harga = product.price;
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        formatRupiah.setMaximumFractionDigits(0);
        txtPrice.setText(formatRupiah.format(harga));


        txtDescription.setText(product.description);

        Glide.with(this)
                .load(product.image_url)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(imgProduct);

        // Aksi tombol
        btnBuyNow.setOnClickListener(v -> showBuyNowDialog());
        btnAddToCart.setOnClickListener(v -> showAddToCartDialog());
        txtStock = findViewById(R.id.txtStock);
        txtStock.setText("Stok tersedia: " + product.stock);

        if (product.stock <= 0) {
            txtStock.setText("Stok habis");
            btnAddToCart.setEnabled(false);
            btnBuyNow.setEnabled(false);
            btnAddToCart.setAlpha(0.5f);
            btnBuyNow.setAlpha(0.5f);
        }

    }

    private void showAddToCartDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Masukkan Jumlah");

        View view = getLayoutInflater().inflate(R.layout.dialog_input_qty, null);
        EditText edtQty = view.findViewById(R.id.edtQty);
        edtQty.setText("1");
        builder.setView(view);

        builder.setPositiveButton("Tambahkan", null);
        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        android.app.AlertDialog dialog = builder.create();
        dialog.show();

        Button btnPositive = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
        btnPositive.setOnClickListener(v -> {
            String qtyStr = edtQty.getText().toString().trim();

            if (qtyStr.isEmpty()) {
                Toast.makeText(this, "Masukkan jumlah barang", Toast.LENGTH_SHORT).show();
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(qtyStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Jumlah tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            if (quantity <= 0) {
                Toast.makeText(this, "Jumlah harus lebih dari 0", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ VALIDASI STOK
            if (quantity > product.stock) {
                Toast.makeText(this, "Jumlah melebihi stok tersedia (" + product.stock + ")", Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();
            sendAddToCartRequest(quantity);
        });

    }

    private void sendAddToCartRequest(int quantity) {
        int userId = session.getUserId();

        StringRequest request = new StringRequest(Request.Method.POST, ApiUrl.ADD_TO_CART,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("status")) {
                            finish(); // kembali ke home
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Gagal koneksi", Toast.LENGTH_SHORT).show()) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<>();
                map.put("id_users", String.valueOf(userId));
                map.put("id_products", String.valueOf(product.id_products));
                map.put("quantity", String.valueOf(quantity));
                return map;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void showBuyNowDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Beli Sekarang");

        View view = getLayoutInflater().inflate(R.layout.dialog_buy_now, null);
        EditText edtAlamat = view.findViewById(R.id.edtAlamat);
        EditText edtQty = view.findViewById(R.id.edtQty);
        edtQty.setText("1");
        builder.setView(view);

        builder.setPositiveButton("Beli", null);
        builder.setNegativeButton("Batal", (dialog, which) -> dialog.dismiss());

        android.app.AlertDialog dialog = builder.create();
        dialog.show();

        Button btnPositive = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE);
        btnPositive.setOnClickListener(v -> {
            String alamat = edtAlamat.getText().toString().trim();
            String qtyStr = edtQty.getText().toString().trim();

            if (alamat.isEmpty() || qtyStr.isEmpty()) {
                Toast.makeText(this, "Isi alamat dan jumlah", Toast.LENGTH_SHORT).show();
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(qtyStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Jumlah tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }

            if (quantity <= 0) {
                Toast.makeText(this, "Jumlah harus lebih dari 0", Toast.LENGTH_SHORT).show();
                return;
            }

            // ✅ VALIDASI STOK
            if (quantity > product.stock) {
                Toast.makeText(this, "Stok tidak mencukupi (" + product.stock + " tersedia)", Toast.LENGTH_SHORT).show();
                return;
            }

            makeOrder(alamat, quantity);
            dialog.dismiss();
        });

    }

    private void makeOrder(String alamat, int quantity) {
        int userId = session.getUserId();

        StringRequest request = new StringRequest(Request.Method.POST, ApiUrl.DIRECT_ORDER,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                        if (obj.getBoolean("status")) {
                            finish();
                        }
                    } catch (Exception e) {
                        Log.e("DEBUG_BUYNOW", "JSON Error: " + e.getMessage());
                        e.printStackTrace();
                    }
                },
                error -> {
                    Log.e("DEBUG_BUYNOW", "Volley error: " + error.toString());
                    Toast.makeText(this, "Gagal koneksi", Toast.LENGTH_SHORT).show();
                }) {

            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<>();
                map.put("id_users", String.valueOf(userId));
                map.put("id_products", String.valueOf(product.id_products));
                map.put("quantity", String.valueOf(quantity));
                map.put("alamat_pengiriman", alamat);
                return map;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
