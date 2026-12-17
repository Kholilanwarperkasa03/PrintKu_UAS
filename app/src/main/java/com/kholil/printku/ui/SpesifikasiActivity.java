package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.model.Layanan;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.OrderDraft;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpesifikasiActivity extends AppCompatActivity {

    private final OrderDraft d = OrderDraft.get();

    private TextView chipA4, chipF4, chipA3, chipBW, chipWarna, chipSatu, chipBolak,
            chipTanpa, chipSpiral, tvSalinan, tvEstimasi, tvRincian;
    private Button btnLihat;

    private Layanan layBW, layWarna, layJilid;
    private boolean siap = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_spesifikasi);

        if (!d.adaFile()) {
            finish();
            return;
        }

        chipA4 = findViewById(R.id.chipA4);
        chipF4 = findViewById(R.id.chipF4);
        chipA3 = findViewById(R.id.chipA3);
        chipBW = findViewById(R.id.chipBW);
        chipWarna = findViewById(R.id.chipWarna);
        chipSatu = findViewById(R.id.chipSatu);
        chipBolak = findViewById(R.id.chipBolak);
        chipTanpa = findViewById(R.id.chipTanpa);
        chipSpiral = findViewById(R.id.chipSpiral);
        tvSalinan = findViewById(R.id.tvSalinan);
        tvEstimasi = findViewById(R.id.tvEstimasi);
        tvRincian = findViewById(R.id.tvRincian);
        btnLihat = findViewById(R.id.btnLihat);

        ((TextView) findViewById(R.id.tvNamaFile)).setText(d.namaFile);
        ((TextView) findViewById(R.id.tvInfoFile)).setText(
                d.halaman + " halaman · Dokumen siap dicetak");

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());

        chipA4.setOnClickListener(v -> { d.ukuranKertas = "A4"; hitung(); });
        chipF4.setOnClickListener(v -> { d.ukuranKertas = "F4"; hitung(); });
        chipA3.setOnClickListener(v -> { d.ukuranKertas = "A3"; hitung(); });

        chipBW.setOnClickListener(v -> { d.warna = false; hitung(); });
        chipWarna.setOnClickListener(v -> { d.warna = true; hitung(); });

        chipSatu.setOnClickListener(v -> { d.bolakBalik = false; hitung(); });
        chipBolak.setOnClickListener(v -> { d.bolakBalik = true; hitung(); });

        chipTanpa.setOnClickListener(v -> { d.jilid = false; hitung(); });
        chipSpiral.setOnClickListener(v -> { d.jilid = true; hitung(); });

        findViewById(R.id.btnMin).setOnClickListener(v -> {
            if (d.salinan > 1) d.salinan--;
            hitung();
        });
        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            if (d.salinan < 99) d.salinan++;
            hitung();
        });

        btnLihat.setOnClickListener(v ->
                startActivity(new Intent(this, RingkasanActivity.class)));

        hitung();
        muatLayanan();
    }

    private void muatLayanan() {
        ApiClient.get().getLayanan().enqueue(new Callback<ApiResponse<List<Layanan>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Layanan>>> call,
                                   Response<ApiResponse<List<Layanan>>> res) {
                if (isFinishing()) return;
                if (!(res.isSuccessful() && res.body() != null && res.body().success)) {
                    gagalMuat("Gagal memuat harga layanan");
                    return;
                }

                for (Layanan l : res.body().data) {
                    String nama = l.nama_layanan.toLowerCase();
                    String kat = l.kategori == null ? "" : l.kategori.toLowerCase();

                    if (kat.contains("jilid") || nama.contains("jilid")) {
                        if (layJilid == null) layJilid = l;
                    } else if (kat.contains("cetak") || nama.contains("print")) {
                        if (nama.contains("warna")) {
                            if (layWarna == null) layWarna = l;
                        } else if (nama.contains("hitam")) {
                            if (layBW == null) layBW = l;
                        }
                    }
                }

                if (layBW == null || layWarna == null) {
                    gagalMuat("Layanan cetak belum tersedia");
                    return;
                }

                if (layJilid != null) {
                    chipSpiral.setText("Spiral · " + Format.rupiah(layJilid.harga));
                } else {
                    chipSpiral.setEnabled(false);
                    chipSpiral.setAlpha(0.4f);
                    d.jilid = false;
                }

                siap = true;
                btnLihat.setEnabled(true);
                btnLihat.setAlpha(1f);
                hitung();
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Layanan>>> call, Throwable t) {
                if (isFinishing()) return;
                gagalMuat("Tidak bisa terhubung ke server");
            }
        });
    }

    private void gagalMuat(String pesan) {
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show();
        tvEstimasi.setText("-");
    }

    private void hitung() {
        pilih(chipA4, "A4".equals(d.ukuranKertas));
        pilih(chipF4, "F4".equals(d.ukuranKertas));
        pilih(chipA3, "A3".equals(d.ukuranKertas));
        pilih(chipBW, !d.warna);
        pilih(chipWarna, d.warna);
        pilih(chipSatu, !d.bolakBalik);
        pilih(chipBolak, d.bolakBalik);
        pilih(chipTanpa, !d.jilid);
        pilih(chipSpiral, d.jilid);
        tvSalinan.setText(String.valueOf(d.salinan));

        d.layananCetak = d.warna ? layWarna : layBW;
        d.layananJilid = layJilid;

        tvRincian.setText(d.halaman + " halaman × " + d.salinan + " salinan");
        tvEstimasi.setText(siap ? Format.rupiah(d.total()) : "...");
    }

    /** Tandai chip terpilih dengan centang di depan teksnya. */
    private void pilih(TextView chip, boolean terpilih) {
        chip.setSelected(terpilih);
        String teks = chip.getText().toString().replace("✓ ", "");
        chip.setText(terpilih ? "✓ " + teks : teks);
    }
}
