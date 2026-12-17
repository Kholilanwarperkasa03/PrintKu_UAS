package com.kholil.printku.ui;

import android.os.Bundle;
import android.util.Patterns;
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

public class LupaSandiActivity extends AppCompatActivity {

    private EditText etEmail, etTelepon, etPassword;
    private Button btnReset;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lupa_sandi);

        etEmail = findViewById(R.id.etEmail);
        etTelepon = findViewById(R.id.etTelepon);
        etPassword = findViewById(R.id.etPassword);
        btnReset = findViewById(R.id.btnReset);

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        PasswordToggle.pasang(etPassword, findViewById(R.id.tvLihat));
        btnReset.setOnClickListener(v -> reset());
    }

    private void reset() {
        String email = etEmail.getText().toString().trim();
        String telepon = etTelepon.getText().toString().trim();
        String pass = etPassword.getText().toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }
        if (telepon.length() < 8) {
            toast("Isi nomor telepon yang terdaftar");
            etTelepon.requestFocus();
            return;
        }
        if (pass.length() < 8 || !pass.matches(".*[A-Za-z].*") || !pass.matches(".*\\d.*")) {
            toast("Kata sandi minimal 8 karakter, termasuk huruf dan angka");
            etPassword.requestFocus();
            return;
        }

        btnReset.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("no_telepon", telepon);
        body.put("password_baru", pass);

        ApiClient.get().lupaSandi(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (isFinishing()) return;
                btnReset.setEnabled(true);
                if (res.isSuccessful() && res.body() != null) {
                    toast(res.body().message);
                    if (res.body().success) finish();
                } else {
                    toast("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (isFinishing()) return;
                btnReset.setEnabled(true);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}