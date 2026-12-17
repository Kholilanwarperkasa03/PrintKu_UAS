package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.MainActivity;
import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.User;
import com.kholil.printku.util.SessionManager;
import com.kholil.printku.util.PasswordToggle;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnMasuk;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnMasuk = findViewById(R.id.btnMasuk);

        btnMasuk.setOnClickListener(v -> masuk());
        PasswordToggle.pasang(etPassword, findViewById(R.id.tvLihat));
        findViewById(R.id.tvLupa).setOnClickListener(v ->
                startActivity(new Intent(this, LupaSandiActivity.class)));
        findViewById(R.id.tvDaftar).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.tvGuest).setOnClickListener(v -> finish());
    }

    private void masuk() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();

        if (email.isEmpty() || pass.isEmpty()) {
            toast("Email dan kata sandi wajib diisi");
            return;
        }

        btnMasuk.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", pass);

        ApiClient.get().login(body).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> res) {
                btnMasuk.setEnabled(true);
                if (res.isSuccessful() && res.body() != null) {
                    if (res.body().success) {
                        User u = res.body().data;
                        new SessionManager(LoginActivity.this).save(u);

                        Class<?> tujuan = "admin".equals(u.role)
                                ? AdminMainActivity.class
                                : MainActivity.class;
                        Intent i = new Intent(LoginActivity.this, tujuan);
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(i);
                    } else {
                        toast(res.body().message);
                    }
                } else {
                    toast("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                btnMasuk.setEnabled(true);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}