package com.kholil.printku.ui;

import android.database.Cursor;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.R;
import com.kholil.printku.util.OrderDraft;

import java.util.Locale;

public class UnggahActivity extends AppCompatActivity {

    private static final long MAKS_BYTES = 20L * 1024 * 1024;

    private View areaPilih, cardFile, layoutHalaman, tvLabelTerunggah;
    private TextView tvNamaFile, tvInfoFile;
    private EditText etHalaman;
    private Button btnLanjut;
    private boolean isPdf;

    private final ActivityResultLauncher<String[]> picker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) prosesFile(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unggah);

        areaPilih = findViewById(R.id.areaPilih);
        cardFile = findViewById(R.id.cardFile);
        layoutHalaman = findViewById(R.id.layoutHalaman);
        tvLabelTerunggah = findViewById(R.id.tvLabelTerunggah);
        tvNamaFile = findViewById(R.id.tvNamaFile);
        tvInfoFile = findViewById(R.id.tvInfoFile);
        etHalaman = findViewById(R.id.etHalaman);
        btnLanjut = findViewById(R.id.btnLanjut);

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        findViewById(R.id.btnJelajah).setOnClickListener(v -> picker.launch(new String[]{
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        }));
        findViewById(R.id.tvHapus).setOnClickListener(v -> hapusFile());
        btnLanjut.setOnClickListener(v -> lanjut());

        // Kalau pengguna kembali dari layar berikutnya, tampilkan file yang sudah dipilih
        OrderDraft d = OrderDraft.get();
        if (d.adaFile()) {
            isPdf = d.namaFile != null && d.namaFile.toLowerCase().endsWith(".pdf");
            if (!isPdf) etHalaman.setText(String.valueOf(d.halaman));
            tampilkanFile();
        }
    }

    private void prosesFile(Uri uri) {
        String nama = "dokumen";
        long ukuran = -1;

        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int iNama = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int iUkuran = c.getColumnIndex(OpenableColumns.SIZE);
                if (iNama >= 0) nama = c.getString(iNama);
                if (iUkuran >= 0 && !c.isNull(iUkuran)) ukuran = c.getLong(iUkuran);
            }
        }

        String lower = nama.toLowerCase();
        boolean pdf = lower.endsWith(".pdf");
        boolean word = lower.endsWith(".doc") || lower.endsWith(".docx");
        if (!pdf && !word) {
            toast("Format tidak didukung. Gunakan PDF, DOC, atau DOCX");
            return;
        }
        if (ukuran > MAKS_BYTES) {
            toast("Ukuran file melebihi 20 MB");
            return;
        }

        int halaman = 0;
        if (pdf) {
            halaman = hitungHalamanPdf(uri);
            if (halaman <= 0) {
                toast("PDF tidak bisa dibaca. Pastikan file tidak rusak atau terkunci");
                return;
            }
        }

        OrderDraft d = OrderDraft.get();
        d.uri = uri;
        d.namaFile = nama;
        d.ukuranBytes = ukuran;
        d.halaman = halaman;
        isPdf = pdf;
        etHalaman.setText("");
        tampilkanFile();
    }

    private int hitungHalamanPdf(Uri uri) {
        ParcelFileDescriptor pfd = null;
        PdfRenderer renderer = null;
        try {
            pfd = getContentResolver().openFileDescriptor(uri, "r");
            if (pfd == null) return 0;
            renderer = new PdfRenderer(pfd);
            return renderer.getPageCount();
        } catch (Exception e) {
            return 0;
        } finally {
            try {
                if (renderer != null) renderer.close();
            } catch (Exception ignored) { }
            try {
                if (pfd != null) pfd.close();
            } catch (Exception ignored) { }
        }
    }

    private void tampilkanFile() {
        OrderDraft d = OrderDraft.get();

        areaPilih.setVisibility(View.GONE);
        tvLabelTerunggah.setVisibility(View.VISIBLE);
        cardFile.setVisibility(View.VISIBLE);
        layoutHalaman.setVisibility(isPdf ? View.GONE : View.VISIBLE);

        tvNamaFile.setText(d.namaFile);
        String info = ukuranTeks(d.ukuranBytes);
        if (isPdf) info += " · " + d.halaman + " halaman";
        tvInfoFile.setText(info);

        btnLanjut.setEnabled(true);
        btnLanjut.setAlpha(1f);
    }

    private void hapusFile() {
        OrderDraft.get().reset();
        etHalaman.setText("");
        areaPilih.setVisibility(View.VISIBLE);
        tvLabelTerunggah.setVisibility(View.GONE);
        cardFile.setVisibility(View.GONE);
        layoutHalaman.setVisibility(View.GONE);
        btnLanjut.setEnabled(false);
        btnLanjut.setAlpha(0.5f);
    }

    private void lanjut() {
        OrderDraft d = OrderDraft.get();
        if (!d.adaFile()) {
            toast("Pilih dokumen terlebih dahulu");
            return;
        }
        if (!isPdf) {
            int h;
            try {
                h = Integer.parseInt(etHalaman.getText().toString().trim());
            } catch (NumberFormatException e) {
                h = 0;
            }
            if (h < 1 || h > 1000) {
                toast("Isi jumlah halaman dokumen (1 sampai 1000)");
                return;
            }
            d.halaman = h;
        }
        startActivity(new Intent(this, SpesifikasiActivity.class));
    }

    private String ukuranTeks(long bytes) {
        if (bytes < 0) return "-";
        if (bytes < 1024 * 1024) {
            return String.format(new Locale("id", "ID"), "%.0f KB", bytes / 1024.0);
        }
        return String.format(new Locale("id", "ID"), "%.1f MB", bytes / 1048576.0);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }
}