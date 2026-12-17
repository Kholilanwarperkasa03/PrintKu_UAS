package com.kholil.printku.ui;

import com.kholil.printku.util.Ikon;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminPelangganItem;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminPelangganFragment extends Fragment {

    private SessionManager session;
    private AdminPelangganAdapter adapter;
    private EditText etCari;
    private TextView tvStatus, tvJumlahTotal;
    private boolean sudahMuat = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_admin_pelanggan, container, false);
        session = new SessionManager(requireContext());

        etCari = v.findViewById(R.id.etCari);
        tvStatus = v.findViewById(R.id.tvStatus);
        tvJumlahTotal = v.findViewById(R.id.tvJumlahTotal);
        RecyclerView rv = v.findViewById(R.id.rvPelanggan);

        adapter = new AdminPelangganAdapter(p -> {
            Intent i = new Intent(requireContext(), AdminPelangganFormActivity.class);
            i.putExtra(AdminPelangganFormActivity.EXTRA_ID, p.id_user);
            startActivity(i);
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
                startActivity(new Intent(requireContext(), AdminPelangganFormActivity.class)));
        Ikon.ketukKanan(etCari, () -> new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Filter akun")
                .setItems(new String[]{"Semua", "Aktif", "Nonaktif"}, (d, i) -> {
                    adapter.setStatus(i);
                    tampilkanStatus(adapter.jumlahTampil() == 0 ? "Tidak ada pelanggan" : null);
                })
                .show());


        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        muat(); // dimuat ulang setiap kembali dari layar Detail
    }

    private void muat() {
        if (!sudahMuat) tampilkanStatus("Memuat...");
        ApiClient.get().adminPelanggan(session.getUserId())
                .enqueue(new Callback<ApiResponse<List<AdminPelangganItem>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<AdminPelangganItem>>> call,
                                           Response<ApiResponse<List<AdminPelangganItem>>> res) {
                        if (!isAdded()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success) {
                            sudahMuat = true;
                            adapter.setData(res.body().data);
                            tvJumlahTotal.setText(adapter.total() + " pelanggan terdaftar");
                            perbaruiStatus();
                        } else {
                            tampilkanStatus(res.body() != null ? res.body().message
                                    : "Gagal memuat pelanggan");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<AdminPelangganItem>>> call, Throwable t) {
                        if (!isAdded()) return;
                        tampilkanStatus("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void perbaruiStatus() {
        if (!sudahMuat) return;
        if (adapter.jumlahTampil() == 0) {
            tampilkanStatus(etCari.getText().toString().trim().isEmpty()
                    ? "Belum ada pelanggan" : "Pelanggan tidak ditemukan");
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
}