package com.zufar.android_z_mart.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.zufar.android_z_mart.R;
import com.zufar.android_z_mart.activities.ProductDetailActivity;
import com.zufar.android_z_mart.models.Product;
import java.text.NumberFormat;
import java.util.Locale;

import android.widget.ImageView;
import com.bumptech.glide.Glide;

import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    private List<Product> products;
    private Context context;

    public ProductAdapter(List<Product> products, Context context) {
        this.products = products;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Product p = products.get(position);
        holder.name.setText(p.name);
        NumberFormat formatter = NumberFormat.getInstance(new Locale("id", "ID"));
        holder.desc.setText("Rp " + formatter.format(p.price));


        // Load gambar dari URL
        Glide.with(context)
                .load(p.image_url)
                .placeholder(R.drawable.placeholder) // opsional
                .into(holder.imageView);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ProductDetailActivity.class);
            intent.putExtra("product", new Gson().toJson(p)); // gunakan Gson untuk parsing
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, desc;
        ImageView imageView;

        ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textName); // Sesuai layout kustom
            desc = itemView.findViewById(R.id.textPrice);
            imageView = itemView.findViewById(R.id.productImage);
        }
    }
}