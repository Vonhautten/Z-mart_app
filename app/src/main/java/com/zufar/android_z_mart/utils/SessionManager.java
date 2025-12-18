package com.zufar.android_z_mart.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    private Context ctx;

    public SessionManager(Context context) {
        this.ctx = context;
        prefs = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void createLoginSession(int id, String name, String email, double saldo) {
        editor.putInt("id_users", id);
        editor.putString("name", name);
        editor.putString("email", email);
        editor.putFloat("saldo", (float) saldo);
        editor.commit();
    }

    public int getUserId() {
        return prefs.getInt("id_users", -1);
    }

    public String getUserName() {
        return prefs.getString("name", "");
    }

    public String getEmail() {
        return prefs.getString("email", "");
    }

    public float getSaldo() {
        return prefs.getFloat("saldo", 0);
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}

