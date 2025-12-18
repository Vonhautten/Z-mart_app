package com.zufar.android_z_mart.models;

public class Order {
    private int id;
    private String name;
    private String image;
    private int price;
    private int quantity;
    private String status;
    private String alamat_pengiriman;

    // Getter-setter
    public int getId() { return id; }
    public String getName() { return name; }
    public String getImage() { return image; }
    public int getPrice() { return price; }
    public int getQuantity() { return quantity; }

    public String getStatus() {return status;}
    public void setStatus(String status) {this.status = status;}
    public String getAlamat_pengiriman() {return alamat_pengiriman;}
    public void setAlamat_pengiriman(String alamat_pengiriman) {this.alamat_pengiriman = alamat_pengiriman;}
}

