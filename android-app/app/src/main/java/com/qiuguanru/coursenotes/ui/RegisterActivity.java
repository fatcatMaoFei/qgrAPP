package com.qiuguanru.coursenotes.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;
import com.qiuguanru.coursenotes.model.AuthRequest;
import com.qiuguanru.coursenotes.model.AuthResponse;
import com.qiuguanru.coursenotes.network.ApiClient;
import com.qiuguanru.coursenotes.util.ApiErrorUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText etUsername;
    private TextInputEditText etPassword;
    private TextInputEditText etPassword2;
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etPassword2 = findViewById(R.id.etPassword2);
        btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoLogin = findViewById(R.id.tvGoLogin);

        tvGoLogin.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> doRegister());
    }

    private void doRegister() {
        String username = etUsername.getText() == null ? "" : etUsername.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String password2 = etPassword2.getText() == null ? "" : etPassword2.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            toast("请输入用户名和密码");
            return;
        }
        if (password.length() < 6) {
            toast("密码至少 6 位");
            return;
        }
        if (!password.equals(password2)) {
            toast("两次密码不一致");
            return;
        }

        btnRegister.setEnabled(false);
        ApiClient.api(this).register(new AuthRequest(username, password)).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                btnRegister.setEnabled(true);
                if (response.isSuccessful() && response.body() != null) {
                    AuthStore.saveToken(RegisterActivity.this, response.body().token);
                    startActivity(new Intent(RegisterActivity.this, CourseListActivity.class));
                    finish();
                } else {
                    toast(ApiErrorUtil.message(response));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                toast(ApiErrorUtil.throwable(t));
            }
        });
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}

