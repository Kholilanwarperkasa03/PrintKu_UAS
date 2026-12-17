package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminLaporan;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.Rows;
import com.kholil.printku.util.SessionManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminLaporanFragment extends Fragment {

    private static final String[] KODE = {"hari", "7", "30", "bulan"};
    private static final String[] NAMA = {"Hari ini", "7 hari terakhir", "30 hari terakhir", "Bulan ini"};

    private SessionManager session;
    private int pilihan = 1; // bawaan: 7 hari terakhir
    private AdminLaporan data;

    private TextView tvPeriode, tvRentang, tvOmzet, tvTotalPesanan, tvSelesai,
            tvStatus, tvChartKosong, tvLayananKosong;
    private BarChartView chart;
    private LinearLayout llLayanan;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_admin_laporan, container, false);
        session = new SessionManager(requireContext());

        tvPeriode = v.findViewById(R.id.tvPeriode);
        tvRentang = v.findViewById(R.id.tvRentang);
        tvOmzet = v.findViewById(R.id.tvOmzet);
        tvTotalPesanan = v.findViewById(R.id.tvTotalPesanan);
        tvSelesai = v.findViewById(R.id.tvSelesai);
        tvStatus = v.findViewById(R.id.tvStatus);
        tvChartKosong = v.findViewById(R.id.tvChartKosong);
        tvLayananKosong = v.findViewById(R.id.tvLayananKosong);
        chart = v.findViewById(R.id.chart);
        llLayanan = v.findViewById(R.id.llLayanan);

        tvPeriode.setText(NAMA[pilihan]);

        v.findViewById(R.id.cardPeriode).setOnClickListener(x ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Pilih periode")
                        .setSingleChoiceItems(NAMA, pilihan, (dialog, which) -> {
                            pilihan = which;
                            dialog.dismiss();
                            tvPeriode.setText(NAMA[pilihan]);
                            muat();
                        })
                        .setNegativeButton("Batal", null)
                        .show());

        v.findViewById(R.id.tvBagikan).setOnClickListener(x -> bagikan());
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        muat(); // dimuat ulang setiap kembali ke tab ini
    }

    private void muat() {
        if (data == null) tampilkanStatus("Memuat...");
        ApiClient.get().adminLaporan(session.getUserId(), KODE[pilihan])
                .enqueue(new Callback<ApiResponse<AdminLaporan>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AdminLaporan>> call,
                                           Response<ApiResponse<AdminLaporan>> res) {
                        if (!isAdded()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success
                                && res.body().data != null) {
                            tampil(res.body().data);
                        } else {
                            tampilkanStatus(res.body() != null ? res.body().message
                                    : "Gagal memuat laporan");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<AdminLaporan>> call, Throwable t) {
                        if (!isAdded()) return;
                        tampilkanStatus("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void tampil(AdminLaporan d) {
        data = d;
        tvStatus.setVisibility(View.GONE);

        tvRentang.setText(rentang(d));
        tvOmzet.setText(Format.rupiah(d.omzet));
        tvTotalPesanan.setText(String.valueOf(d.total_pesanan));
        tvSelesai.setText(String.valueOf(d.pesanan_selesai));

        // Grafik harian
        int n = d.harian == null ? 0 : d.harian.size();
        float[] nilai = new float[n];
        String[] label = new String[n];
        boolean adaOmzet = false;
        for (int i = 0; i < n; i++) {
            AdminLaporan.Harian h = d.harian.get(i);
            nilai[i] = (float) h.omzet;
            if (h.omzet > 0) adaOmzet = true;
            label[i] = String.valueOf(Integer.parseInt(h.tanggal.substring(8, 10)));
        }
        chart.setData(nilai, label);
        chart.setVisibility(adaOmzet ? View.VISIBLE : View.GONE);
        tvChartKosong.setVisibility(adaOmzet ? View.GONE : View.VISIBLE);

        // Kontribusi layanan
        llLayanan.removeAllViews();
        if (d.layanan == null || d.layanan.isEmpty()) {
            tvLayananKosong.setVisibility(View.VISIBLE);
        } else {
            tvLayananKosong.setVisibility(View.GONE);
            for (AdminLaporan.PerLayanan l : d.layanan) {
                Rows.baris(requireContext(), llLayanan, l.nama_layanan,
                        Format.rupiah(l.omzet), true);
            }
        }
    }

    private String rentang(AdminLaporan d) {
        String a = Format.tanggal(d.dari + " 00:00:00");
        String b = Format.tanggal(d.sampai + " 00:00:00");
        return d.dari.equals(d.sampai) ? a : a + " – " + b;
    }

    private void bagikan() {
        if (data == null) {
            Toast.makeText(requireContext(), "Laporan belum dimuat", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Laporan PrintKu\n");
        sb.append("Periode: ").append(NAMA[pilihan]).append(" (").append(rentang(data)).append(")\n\n");
        sb.append("Total omzet: ").append(Format.rupiah(data.omzet)).append("\n");
        sb.append("Total pesanan: ").append(data.total_pesanan).append("\n");
        sb.append("Pesanan selesai: ").append(data.pesanan_selesai).append("\n");

        if (data.layanan != null && !data.layanan.isEmpty()) {
            sb.append("\nKontribusi layanan:\n");
            for (AdminLaporan.PerLayanan l : data.layanan) {
                sb.append("- ").append(l.nama_layanan).append(": ")
                        .append(Format.rupiah(l.omzet)).append("\n");
            }
        }

        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, "Laporan PrintKu");
        i.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(i, "Bagikan laporan"));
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