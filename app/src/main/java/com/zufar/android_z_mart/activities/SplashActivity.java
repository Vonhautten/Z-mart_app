package com.zufar.android_z_mart.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import com.zufar.android_z_mart.R;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME = 1000; // 1 detik

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish(); // Tutup splash agar tidak kembali ke sini
        }, SPLASH_TIME);
    }
}
