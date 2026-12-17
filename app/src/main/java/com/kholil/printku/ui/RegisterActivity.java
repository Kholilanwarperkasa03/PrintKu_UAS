package com.kholil.printku.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.PasswordToggle;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class RegisterActivity extends AppCompatActivity {

    private EditText etNama, etEmail, etTelepon, etPassword;
    private Button btnDaftar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());

        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etTelepon = findViewById(R.id.etTelepon);
        etPassword = findViewById(R.id.etPassword);
        btnDaftar = findViewById(R.id.btnDaftar);

        btnDaftar.setOnClickListener(v -> daftar());
        PasswordToggle.pasang(etPassword, findViewById(R.id.tvLihat));
        findViewById(R.id.tvMasuk).setOnClickListener(v -> finish());
    }

    private void daftar() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telepon = etTelepon.getText().toString().trim();
        String pass = etPassword.getText().toString();

        if (nama.isEmpty() || email.isEmpty()) {
            toast("Nama dan email wajib diisi");
            return;
        }
        if (pass.length() < 8 || !pass.matches(".*[A-Za-z].*") || !pass.matches(".*\\d.*")) {
            toast("Kata sandi minimal 8 karakter, termasuk huruf dan angka");
            return;
        }

        btnDaftar.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("nama", nama);
        body.put("email", email);
        body.put("no_telepon", telepon);
        body.put("password", pass);

        ApiClient.get().register(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                btnDaftar.setEnabled(true);
                if (res.isSuccessful() && res.body() != null) {
                    toast(res.body().message);
                    if (res.body().success) finish();
                } else {
                    toast("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                btnDaftar.setEnabled(true);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}