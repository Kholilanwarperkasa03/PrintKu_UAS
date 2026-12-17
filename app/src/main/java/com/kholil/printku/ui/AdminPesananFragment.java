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
import com.kholil.printku.model.AdminPesananItem;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminPesananFragment extends Fragment {

    private SessionManager session;
    private AdminPesananAdapter adapter;
    private EditText etCari;
    private TextView tvStatus, chipSemua, chipVerifikasi, chipDiproses;

    private final List<AdminPesananItem> semua = new ArrayList<>();
    private int mode = 0; // 0 = semua, 1 = verifikasi, 2 = diproses
    private boolean sudahMuat = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_admin_pesanan, container, false);
        session = new SessionManager(requireContext());

        etCari = v.findViewById(R.id.etCari);
        tvStatus = v.findViewById(R.id.tvStatus);
        chipSemua = v.findViewById(R.id.chipSemua);
        chipVerifikasi = v.findViewById(R.id.chipVerifikasi);
        chipDiproses = v.findViewById(R.id.chipDiproses);
        RecyclerView rv = v.findViewById(R.id.rvPesanan);

        // Filter awal dari dashboard (mis. "6 pembayaran perlu dicek")
        AdminMainActivity act = (AdminMainActivity) requireActivity();
        if (act.filterAwal >= 0) {
            mode = act.filterAwal;
            act.filterAwal = -1;
        }

        adapter = new AdminPesananAdapter(p -> {
            Intent i = new Intent(requireContext(), AdminDetailActivity.class);
            i.putExtra(AdminDetailActivity.EXTRA_ID, p.id_pesanan);
            startActivity(i);
        });
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        chipSemua.setOnClickListener(x -> ubahMode(0));
        chipVerifikasi.setOnClickListener(x -> ubahMode(1));
        chipDiproses.setOnClickListener(x -> ubahMode(2));

        etCari.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { terapkan(); }
        });

        terapkan();
        Ikon.ketukKanan(v.findViewById(R.id.etCari), () -> new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Filter status")
                .setItems(new String[]{"Semua", "Verifikasi", "Diproses"}, (d, i) -> v.findViewById(
                        i == 0 ? R.id.chipSemua : i == 1 ? R.id.chipVerifikasi : R.id.chipDiproses)
                        .performClick())
                .show());

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        muat(); // dimuat ulang setiap kembali dari layar Detail
    }

    private void ubahMode(int m) {
        mode = m;
        terapkan();
    }

    private void muat() {
        if (!sudahMuat) tampilkanStatus("Memuat...");
        ApiClient.get().adminPesanan(session.getUserId())
                .enqueue(new Callback<ApiResponse<List<AdminPesananItem>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<AdminPesananItem>>> call,
                                           Response<ApiResponse<List<AdminPesananItem>>> res) {
                        if (!isAdded()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success) {
                            sudahMuat = true;
                            semua.clear();
                            semua.addAll(res.body().data);
                            terapkan();
                        } else {
                            tampilkanStatus(res.body() != null ? res.body().message
                                    : "Gagal memuat pesanan");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<AdminPesananItem>>> call, Throwable t) {
                        if (!isAdded()) return;
                        tampilkanStatus("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void terapkan() {
        String k = etCari.getText().toString().toLowerCase().trim();
        int nVerif = 0, nProses = 0;
        List<AdminPesananItem> hasil = new ArrayList<>();

        for (AdminPesananItem p : semua) {
            boolean verif = "Verifikasi".equals(p.status_pesanan);
            boolean proses = "Diproses".equals(p.status_pesanan);
            if (verif) nVerif++;
            if (proses) nProses++;

            boolean cocokStatus = mode == 0 || (mode == 1 && verif) || (mode == 2 && proses);
            boolean cocokCari = k.isEmpty()
                    || (p.kode_pesanan != null && p.kode_pesanan.toLowerCase().contains(k))
                    || (p.nama != null && p.nama.toLowerCase().contains(k));
            if (cocokStatus && cocokCari) hasil.add(p);
        }

        adapter.setData(hasil);

        chipSemua.setText("Semua · " + semua.size());
        chipVerifikasi.setText("Verifikasi · " + nVerif);
        chipDiproses.setText("Diproses · " + nProses);
        chipSemua.setSelected(mode == 0);
        chipVerifikasi.setSelected(mode == 1);
        chipDiproses.setSelected(mode == 2);

        if (!sudahMuat) return;
        tampilkanStatus(hasil.isEmpty() ? "Tidak ada pesanan" : null);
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