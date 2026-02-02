package com.qiuguanru.coursenotes.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            String token = AuthStore.getToken(this);
            if (token == null || token.isEmpty()) {
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                startActivity(new Intent(this, CourseListActivity.class));
            }
            finish();
        }, 500);
    }
}

