package com.kholil.printku.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.kholil.printku.MainActivity;
import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.SessionManager;
import com.kholil.printku.util.UriRequestBody;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PembayaranActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_pesanan";
    public static final String EXTRA_KODE = "kode";
    public static final String EXTRA_TOTAL = "total";
    public static final String EXTRA_TANGGAL = "tanggal";
    public static final String EXTRA_JAM = "jam";

    private static final long MAKS_BYTES = 5L * 1024 * 1024;
    private static final String NOMOR_REKENING = "1234567890";

    private SessionManager session;
    private int idPesanan;
    private Uri buktiUri;
    private String buktiNama;
    private long buktiUkuran;

    private TextView tvNamaBukti, tvInfoBukti, tvGanti;
    private Button btnKirim;

    private final ActivityResultLauncher<String[]> picker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {
                if (uri != null) prosesBukti(uri);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pembayaran);

        session = new SessionManager(this);
        idPesanan = getIntent().getIntExtra(EXTRA_ID, 0);
        if (idPesanan == 0 || !session.isLoggedIn()) {
            finish();
            return;
        }

        String kode = getIntent().getStringExtra(EXTRA_KODE);
        double total = getIntent().getDoubleExtra(EXTRA_TOTAL, 0);
        String tanggal = getIntent().getStringExtra(EXTRA_TANGGAL);

        tvNamaBukti = findViewById(R.id.tvNamaBukti);
        tvInfoBukti = findViewById(R.id.tvInfoBukti);
        tvGanti = findViewById(R.id.tvGanti);
        btnKirim = findViewById(R.id.btnKirim);

        ((TextView) findViewById(R.id.tvTotal)).setText(Format.rupiah(total));
        ((TextView) findViewById(R.id.tvKode)).setText("Pesanan #" + kode);
        ((TextView) findViewById(R.id.tvBatas)).setText(
                "Bayar sebelum " + batasBayar(tanggal, getIntent().getIntExtra(EXTRA_JAM, 3)));

        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());
        findViewById(R.id.tvSalin).setOnClickListener(v -> salinRekening());
        findViewById(R.id.cardBukti).setOnClickListener(v -> picker.launch(new String[]{
                "image/jpeg", "image/png", "application/pdf"}));
        findViewById(R.id.tvBantuan).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Hubungi PrintKu Pusat")
                        .setMessage("Jl. Mangga Besar No. 06\nBuka 08.00–20.00")
                        .setPositiveButton("Tutup", null)
                        .show());
        btnKirim.setOnClickListener(v -> kirim());
    }

    private String batasBayar(String tanggal, int jam) {
        if (tanggal == null) return "-";
        try {
            SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            in.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
            Date t = in.parse(tanggal);
            if (t == null) return "-";
            Date batas = new Date(t.getTime() + jam * 3600L * 1000);
            SimpleDateFormat out = new SimpleDateFormat("d MMM yyyy, HH.mm", new Locale("id", "ID"));
            out.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
            return out.format(batas);
        } catch (ParseException e) {
            return "-";
        }
    }

    private void salinRekening() {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("rekening", NOMOR_REKENING));
        toast("Nomor rekening disalin");
    }

    private void prosesBukti(Uri uri) {
        String nama = "bukti";
        long ukuran = -1;
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int iNama = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                int iUkuran = c.getColumnIndex(OpenableColumns.SIZE);
                if (iNama >= 0) nama = c.getString(iNama);
                if (iUkuran >= 0 && !c.isNull(iUkuran)) ukuran = c.getLong(iUkuran);
            }
        }

        String mime = getContentResolver().getType(uri);
        boolean ok = "image/jpeg".equals(mime) || "image/png".equals(mime)
                || "application/pdf".equals(mime);
        if (!ok) {
            toast("Format tidak didukung. Gunakan JPG, PNG, atau PDF");
            return;
        }
        if (ukuran > MAKS_BYTES) {
            toast("Ukuran file melebihi 5 MB");
            return;
        }

        buktiUri = uri;
        buktiNama = nama;
        buktiUkuran = ukuran;

        tvNamaBukti.setText(nama);
        tvInfoBukti.setText(ukuranTeks(ukuran) + " · Siap dikirim");
        tvGanti.setText("Ganti");
        btnKirim.setEnabled(true);
        btnKirim.setAlpha(1f);
    }

    private void kirim() {
        if (buktiUri == null) {
            toast("Pilih bukti pembayaran terlebih dahulu");
            return;
        }
        btnKirim.setEnabled(false);
        btnKirim.setText("Mengirim...");

        Map<String, RequestBody> f = new HashMap<>();
        f.put("id_user", teks(String.valueOf(session.getUserId())));
        f.put("id_pesanan", teks(String.valueOf(idPesanan)));

        MultipartBody.Part part = MultipartBody.Part.createFormData(
                "bukti", buktiNama,
                new UriRequestBody(getContentResolver(), buktiUri, buktiUkuran));

        ApiClient.get().uploadBukti(f, part).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (isFinishing()) return;
                if (res.isSuccessful() && res.body() != null) {
                    if (res.body().success) {
                        berhasil();
                    } else {
                        gagal(res.body().message);
                    }
                } else {
                    gagal("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (isFinishing()) return;
                gagal("Tidak bisa terhubung ke server");
            }
        });
    }

    private void berhasil() {
        new AlertDialog.Builder(this)
                .setTitle("Bukti terkirim")
                .setMessage("Admin akan memverifikasi pembayaranmu dalam ±30 menit. "
                        + "Kami kabari saat pesananmu diproses.")
                .setCancelable(false)
                .setPositiveButton("OK", (d, w) -> {
                    Intent i = new Intent(this, MainActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .show();
    }

    private void gagal(String pesan) {
        btnKirim.setEnabled(true);
        btnKirim.setText("Kirim bukti pembayaran");
        toast(pesan);
    }

    private RequestBody teks(String s) {
        return RequestBody.create(MediaType.parse("text/plain; charset=utf-8"), s);
    }

    private String ukuranTeks(long bytes) {
        if (bytes < 0) return "-";
        if (bytes < 1024 * 1024) {
            return String.format(new Locale("id", "ID"), "%.0f KB", bytes / 1024.0);
        }
        return String.format(new Locale("id", "ID"), "%.1f MB", bytes / 1048576.0);
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}