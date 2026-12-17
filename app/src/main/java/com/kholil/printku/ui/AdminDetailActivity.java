package com.kholil.printku.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.PopupMenu;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminPesananDetail;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.PesananDetail;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.Rows;
import com.kholil.printku.util.SessionManager;
import com.kholil.printku.util.StatusUi;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_pesanan";

    private SessionManager session;
    private int idPesanan;
    private AdminPesananDetail data;
    private String statusDipilih;

    private TextView tvKode, tvBadge, tvTanggal, tvNama, tvKontak, tvNamaFile, tvCatatan,
            tvPilihStatus, tvInfoStatus, tvAmbil, tvLihatBukti;
    private LinearLayout llItem, llCatatan, llStatus;
    private Button btnAksi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_detail);

        session = new SessionManager(this);
        idPesanan = getIntent().getIntExtra(EXTRA_ID, 0);
        if (idPesanan == 0 || !session.isLoggedIn() || !"admin".equals(session.getRole())) {
            finish();
            return;
        }

        tvKode = findViewById(R.id.tvKode);
        tvBadge = findViewById(R.id.tvBadge);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvNama = findViewById(R.id.tvNama);
        tvKontak = findViewById(R.id.tvKontak);
        tvNamaFile = findViewById(R.id.tvNamaFile);
        tvCatatan = findViewById(R.id.tvCatatan);
        tvPilihStatus = findViewById(R.id.tvPilihStatus);
        tvInfoStatus = findViewById(R.id.tvInfoStatus);
        tvAmbil = findViewById(R.id.tvAmbil);
        tvLihatBukti = findViewById(R.id.tvLihatBukti);
        llItem = findViewById(R.id.llItem);
        llCatatan = findViewById(R.id.llCatatan);
        llStatus = findViewById(R.id.llStatus);
        btnAksi = findViewById(R.id.btnAksi);

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        findViewById(R.id.ivChat).setOnClickListener(v -> kirimPesan());
        tvLihatBukti.setOnClickListener(v -> bukaBukti());
        findViewById(R.id.ivUnduh).setOnClickListener(v -> unduhDokumen());
        tvPilihStatus.setOnClickListener(v -> pilihStatus());
        btnAksi.setOnClickListener(v -> aksiUtama());
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat();
    }

    private void muat() {
        ApiClient.get().adminDetail(session.getUserId(), idPesanan)
                .enqueue(new Callback<ApiResponse<AdminPesananDetail>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AdminPesananDetail>> call,
                                           Response<ApiResponse<AdminPesananDetail>> res) {
                        if (isFinishing()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success
                                && res.body().data != null) {
                            data = res.body().data;
                            tampil(data);
                        } else {
                            toast(res.body() != null ? res.body().message : "Gagal memuat detail");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<AdminPesananDetail>> call, Throwable t) {
                        if (isFinishing()) return;
                        toast("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void tampil(AdminPesananDetail p) {
        PesananDetail.Bayar b = p.pembayaran;

        tvKode.setText("#" + p.kode_pesanan);
        StatusUi.pasang(tvBadge, p.status_pesanan);
        boolean lunas = b != null && "terkonfirmasi".equals(b.status_pembayaran);
        if (lunas && !"Ditolak".equals(p.status_pesanan) && !"Dibatalkan".equals(p.status_pesanan)) {
            tvBadge.setText("Lunas");
        }
        tvTanggal.setText(Format.tanggalJam(p.tanggal_pesanan));
        tvNama.setText(p.nama);
        tvKontak.setText((p.email == null ? "-" : p.email)
                + (p.no_telepon == null || p.no_telepon.isEmpty() ? "" : " · " + p.no_telepon));
        tvNamaFile.setText(p.nama_file == null ? "(dokumen)" : p.nama_file);

        rincian(p);

        if (p.catatan != null && !p.catatan.trim().isEmpty()) {
            tvCatatan.setText(p.catatan);
            llCatatan.setVisibility(View.VISIBLE);
        } else {
            llCatatan.setVisibility(View.GONE);
        }

        tvAmbil.setText("Pengambilan di PrintKu Pusat"
                + (p.perkiraan_selesai == null ? ""
                : "\nEstimasi selesai: " + Format.estimasi(p.perkiraan_selesai)));
        tvLihatBukti.setVisibility(
                b == null || b.bukti_pembayaran == null ? View.GONE : View.VISIBLE);

        statusDipilih = null;
        if (berikutnya(p.status_pesanan) != null) {
            llStatus.setVisibility(View.VISIBLE);
            tvPilihStatus.setText(StatusUi.label(p.status_pesanan));
            tvInfoStatus.setText("Diproses".equals(p.status_pesanan)
                    ? "Berikutnya: Siap diambil → Selesai" : "Berikutnya: Selesai");
            btnAksi.setText("Simpan status pesanan");
            tombol(true, false);
        } else {
            llStatus.setVisibility(View.GONE);
            if (perluVerifikasi(p)) {
                btnAksi.setText("Verifikasi pembayaran");
                tombol(true, true);
            } else {
                tombol(false, false);
            }
        }
    }

    private void rincian(AdminPesananDetail p) {
        llItem.removeAllViews();
        String jilid = "Tanpa jilid";
        if (p.detail != null) {
            for (PesananDetail.Item it : p.detail) {
                if (it.ukuran_kertas == null) {
                    jilid = it.nama_layanan;
                    continue;
                }
                Rows.baris(this, llItem, "Kertas", it.ukuran_kertas, true);
                Rows.baris(this, llItem, "Mode cetak", it.jenis_cetak + " · " + it.sisi_cetak, true);
                Rows.baris(this, llItem, "Jumlah",
                        it.jumlah_halaman + " halaman × " + it.jumlah_salinan + " salinan", true);
            }
        }
        Rows.baris(this, llItem, "Penjilidan", jilid, true);
        Rows.baris(this, llItem, "Total", Format.rupiah(p.total_biaya), true);
    }

    private static String berikutnya(String status) {
        if ("Diproses".equals(status)) return "Siap Diambil";
        if ("Siap Diambil".equals(status)) return "Selesai";
        return null;
    }

    private static boolean perluVerifikasi(AdminPesananDetail p) {
        return "Verifikasi".equals(p.status_pesanan) && p.pembayaran != null
                && "menunggu".equals(p.pembayaran.status_pembayaran);
    }

    private void tombol(boolean tampak, boolean aktif) {
        btnAksi.setVisibility(tampak ? View.VISIBLE : View.GONE);
        btnAksi.setEnabled(aktif);
        btnAksi.setAlpha(aktif ? 1f : 0.5f);
    }

    private void pilihStatus() {
        if (data == null) return;
        String lanjut = berikutnya(data.status_pesanan);
        if (lanjut == null) return;
        PopupMenu menu = new PopupMenu(this, tvPilihStatus);
        menu.getMenu().add(0, 0, 0, StatusUi.label(data.status_pesanan));
        menu.getMenu().add(0, 1, 1, lanjut);
        menu.setOnMenuItemClickListener(m -> {
            statusDipilih = m.getItemId() == 1 ? lanjut : null;
            tvPilihStatus.setText(m.getTitle());
            tombol(true, statusDipilih != null);
            return true;
        });
        menu.show();
    }

    private void aksiUtama() {
        if (data == null) return;
        if (perluVerifikasi(data)) {
            Intent i = new Intent(this, AdminVerifikasiActivity.class);
            i.putExtra(EXTRA_ID, idPesanan);
            startActivity(i);
        } else if (statusDipilih != null) {
            String status = statusDipilih;
            new AlertDialog.Builder(this)
                    .setTitle("Ubah status?")
                    .setMessage("Tandai pesanan sebagai \"" + status + "\".")
                    .setPositiveButton("Ya, ubah", (d, w) -> kirimStatus(status))
                    .setNegativeButton("Batal", null)
                    .show();
        }
    }

    private void kirimPesan() {
        if (data == null || data.no_telepon == null || data.no_telepon.isEmpty()) {
            toast("Nomor telepon pelanggan belum ada");
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + data.no_telepon)));
        } catch (ActivityNotFoundException e) {
            toast("Tidak ada aplikasi pesan");
        }
    }

    private void unduhDokumen() {
        if (data == null) return;
        if (data.file_dokumen == null || data.file_dokumen.isEmpty()) {
            toast("Link dokumen belum dikirim oleh server");
            return;
        }
        // Dibuka lewat browser, yang akan mengunduh atau menampilkan filenya
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse(ApiClient.BASE_URL + Uri.encode(data.file_dokumen, "/"))));
        } catch (ActivityNotFoundException e) {
            toast("Tidak ada aplikasi untuk membuka dokumen");
        }
    }

    private void bukaBukti() {
        if (data == null || data.pembayaran == null || data.pembayaran.bukti_pembayaran == null) return;
        String url = ApiClient.BASE_URL + data.pembayaran.bukti_pembayaran;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            toast("Tidak ada aplikasi untuk membuka bukti");
        }
    }

    private void kirimStatus(String status) {
        tombol(true, false);
        Map<String, String> body = new HashMap<>();
        body.put("id_admin", String.valueOf(session.getUserId()));
        body.put("id_pesanan", String.valueOf(idPesanan));
        body.put("status", status);

        ApiClient.get().adminStatus(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (isFinishing()) return;
                if (res.isSuccessful() && res.body() != null) {
                    toast(res.body().message);
                } else {
                    toast("Server error: " + res.code());
                }
                muat();
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (isFinishing()) return;
                tombol(true, true);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
