package com.kholil.printku.ui;

import com.kholil.printku.model.User;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import android.graphics.Color;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminDashboard;
import com.kholil.printku.model.AdminPesananItem;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminRingkasanFragment extends Fragment {

    private SessionManager session;
    private TextView tvOmzet, tvTerkonfirmasi, tvHariIni, tvDiproses, tvPerlu, tvKosong;
    private View cardPerlu;
    private LinearLayout llTerbaru;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_admin_ringkasan, container, false);
        session = new SessionManager(requireContext());

        tvOmzet = v.findViewById(R.id.tvOmzet);
        tvTerkonfirmasi = v.findViewById(R.id.tvTerkonfirmasi);
        tvHariIni = v.findViewById(R.id.tvHariIni);
        tvDiproses = v.findViewById(R.id.tvDiproses);
        tvPerlu = v.findViewById(R.id.tvPerlu);
        tvKosong = v.findViewById(R.id.tvKosong);
        cardPerlu = v.findViewById(R.id.cardPerlu);
        llTerbaru = v.findViewById(R.id.llTerbaru);

        TimeZone wib = TimeZone.getTimeZone("Asia/Jakarta");
        Calendar cal = Calendar.getInstance(wib);
        int jam = cal.get(Calendar.HOUR_OF_DAY);
        String sapa = jam < 11 ? "pagi" : jam < 15 ? "siang" : jam < 18 ? "sore" : "malam";
        ((TextView) v.findViewById(R.id.tvSalam)).setText("Selamat " + sapa + ", Admin.");

        SimpleDateFormat f = new SimpleDateFormat("EEEE, d MMMM yyyy", new Locale("id", "ID"));
        f.setTimeZone(wib);
        ((TextView) v.findViewById(R.id.tvTanggal)).setText(f.format(new Date()));

        v.findViewById(R.id.tvProfil).setOnClickListener(x -> bukaAkun());
        v.findViewById(R.id.ivLonceng).setOnClickListener(x ->
                ((AdminMainActivity) requireActivity()).pindahTab(R.id.nav_a_pesanan, 1));

        cardPerlu.setOnClickListener(x ->
                ((AdminMainActivity) requireActivity()).pindahTab(R.id.nav_a_pesanan, 1));
        v.findViewById(R.id.tvLihatSemua).setOnClickListener(x ->
                ((AdminMainActivity) requireActivity()).pindahTab(R.id.nav_a_pesanan, 0));

        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        muat();
    }

    private void muat() {
        ApiClient.get().adminDashboard(session.getUserId())
                .enqueue(new Callback<ApiResponse<AdminDashboard>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AdminDashboard>> call,
                                           Response<ApiResponse<AdminDashboard>> res) {
                        if (!isAdded()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success
                                && res.body().data != null) {
                            tampil(res.body().data);
                        } else {
                            tvKosong.setText(res.body() != null ? res.body().message
                                    : "Gagal memuat ringkasan");
                            tvKosong.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<AdminDashboard>> call, Throwable t) {
                        if (!isAdded()) return;
                        tvKosong.setText("Tidak bisa terhubung ke server");
                        tvKosong.setVisibility(View.VISIBLE);
                    }
                });
    }

    /** Panel bawah "Akun Admin". */
    private void bukaAkun() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View s = getLayoutInflater().inflate(R.layout.sheet_akun_admin, null);
        dialog.setContentView(s);
        ((View) s.getParent()).setBackgroundColor(Color.TRANSPARENT);

        ((TextView) s.findViewById(R.id.tvNamaAdmin)).setText(session.getNama());
        TextView tvEmail = s.findViewById(R.id.tvEmailAdmin);
        tvEmail.setText(session.getEmail());
        // Sesi lama belum menyimpan email, jadi ambil dari server
        if (session.getEmail().isEmpty()) {
            ApiClient.get().getProfil(session.getUserId()).enqueue(new Callback<ApiResponse<User>>() {
                @Override
                public void onResponse(Call<ApiResponse<User>> call, Response<ApiResponse<User>> res) {
                    if (res.isSuccessful() && res.body() != null && res.body().data != null) {
                        tvEmail.setText(res.body().data.email);
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<User>> call, Throwable t) {
                    // email hanya pelengkap; biarkan kosong
                }
            });
        }

        s.findViewById(R.id.btnKeluarAdmin).setOnClickListener(x -> {
            dialog.dismiss();
            ((AdminMainActivity) requireActivity()).keluar();
        });
        dialog.show();
    }

    private void tampil(AdminDashboard d) {
        tvOmzet.setText(Format.rupiah(d.omzet));
        tvTerkonfirmasi.setText(d.jumlah_terkonfirmasi + " pembayaran terkonfirmasi");
        tvHariIni.setText(String.valueOf(d.pesanan_hari_ini));
        tvDiproses.setText(String.valueOf(d.diproses));

        if (d.perlu_dicek > 0) {
            tvPerlu.setText(d.perlu_dicek + " pembayaran perlu dicek");
            cardPerlu.setVisibility(View.VISIBLE);
        } else {
            cardPerlu.setVisibility(View.GONE);
        }

        llTerbaru.removeAllViews();
        if (d.terbaru == null || d.terbaru.isEmpty()) {
            tvKosong.setText("Belum ada pesanan");
            tvKosong.setVisibility(View.VISIBLE);
            return;
        }
        tvKosong.setVisibility(View.GONE);

        for (AdminPesananItem p : d.terbaru) {
            View item = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_admin_pesanan, llTerbaru, false);
            AdminPesananAdapter.isi(item, p, true);
            item.setOnClickListener(x -> {
                Intent i = new Intent(requireContext(), AdminDetailActivity.class);
                i.putExtra(AdminDetailActivity.EXTRA_ID, p.id_pesanan);
                startActivity(i);
            });
            llTerbaru.addView(item);
        }
    }
}