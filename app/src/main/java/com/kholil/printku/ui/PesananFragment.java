package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.PesananItem;
import com.kholil.printku.util.OrderDraft;
import com.kholil.printku.util.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PesananFragment extends Fragment {

    private SessionManager session;
    private PesananAdapter adapter;
    private View layoutGuest, layoutDaftar;
    private TextView tvStatus, chipSemua, chipAktif, chipSelesai;
    private int mode = 0;
    private boolean sudahMuat = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_pesanan, container, false);
        session = new SessionManager(requireContext());

        layoutGuest = v.findViewById(R.id.layoutGuest);
        layoutDaftar = v.findViewById(R.id.layoutDaftar);
        tvStatus = v.findViewById(R.id.tvStatus);
        chipSemua = v.findViewById(R.id.chipSemua);
        chipAktif = v.findViewById(R.id.chipAktif);
        chipSelesai = v.findViewById(R.id.chipSelesai);
        RecyclerView rv = v.findViewById(R.id.rvPesanan);

        adapter = new PesananAdapter(p -> {
            Intent i = new Intent(requireContext(), DetailPesananActivity.class);
            i.putExtra(DetailPesananActivity.EXTRA_ID, p.id_pesanan);
            startActivity(i);
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        chipSemua.setOnClickListener(x -> ubahMode(0));
        chipAktif.setOnClickListener(x -> ubahMode(1));
        chipSelesai.setOnClickListener(x -> ubahMode(2));
        pilihChip();

        v.findViewById(R.id.btnMasukPesanan).setOnClickListener(x ->
                startActivity(new Intent(requireContext(), LoginActivity.class)));
        v.findViewById(R.id.tvBantuanPesanan).setOnClickListener(x ->
                new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                        .setTitle("Hubungi PrintKu Pusat")
                        .setMessage("Jl. Mangga Besar No. 06\nBuka 08.00–20.00")
                        .setPositiveButton("Tutup", null)
                        .show());

        v.findViewById(R.id.tvBaru).setOnClickListener(x -> {
            if (!session.isLoggedIn()) {
                startActivity(new Intent(requireContext(), LoginActivity.class));
            } else {
                OrderDraft.get().reset();
                startActivity(new Intent(requireContext(), UnggahActivity.class));
            }
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Dimuat ulang setiap kembali ke tab ini, supaya status terbaru langsung terlihat
        if (!session.isLoggedIn()) {
            layoutGuest.setVisibility(View.VISIBLE);
            layoutDaftar.setVisibility(View.GONE);
            return;
        }
        layoutGuest.setVisibility(View.GONE);
        layoutDaftar.setVisibility(View.VISIBLE);
        muat();
    }

    private void ubahMode(int m) {
        mode = m;
        pilihChip();
        adapter.setMode(m);
        perbaruiStatus();
    }

    private void pilihChip() {
        chipSemua.setSelected(mode == 0);
        chipAktif.setSelected(mode == 1);
        chipSelesai.setSelected(mode == 2);
    }

    private void muat() {
        if (!sudahMuat) tampilkanStatus("Memuat...");
        ApiClient.get().getPesanan(session.getUserId())
                .enqueue(new Callback<ApiResponse<List<PesananItem>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<PesananItem>>> call,
                                           Response<ApiResponse<List<PesananItem>>> res) {
                        if (!isAdded()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success) {
                            sudahMuat = true;
                            adapter.setData(res.body().data);
                            adapter.setMode(mode);
                            perbaruiStatus();
                        } else {
                            tampilkanStatus("Gagal memuat pesanan");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<PesananItem>>> call, Throwable t) {
                        if (!isAdded()) return;
                        tampilkanStatus("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void perbaruiStatus() {
        if (adapter.jumlahTampil() == 0) {
            tampilkanStatus(mode == 0 ? "Belum ada pesanan" : "Tidak ada pesanan di kategori ini");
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