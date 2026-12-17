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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.Layanan;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LayananFragment extends Fragment {

    private LayananAdapter adapter;
    private TextView tvStatus;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_layanan, container, false);

        tvStatus = v.findViewById(R.id.tvStatus);
        RecyclerView rv = v.findViewById(R.id.rvLayanan);
        EditText etCari = v.findViewById(R.id.etCari);

        adapter = new LayananAdapter(l -> {
            Intent i = new Intent(requireContext(), DetailLayananActivity.class);
            i.putExtra("layanan", l);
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
                tampilkanStatus(adapter.jumlahTampil() == 0 ? "Layanan tidak ditemukan" : null);
            }
        });

        v.findViewById(R.id.tvKembaliLayanan).setOnClickListener(x ->
                ((com.kholil.printku.MainActivity) requireActivity()).pindahTab(R.id.nav_beranda));

        muat();
        return v;
    }

    private void muat() {
        tampilkanStatus("Memuat...");
        ApiClient.get().getLayanan().enqueue(new Callback<ApiResponse<List<Layanan>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Layanan>>> call,
                                   Response<ApiResponse<List<Layanan>>> res) {
                if (!isAdded()) return;
                if (res.isSuccessful() && res.body() != null && res.body().success) {
                    adapter.setData(res.body().data);
                    tampilkanStatus(adapter.jumlahTampil() == 0 ? "Belum ada layanan" : null);
                } else {
                    tampilkanStatus("Gagal memuat layanan");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Layanan>>> call, Throwable t) {
                if (!isAdded()) return;
                tampilkanStatus("Tidak bisa terhubung ke server");
            }
        });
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