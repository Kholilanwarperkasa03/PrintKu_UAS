package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminLayanan;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.SessionManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminLayananFragment extends Fragment {

    private SessionManager session;
    private AdminLayananAdapter adapter;
    private EditText etCari;
    private TextView tvStatus;
    private boolean sudahMuat = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_admin_layanan, container, false);
        session = new SessionManager(requireContext());

        etCari = v.findViewById(R.id.etCari);
        tvStatus = v.findViewById(R.id.tvStatus);
        RecyclerView rv = v.findViewById(R.id.rvLayanan);

        adapter = new AdminLayananAdapter(new AdminLayananAdapter.Aksi() {
            @Override
            public void edit(AdminLayanan l) {
                Intent i = new Intent(requireContext(), AdminLayananFormActivity.class);
                i.putExtra(AdminLayananFormActivity.EXTRA_LAYANAN, l);
                startActivity(i);
            }

            @Override
            public void ubahStatus(AdminLayanan l, boolean aktif) {
                kirimStatus(l, aktif);
            }
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        etCari.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override
            public void afterTextChanged(Editable s) {
                adapter.filter(s.toString());
                perbaruiStatus();
            }
        });

        v.findViewById(R.id.tvTambah).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), AdminLayananFormActivity.class)));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        muat(); // dimuat ulang setiap kembali dari layar Form
    }

    private void muat() {
        if (!sudahMuat) tampilkanStatus("Memuat...");
        ApiClient.get().adminLayananList(session.getUserId())
                .enqueue(new Callback<ApiResponse<List<AdminLayanan>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<AdminLayanan>>> call,
                                           Response<ApiResponse<List<AdminLayanan>>> res) {
                        if (!isAdded()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success) {
                            sudahMuat = true;
                            adapter.setData(res.body().data);
                            perbaruiStatus();
                        } else {
                            tampilkanStatus(res.body() != null ? res.body().message
                                    : "Gagal memuat layanan");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<AdminLayanan>>> call, Throwable t) {
                        if (!isAdded()) return;
                        tampilkanStatus("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void kirimStatus(AdminLayanan l, boolean aktif) {
        Map<String, String> body = new HashMap<>();
        body.put("id_admin", String.valueOf(session.getUserId()));
        body.put("id_layanan", String.valueOf(l.id_layanan));
        body.put("status", aktif ? "aktif" : "nonaktif");

        ApiClient.get().adminLayananStatus(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (!isAdded()) return;
                if (res.isSuccessful() && res.body() != null && res.body().success) {
                    toast(res.body().message);
                } else {
                    toast(res.body() != null ? res.body().message : "Server error: " + res.code());
                    muat(); // kembalikan tampilan sesuai database
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (!isAdded()) return;
                toast("Tidak bisa terhubung ke server");
                muat();
            }
        });
    }

    private void perbaruiStatus() {
        if (!sudahMuat) return;
        if (adapter.jumlahTampil() == 0) {
            tampilkanStatus(etCari.getText().toString().trim().isEmpty()
                    ? "Belum ada layanan" : "Layanan tidak ditemukan");
        } else {
            tampilkanStatus(null);
        }
    }

    private void tampilkanStatus(@Nullable String pesan) {
        if (pesan == null) {
            tvStatus.setVisibility(View.GONE);
        } else {
            tvStatus.setText(pesan);
            tvStatus.setVisibility(View.VISIBLE);
        }
    }

    private void toast(String s) {
        Toast.makeText(requireContext(), s, Toast.LENGTH_SHORT).show();
    }
}