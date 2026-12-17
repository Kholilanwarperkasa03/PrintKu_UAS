package com.kholil.printku.ui;

import com.kholil.printku.util.DialogKeluar;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kholil.printku.MainActivity;
import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.User;
import com.kholil.printku.util.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfilFragment extends Fragment {

    private SessionManager session;
    private View layoutGuest, layoutCustomer;
    private TextView tvInisial, tvNamaHeader;
    private EditText etNama, etEmail, etTelepon, etAlamat;
    private Button btnSimpan;
    private boolean sudahMuat = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profil, container, false);
        session = new SessionManager(requireContext());

        layoutGuest = v.findViewById(R.id.layoutGuest);
        layoutCustomer = v.findViewById(R.id.layoutCustomer);
        tvInisial = v.findViewById(R.id.tvInisial);
        tvNamaHeader = v.findViewById(R.id.tvNamaHeader);
        etNama = v.findViewById(R.id.etNama);
        etEmail = v.findViewById(R.id.etEmail);
        etTelepon = v.findViewById(R.id.etTelepon);
        etAlamat = v.findViewById(R.id.etAlamat);
        btnSimpan = v.findViewById(R.id.btnSimpan);

        v.findViewById(R.id.btnMasukProfil).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), LoginActivity.class)));
        v.findViewById(R.id.btnDaftarProfil).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), RegisterActivity.class)));
        btnSimpan.setOnClickListener(x -> simpan());
        v.findViewById(R.id.tvKeluarProfil).setOnClickListener(x -> konfirmasiKeluar());

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!session.isLoggedIn()) {
            sudahMuat = false;
            layoutGuest.setVisibility(View.VISIBLE);
            layoutCustomer.setVisibility(View.GONE);
            return;
        }
        layoutGuest.setVisibility(View.GONE);
        layoutCustomer.setVisibility(View.VISIBLE);
        tampilkanHeader(session.getNama());
        if (!sudahMuat) muat();
    }

    private void muat() {
        ApiClient.get().getProfil(session.getUserId()).enqueue(new Callback<ApiResponse<User>>() {
            @Override
            public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> res) {
                if (!isAdded()) return;
                if (res.isSuccessful() && res.body() != null && res.body().success
                        && res.body().data != null) {
                    User u = res.body().data;
                    sudahMuat = true;
                    etNama.setText(u.nama);
                    etEmail.setText(u.email);
                    etTelepon.setText(u.no_telepon == null ? "" : u.no_telepon);
                    etAlamat.setText(u.alamat == null ? "" : u.alamat);
                    session.updateNama(u.nama);
                    tampilkanHeader(u.nama);
                    btnSimpan.setEnabled(true);
                    btnSimpan.setAlpha(1f);
                } else {
                    toast(res.body() != null ? res.body().message : "Gagal memuat profil");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                if (!isAdded()) return;
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void simpan() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telepon = etTelepon.getText().toString().trim();
        String alamat = etAlamat.getText().toString().trim();

        if (nama.isEmpty()) {
            toast("Nama wajib diisi");
            etNama.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }

        btnSimpan.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("id_user", String.valueOf(session.getUserId()));
        body.put("nama", nama);
        body.put("email", email);
        body.put("no_telepon", telepon);
        body.put("alamat", alamat);

        ApiClient.get().updateProfil(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (!isAdded()) return;
                btnSimpan.setEnabled(true);
                if (res.isSuccessful() && res.body() != null) {
                    toast(res.body().message);
                    if (res.body().success) {
                        session.updateNama(nama);
                        tampilkanHeader(nama);
                    }
                } else {
                    toast("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (!isAdded()) return;
                btnSimpan.setEnabled(true);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void konfirmasiKeluar() {
        DialogKeluar.tampilkan(requireContext(), () -> {
            session.logout();
            Intent i = new Intent(requireContext(), MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void tampilkanHeader(String nama) {
        tvNamaHeader.setText(nama);
        tvInisial.setText(inisial(nama));
    }

    private String inisial(String nama) {
        if (nama == null || nama.trim().isEmpty()) return "?";
        String[] kata = nama.trim().split("\\s+");
        String s = kata[0].substring(0, 1);
        if (kata.length > 1) s += kata[1].substring(0, 1);
        return s.toUpperCase();
    }

    private void toast(String s) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_LONG).show();
    }
}