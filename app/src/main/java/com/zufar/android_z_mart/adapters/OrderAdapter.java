package com.zufar.android_z_mart.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.zufar.android_z_mart.R;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.zufar.android_z_mart.models.Order;
import com.zufar.android_z_mart.utils.ApiUrl; // tambahkan import ini di atas

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orders;

    public OrderAdapter(Context context, List<Order> orders) {
        this.context = context;
        this.orders = orders;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OrderViewHolder(LayoutInflater.from(context).inflate(R.layout.item_order, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orders.get(position);
        holder.txtName.setText(order.getName());
        holder.txtQty.setText("Jumlah: " + ((int) order.getQuantity()));
        holder.txtPrice.setText("Rp" + String.format("%,d", (int) order.getPrice()));
        holder.txtStatus.setText("Status: " + order.getStatus());
        holder.txtAlamat.setText("Alamat: " + order.getAlamat_pengiriman());

        String imageUrl = ApiUrl.getImageUrl(order.getImage());
        Glide.with(context)
                .load(imageUrl)
                .into(holder.imgProduct);
    }


    @Override
    public int getItemCount() {
        return orders.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView txtName, txtQty, txtPrice, txtStatus, txtAlamat;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.img_product);
            txtName = itemView.findViewById(R.id.txt_name);
            txtQty = itemView.findViewById(R.id.txt_quantity);
            txtPrice = itemView.findViewById(R.id.txt_price);
            txtStatus = itemView.findViewById(R.id.txt_status);
            txtAlamat = itemView.findViewById(R.id.txt_alamat);

        }
    }
}
