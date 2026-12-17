package com.kholil.printku.ui;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminPesananDetail;
import com.kholil.printku.model.AdminPesananItem;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.Rows;
import com.kholil.printku.util.SessionManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminVerifikasiActivity extends AppCompatActivity {

    private SessionManager session;
    private int idPesanan;
    private AdminPesananDetail data;

    private EditText etAlasan;
    private Button btnTolak, btnSetuju;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_verifikasi);

        session = new SessionManager(this);
        idPesanan = getIntent().getIntExtra(AdminDetailActivity.EXTRA_ID, 0);
        if (idPesanan == 0 || !session.isLoggedIn() || !"admin".equals(session.getRole())) {
            finish();
            return;
        }

        etAlasan = findViewById(R.id.etAlasan);
        btnTolak = findViewById(R.id.btnTolak);
        btnSetuju = findViewById(R.id.btnSetuju);
        kunciTombol(true); // dibuka setelah data tampil

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        findViewById(R.id.tvBukaBukti).setOnClickListener(v -> bukaBukti());

        btnSetuju.setOnClickListener(v -> konfirmasi(
                "Setujui pembayaran?",
                "Pesanan akan berubah menjadi Diproses. Pastikan dana sudah masuk di mutasi bank.",
                "Setujui",
                () -> kirim("setuju", "")));

        btnTolak.setOnClickListener(v -> {
            String alasan = etAlasan.getText().toString().trim();
            if (alasan.isEmpty()) {
                toast("Isi alasan penolakan terlebih dahulu");
                etAlasan.requestFocus();
                return;
            }
            konfirmasi("Tolak pembayaran?",
                    "Pelanggan akan diminta mengunggah ulang bukti.\nAlasan: " + alasan,
                    "Tolak",
                    () -> kirim("tolak", alasan));
        });

        muat();
        muatAntrean();
    }

    private void muat() {
        ApiClient.get().adminDetail(session.getUserId(), idPesanan)
                .enqueue(new Callback<ApiResponse<AdminPesananDetail>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AdminPesananDetail>> call,
                                           Response<ApiResponse<AdminPesananDetail>> res) {
                        if (isFinishing()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success
                                && res.body().data != null && res.body().data.pembayaran != null) {
                            data = res.body().data;
                            tampil(data);
                        } else {
                            toast("Gagal memuat pembayaran");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<AdminPesananDetail>> call, Throwable t) {
                        if (isFinishing()) return;
                        toast("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void muatAntrean() {
        ApiClient.get().adminPesanan(session.getUserId())
                .enqueue(new Callback<ApiResponse<List<AdminPesananItem>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<AdminPesananItem>>> call,
                                           Response<ApiResponse<List<AdminPesananItem>>> res) {
                        if (isFinishing() || !res.isSuccessful() || res.body() == null
                                || res.body().data == null) return;
                        int jumlah = 0, posisi = 0;
                        for (AdminPesananItem p : res.body().data) {
                            if (!"Verifikasi".equals(p.status_pesanan)) continue;
                            jumlah++;
                            if (p.id_pesanan == idPesanan) posisi = jumlah;
                        }
                        if (posisi > 0) {
                            ((TextView) findViewById(R.id.tvAntrean)).setText(
                                    "Antrean " + posisi + " dari " + jumlah + " pembayaran");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<AdminPesananItem>>> call, Throwable t) {
                        // nomor antrean hanya pelengkap
                    }
                });
    }

    private void tampil(AdminPesananDetail p) {
        ((TextView) findViewById(R.id.tvKode)).setText("#" + p.kode_pesanan);
        ((TextView) findViewById(R.id.tvSub)).setText(
                p.nama + " · " + Format.tanggalJam(p.tanggal_pesanan));
        ((TextView) findViewById(R.id.tvJumlah)).setText(Format.rupiah(p.pembayaran.jumlah_bayar));
        ((TextView) findViewById(R.id.tvWaktu)).setText(
                Format.tanggalJam(p.pembayaran.tanggal_pembayaran));

        LinearLayout ll = findViewById(R.id.llItem);
        ll.removeAllViews();
        Rows.baris(this, ll, "Total pesanan", Format.rupiah(p.total_biaya), true);
        Rows.baris(this, ll, "Nominal tercatat", Format.rupiah(p.pembayaran.jumlah_bayar)
                + (Math.round(p.pembayaran.jumlah_bayar) == Math.round(p.total_biaya) ? " ✓" : " ✕"), true);
        Rows.baris(this, ll, "Rekening tujuan", "BCA · 123 456 7890", true);

        boolean menunggu = "menunggu".equals(p.pembayaran.status_pembayaran);
        kunciTombol(!menunggu);
        findViewById(R.id.tvBukaBukti).setVisibility(
                p.pembayaran.bukti_pembayaran == null ? View.GONE : View.VISIBLE);
        if (p.pembayaran.bukti_pembayaran != null) {
            muatGambar(ApiClient.BASE_URL + p.pembayaran.bukti_pembayaran);
        }
    }

    /** Tampilkan pratinjau bila bukti berupa gambar (PDF cukup dibuka lewat tautan). */
    private void muatGambar(String url) {
        new Thread(() -> {
            try (okhttp3.Response res = new OkHttpClient()
                    .newCall(new Request.Builder().url(url).build()).execute()) {
                ResponseBody body = res.body();
                if (!res.isSuccessful() || body == null) return;
                byte[] isi = body.bytes();
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(isi, 0, isi.length, o);
                o.inSampleSize = 1;
                while (Math.max(o.outWidth, o.outHeight) / o.inSampleSize > 1600) o.inSampleSize *= 2;
                o.inJustDecodeBounds = false;
                Bitmap gambar = BitmapFactory.decodeByteArray(isi, 0, isi.length, o);
                if (gambar == null) return;
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    ImageView iv = findViewById(R.id.ivBukti);
                    iv.setImageBitmap(gambar);
                    iv.setVisibility(View.VISIBLE);
                });
            } catch (IOException | IllegalArgumentException e) {
                // pratinjau gagal: tautan "Buka file bukti" tetap tersedia
            }
        }).start();
    }

    private void bukaBukti() {
        if (data == null || data.pembayaran.bukti_pembayaran == null) return;
        String url = ApiClient.BASE_URL + data.pembayaran.bukti_pembayaran;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            toast("Tidak ada aplikasi untuk membuka bukti");
        }
    }

    private void kirim(String aksi, String alasan) {
        kunciTombol(true);
        Map<String, String> body = new HashMap<>();
        body.put("id_admin", String.valueOf(session.getUserId()));
        body.put("id_pesanan", String.valueOf(idPesanan));
        body.put("aksi", aksi);
        body.put("alasan", alasan);

        ApiClient.get().adminVerifikasi(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (isFinishing()) return;
                if (res.isSuccessful() && res.body() != null) {
                    toast(res.body().message);
                    if (res.body().success) {
                        finish();
                        return;
                    }
                } else {
                    toast("Server error: " + res.code());
                }
                kunciTombol(false);
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (isFinishing()) return;
                kunciTombol(false);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void kunciTombol(boolean kunci) {
        btnSetuju.setEnabled(!kunci);
        btnTolak.setEnabled(!kunci);
        btnSetuju.setAlpha(kunci ? 0.5f : 1f);
        btnTolak.setAlpha(kunci ? 0.5f : 1f);
    }

    private void konfirmasi(String judul, String pesan, String tombol, Runnable aksi) {
        new AlertDialog.Builder(this)
                .setTitle(judul)
                .setMessage(pesan)
                .setPositiveButton(tombol, (d, w) -> aksi.run())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
