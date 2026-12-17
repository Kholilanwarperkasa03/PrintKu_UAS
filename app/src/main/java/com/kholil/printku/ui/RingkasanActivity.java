package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.MainActivity;
import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.PesananBaru;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.OrderDraft;
import com.kholil.printku.util.SessionManager;
import com.kholil.printku.util.UriRequestBody;

import java.util.HashMap;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RingkasanActivity extends AppCompatActivity {

    private final OrderDraft d = OrderDraft.get();
    private SessionManager session;
    private Button btnBuat;
    private EditText etCatatan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ringkasan);

        session = new SessionManager(this);
        if (!d.adaFile() || d.layananCetak == null || !session.isLoggedIn()) {
            finish();
            return;
        }

        btnBuat = findViewById(R.id.btnBuat);
        etCatatan = findViewById(R.id.etCatatan);
        etCatatan.setText(d.catatan);

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tvNamaFile)).setText(d.namaFile);

        LinearLayout llSpek = findViewById(R.id.llSpek);
        LinearLayout llBiaya = findViewById(R.id.llBiaya);

        String jenisKertas = d.layananCetak.jenis_kertas == null ? "" : " · " + d.layananCetak.jenis_kertas;
        baris(llSpek, "Jumlah cetak", d.halaman + " halaman × " + d.salinan + " salinan");
        baris(llSpek, "Kertas", d.ukuranKertas + jenisKertas);
        baris(llSpek, "Warna & sisi",
                (d.warna ? "Warna" : "Hitam putih") + " · " + (d.bolakBalik ? "Bolak-balik" : "Satu sisi"));
        baris(llSpek, "Penjilidan",
                (d.jilid && d.layananJilid != null) ? "Spiral + sampul bening" : "Tanpa jilid");

        baris(llBiaya, "Cetak · " + (d.halaman * d.salinan) + " × " + Format.rupiah(d.layananCetak.harga),
                Format.rupiah(d.biayaCetak()));
        if (d.jilid && d.layananJilid != null) {
            baris(llBiaya, "Jilid spiral · " + d.salinan + " dokumen", Format.rupiah(d.biayaJilid()));
        }
        baris(llBiaya, "Biaya layanan", "Rp0");

        ((TextView) findViewById(R.id.tvTotal)).setText(Format.rupiah(d.total()));
        btnBuat.setText("Buat pesanan · " + Format.rupiah(d.total()));
        btnBuat.setOnClickListener(v -> buat());
    }

    private void buat() {
        d.catatan = etCatatan.getText().toString().trim();
        btnBuat.setEnabled(false);
        btnBuat.setText("Memproses...");

        Map<String, RequestBody> f = new HashMap<>();
        f.put("id_user", teks(String.valueOf(session.getUserId())));
        f.put("id_layanan_cetak", teks(String.valueOf(d.layananCetak.id_layanan)));
        f.put("id_layanan_jilid", teks(String.valueOf(
                (d.jilid && d.layananJilid != null) ? d.layananJilid.id_layanan : 0)));
        f.put("ukuran_kertas", teks(d.ukuranKertas));
        f.put("jenis_cetak", teks(d.warna ? "Warna" : "Hitam putih"));
        f.put("sisi_cetak", teks(d.bolakBalik ? "Bolak-balik" : "Satu sisi"));
        f.put("jumlah_halaman", teks(String.valueOf(d.halaman)));
        f.put("jumlah_salinan", teks(String.valueOf(d.salinan)));
        f.put("catatan", teks(d.catatan));

        MultipartBody.Part file = MultipartBody.Part.createFormData(
                "dokumen", d.namaFile,
                new UriRequestBody(getContentResolver(), d.uri, d.ukuranBytes));

        ApiClient.get().buatPesanan(f, file).enqueue(new Callback<ApiResponse<PesananBaru>>() {
            @Override
            public void onResponse(Call<ApiResponse<PesananBaru>> call,
                                   Response<ApiResponse<PesananBaru>> res) {
                if (isFinishing()) return;
                if (res.isSuccessful() && res.body() != null) {
                    if (res.body().success && res.body().data != null) {
                        berhasil(res.body().data);
                    } else {
                        gagal(res.body().message);
                    }
                } else {
                    gagal("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PesananBaru>> call, Throwable t) {
                if (isFinishing()) return;
                gagal("Tidak bisa terhubung ke server");
            }
        });
    }

    private void berhasil(PesananBaru p) {
        d.reset();

        // Tumpukan layar: Beranda → Pembayaran (tombol Kembali dari Pembayaran ke Beranda)
        Intent main = new Intent(this, MainActivity.class);
        main.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        Intent bayar = new Intent(this, PembayaranActivity.class);
        bayar.putExtra(PembayaranActivity.EXTRA_ID, p.id_pesanan);
        bayar.putExtra(PembayaranActivity.EXTRA_KODE, p.kode_pesanan);
        bayar.putExtra(PembayaranActivity.EXTRA_TOTAL, p.total_biaya);
        bayar.putExtra(PembayaranActivity.EXTRA_TANGGAL, p.tanggal_pesanan);

        startActivities(new Intent[]{main, bayar});
    }

    private void gagal(String pesan) {
        btnBuat.setEnabled(true);
        btnBuat.setText("Buat pesanan · " + Format.rupiah(d.total()));
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show();
    }

    private RequestBody teks(String s) {
        return RequestBody.create(MediaType.parse("text/plain; charset=utf-8"), s);
    }

    private void baris(LinearLayout parent, String label, String nilai) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        row.setLayoutParams(lp);

        TextView tvLabel = new TextView(this);
        tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvLabel.setText(label);
        tvLabel.setTextColor(0xFF6B7F7C);

        TextView tvNilai = new TextView(this);
        tvNilai.setText(nilai);
        tvNilai.setTextColor(getColor(R.color.hijau_tua));
        tvNilai.setTypeface(tvNilai.getTypeface(), android.graphics.Typeface.BOLD);
        tvNilai.setGravity(Gravity.END);

        row.addView(tvLabel);
        row.addView(tvNilai);
        parent.addView(row);
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}