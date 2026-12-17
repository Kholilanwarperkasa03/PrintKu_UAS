package com.kholil.printku.ui;

import android.widget.ImageView;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.PesananDetail;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.SessionManager;
import com.kholil.printku.util.StatusUi;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetailPesananActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_pesanan";

    private static final String[][] LANGKAH = {
            {"Menunggu Bayar", "Pesanan dibuat"},
            {"Verifikasi", "Bukti pembayaran dikirim"},
            {"Diproses", "Sedang diproses"},
            {"Siap Diambil", "Siap diambil"},
            {"Selesai", "Selesai"}
    };

    private SessionManager session;
    private int idPesanan;

    private TextView tvKode, tvBadge, tvTanggal, tvJudulStatus, tvKetStatus, tvWarn,
            tvNamaFile, tvCatatan;
    private LinearLayout llProgres, llItem, llCatatan;
    private android.widget.Button btnBayar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_pesanan);

        session = new SessionManager(this);
        idPesanan = getIntent().getIntExtra(EXTRA_ID, 0);
        if (idPesanan == 0 || !session.isLoggedIn()) {
            finish();
            return;
        }

        tvKode = findViewById(R.id.tvKode);
        tvBadge = findViewById(R.id.tvBadge);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvJudulStatus = findViewById(R.id.tvJudulStatus);
        tvKetStatus = findViewById(R.id.tvKetStatus);
        tvWarn = findViewById(R.id.tvWarn);
        tvNamaFile = findViewById(R.id.tvNamaFile);
        tvCatatan = findViewById(R.id.tvCatatan);
        llProgres = findViewById(R.id.llProgres);
        llItem = findViewById(R.id.llItem);
        llCatatan = findViewById(R.id.llCatatan);
        btnBayar = findViewById(R.id.btnBayar);

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        NavBawah.pasang(this, R.id.nav_pesanan);
        findViewById(R.id.tvHubungi).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Hubungi PrintKu Pusat")
                        .setMessage("Jl. Mangga Besar No. 06\nBuka 08.00–20.00")
                        .setPositiveButton("Tutup", null)
                        .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat(); // dimuat ulang setiap kembali dari layar Pembayaran
    }

    private void muat() {
        ApiClient.get().getDetailPesanan(session.getUserId(), idPesanan)
                .enqueue(new Callback<ApiResponse<PesananDetail>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<PesananDetail>> call,
                                           Response<ApiResponse<PesananDetail>> res) {
                        if (isFinishing()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success
                                && res.body().data != null) {
                            tampil(res.body().data);
                        } else {
                            toast(res.body() != null ? res.body().message : "Gagal memuat detail");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<PesananDetail>> call, Throwable t) {
                        if (isFinishing()) return;
                        toast("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void tampil(PesananDetail p) {
        tvKode.setText("#" + p.kode_pesanan);
        StatusUi.pasang(tvBadge, p.status_pesanan);
        tvTanggal.setText(Format.tanggalJam(p.tanggal_pesanan));
        tvNamaFile.setText(p.nama_file == null ? "(dokumen)" : p.nama_file);

        judulStatus(p);

        // Pembayaran ditolak: pesanan kembali ke "Menunggu Bayar" supaya bukti bisa diunggah ulang
        if (p.pembayaran != null && "ditolak".equals(p.pembayaran.status_pembayaran)) {
            String alasan = p.pembayaran.alasan_penolakan;
            tvWarn.setText("Pembayaran ditolak" + (alasan == null || alasan.isEmpty() ? "" : ": " + alasan)
                    + ". Silakan unggah ulang bukti pembayaran.");
            tvWarn.setVisibility(android.view.View.VISIBLE);
        } else {
            tvWarn.setVisibility(android.view.View.GONE);
        }

        progres(p);
        rincian(p);

        if (p.catatan != null && !p.catatan.trim().isEmpty()) {
            tvCatatan.setText(p.catatan);
            llCatatan.setVisibility(android.view.View.VISIBLE);
        } else {
            llCatatan.setVisibility(android.view.View.GONE);
        }

        if ("Menunggu Bayar".equals(p.status_pesanan)) {
            boolean ulang = p.pembayaran != null && "ditolak".equals(p.pembayaran.status_pembayaran);
            btnBayar.setText(ulang ? "Unggah ulang bukti" : "Bayar sekarang");
            btnBayar.setVisibility(android.view.View.VISIBLE);
            btnBayar.setOnClickListener(v -> {
                Intent i = new Intent(this, PembayaranActivity.class);
                i.putExtra(PembayaranActivity.EXTRA_ID, p.id_pesanan);
                i.putExtra(PembayaranActivity.EXTRA_KODE, p.kode_pesanan);
                i.putExtra(PembayaranActivity.EXTRA_TOTAL, p.total_biaya);
                i.putExtra(PembayaranActivity.EXTRA_TANGGAL, p.tanggal_pesanan);
                startActivity(i);
            });
        } else {
            btnBayar.setVisibility(android.view.View.GONE);
        }
    }

    private void judulStatus(PesananDetail p) {
        String judul, ket;
        switch (p.status_pesanan) {
            case "Menunggu Bayar":
                judul = "Menunggu pembayaran";
                ket = "Selesaikan pembayaran dan unggah bukti transfer.";
                break;
            case "Verifikasi":
                judul = "Pembayaran sedang diverifikasi";
                ket = "Admin memverifikasi dalam ±30 menit.";
                break;
            case "Diproses":
                judul = "Dokumen sedang dicetak";
                ket = "Perkiraan siap diambil " + Format.estimasi(p.perkiraan_selesai)
                        + ".\nKami kabari saat pesananmu siap.";
                break;
            case "Siap Diambil":
                judul = "Pesananmu siap diambil";
                ket = "Ambil di PrintKu Pusat, Jl. Mangga Besar No. 06 (08.00–20.00).";
                break;
            case "Selesai":
                judul = "Pesanan selesai";
                ket = "Terima kasih sudah mencetak di PrintKu.";
                break;
            case "Ditolak":
                judul = "Pesanan ditolak";
                ket = "Hubungi toko untuk informasi lebih lanjut.";
                break;
            default:
                judul = "Pesanan dibatalkan";
                ket = "Batas waktu pembayaran terlewat. Silakan buat pesanan baru.";
        }
        tvJudulStatus.setText(judul);
        tvKetStatus.setText(ket);
    }

    private void progres(PesananDetail p) {
        llProgres.removeAllViews();
        boolean ditolak = "Ditolak".equals(p.status_pesanan);
        boolean dibatalkan = "Dibatalkan".equals(p.status_pesanan);
        boolean berhenti = ditolak || dibatalkan; // status akhir yang bukan alur normal

        for (String[] l : LANGKAH) {
            String waktu = null;
            if (p.riwayat != null) {
                for (PesananDetail.Riwayat r : p.riwayat) {
                    if (l[0].equals(r.status)) waktu = r.waktu_update; // ambil yang terbaru
                }
            }
            if (berhenti && waktu == null) continue; // ditolak/dibatalkan: tampilkan hanya langkah yang dicapai
            barisProgres(l[1], waktu != null ? Format.jam(waktu) : "Menunggu", waktu != null, false);
        }

        if (berhenti) {
            String akhir = ditolak ? "Ditolak" : "Dibatalkan";
            String w = null;
            if (p.riwayat != null) {
                for (PesananDetail.Riwayat r : p.riwayat) {
                    if (akhir.equals(r.status)) w = r.waktu_update;
                }
            }
            barisProgres(akhir, w != null ? Format.jam(w) : "", true, true);
        }
    }

    private void barisProgres(String teks, String waktu, boolean selesai, boolean merah) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(14);
        row.setLayoutParams(lp);

        ImageView ikon = new ImageView(this);
        ikon.setLayoutParams(new LinearLayout.LayoutParams(dp(28), dp(28)));
        ikon.setBackgroundResource(merah ? R.drawable.bg_badge_merah
                : (selesai ? R.drawable.bg_info : R.drawable.bg_input));
        ikon.setPadding(dp(6), dp(6), dp(6), dp(6));
        ikon.setImageResource(merah ? R.drawable.ic_silang
                : (selesai ? R.drawable.ic_cek : R.drawable.ic_jam));
        ikon.setColorFilter(merah ? getColor(R.color.merah)
                : (selesai ? getColor(R.color.teal) : 0xFF9AA8A5));

        TextView tv = new TextView(this);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMarginStart(dp(12));
        tv.setLayoutParams(tlp);
        tv.setText(teks);
        tv.setTextColor(selesai ? getColor(R.color.hijau_tua) : 0xFF6B7F7C);
        if (selesai) tv.setTypeface(tv.getTypeface(), Typeface.BOLD);

        TextView tw = new TextView(this);
        tw.setText(waktu);
        tw.setTextColor(0xFF6B7F7C);
        tw.setTextSize(13);

        row.addView(ikon);
        row.addView(tv);
        row.addView(tw);
        llProgres.addView(row);
    }

    private void rincian(PesananDetail p) {
        llItem.removeAllViews();

        if (p.detail != null) {
            for (PesananDetail.Item it : p.detail) {
                baris(llItem, it.nama_layanan, Format.rupiah(it.subtotal), false);
                String spek;
                if (it.ukuran_kertas != null) {
                    spek = it.ukuran_kertas + " · " + it.jenis_cetak + " · " + it.sisi_cetak
                            + " · " + it.jumlah_halaman + " halaman × " + it.jumlah_salinan + " salinan";
                } else {
                    spek = it.jumlah_salinan + " dokumen";
                }
                kecil(llItem, spek);
            }
        }

        String bayar;
        switch (p.status_pesanan) {
            case "Menunggu Bayar": bayar = "Belum dibayar"; break;
            case "Verifikasi": bayar = "Menunggu verifikasi"; break;
            case "Ditolak": bayar = "Ditolak"; break;
            case "Dibatalkan": bayar = "Dibatalkan"; break;
            default: bayar = "Lunas";
        }
        baris(llItem, "Total pembayaran", Format.rupiah(p.total_biaya) + " · " + bayar, true);
        baris(llItem, "Pengambilan", "PrintKu Pusat", true);
    }

    private void baris(LinearLayout parent, String label, String nilai, boolean labelAbu) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        row.setLayoutParams(lp);

        TextView l = new TextView(this);
        l.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        l.setText(label);
        l.setTextColor(labelAbu ? 0xFF6B7F7C : getColor(R.color.hijau_tua));
        if (!labelAbu) l.setTypeface(l.getTypeface(), Typeface.BOLD);

        TextView n = new TextView(this);
        n.setText(nilai);
        n.setGravity(Gravity.END);
        n.setTextColor(getColor(R.color.hijau_tua));
        n.setTypeface(n.getTypeface(), Typeface.BOLD);

        row.addView(l);
        row.addView(n);
        parent.addView(row);
    }

    private void kecil(LinearLayout parent, String teks) {
        TextView t = new TextView(this);
        t.setText(teks);
        t.setTextColor(0xFF6B7F7C);
        t.setTextSize(13);
        parent.addView(t);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}