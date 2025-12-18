package com.zufar.android_z_mart.utils;

public class ApiUrl {
    public static final String BASE_URL = "http://192.168.0.117/android/android_z_mart/";
    public static final String IMAGE_URL = "http://192.168.0.117/z_mart/public/images/";

    public static final String LOGIN = BASE_URL + "auth/login.php";
    public static final String REGISTER = BASE_URL + "auth/register.php";
    public static final String GET_CATEGORIES = BASE_URL + "categories/get_categories.php";
    public static final String GET_PRODUCTS = BASE_URL + "products/get_products.php";
    public static final String ADD_TO_CART = BASE_URL + "cart/add_to_cart.php";
    public static final String DELETE_CART = BASE_URL + "cart/delete_cart.php";
    public static final String GET_CART = BASE_URL + "cart/get_cart.php";
    public static final String CHECKOUT = BASE_URL + "cart/checkout_cart.php";
    public static final String GET_ORDERS = BASE_URL + "orders/get_orders.php";
    public static final String DIRECT_ORDER = BASE_URL + "orders/direct_order.php";
    public static final String TOPUP = BASE_URL + "users/topup.php";
    public static final String GET_USERS = BASE_URL + "users/get_user.php";
    public static final String CHANGE_PASSWORD = BASE_URL + "users/change_password.php";

    public static String getImageUrl(String imageName) {
        return IMAGE_URL + imageName;
    }
}
