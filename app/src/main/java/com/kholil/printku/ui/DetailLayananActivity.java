package com.kholil.printku.ui;

import com.kholil.printku.util.Ikon;
import android.widget.ImageView;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.R;
import com.kholil.printku.model.Layanan;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.SessionManager;
import com.kholil.printku.util.OrderDraft;

public class DetailLayananActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_layanan);

        Layanan l = (Layanan) getIntent().getSerializableExtra("layanan");
        if (l == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvNamaDetail)).setText(l.nama_layanan);
        ((TextView) findViewById(R.id.tvDeskripsi)).setText(
                l.deskripsi == null ? "" : l.deskripsi);
        ((TextView) findViewById(R.id.tvHargaDetail)).setText(Format.rupiah(l.harga));
        ((TextView) findViewById(R.id.tvSatuanDetail)).setText(
                l.satuan == null ? "" : "per " + l.satuan);
        ((TextView) findViewById(R.id.tvUkuran)).setText(
                l.ukuran_kertas == null || l.ukuran_kertas.isEmpty() ? "-" : l.ukuran_kertas);
        ((TextView) findViewById(R.id.tvJenis)).setText(
                l.jenis_kertas == null || l.jenis_kertas.isEmpty() ? "-" : l.jenis_kertas);

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        ((ImageView) findViewById(R.id.ivIkonDetail))
                .setImageResource(Ikon.layanan(l.nama_layanan, l.kategori));
        NavBawah.pasang(this, R.id.nav_layanan);

        findViewById(R.id.btnPesan).setOnClickListener(v -> {
            SessionManager session = new SessionManager(this);
            if (!session.isLoggedIn()) {
                startActivity(new Intent(this, LoginActivity.class));
            } else {
                OrderDraft.get().reset();
                startActivity(new Intent(this, UnggahActivity.class));
            }
        });
    }
}