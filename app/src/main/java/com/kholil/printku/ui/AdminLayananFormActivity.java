package com.kholil.printku.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminLayanan;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminLayananFormActivity extends AppCompatActivity {

    public static final String EXTRA_LAYANAN = "layanan";

    private static final String[] KATEGORI = {"Cetak dokumen", "Fotokopi", "Penjilidan"};
    private static final String[] UKURAN = {"-", "A4", "F4", "A3"};
    private static final String[] JENIS = {"-", "HVS 80 gsm", "HVS 70 gsm", "Sampul bening"};
    private static final String[] SATUAN = {"halaman", "lembar", "dokumen"};

    private SessionManager session;
    private AdminLayanan lama; // null = layanan baru

    private EditText etNama, etHarga, etDeskripsi;
    private Spinner spKategori, spUkuran, spJenis, spSatuan;
    private SwitchCompat swAktif;
    private TextView tvLabelHarga;
    private Button btnSimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_layanan_form);

        session = new SessionManager(this);
        if (!session.isLoggedIn() || !"admin".equals(session.getRole())) {
            finish();
            return;
        }
        lama = (AdminLayanan) getIntent().getSerializableExtra(EXTRA_LAYANAN);

        etNama = findViewById(R.id.etNama);
        etHarga = findViewById(R.id.etHarga);
        etDeskripsi = findViewById(R.id.etDeskripsi);
        spKategori = findViewById(R.id.spKategori);
        spUkuran = findViewById(R.id.spUkuran);
        spJenis = findViewById(R.id.spJenis);
        spSatuan = findViewById(R.id.spSatuan);
        swAktif = findViewById(R.id.swAktif);
        tvLabelHarga = findViewById(R.id.tvLabelHarga);
        btnSimpan = findViewById(R.id.btnSimpan);

        siapkan(spKategori, KATEGORI, lama == null ? null : lama.kategori);
        siapkan(spUkuran, UKURAN, lama == null ? null : lama.ukuran_kertas);
        siapkan(spJenis, JENIS, lama == null ? null : lama.jenis_kertas);
        siapkan(spSatuan, SATUAN, lama == null ? null : lama.satuan);

        spSatuan.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                tvLabelHarga.setText("Harga per " + p.getItemAtPosition(pos) + " (Rp)");
            }

            @Override
            public void onNothingSelected(AdapterView<?> p) { }
        });

        TextView tvKembali = findViewById(R.id.tvKembali);
        tvKembali.setOnClickListener(v -> finish());

        if (lama != null) {
            tvKembali.setText("Edit layanan");
            etNama.setText(lama.nama_layanan);
            etHarga.setText(String.valueOf((long) lama.harga));
            etDeskripsi.setText(lama.deskripsi == null ? "" : lama.deskripsi);
            swAktif.setChecked("aktif".equals(lama.status));

            View hapus = findViewById(R.id.tvHapus);
            hapus.setVisibility(View.VISIBLE);
            hapus.setOnClickListener(v -> konfirmasiHapus());
            btnSimpan.setText("Simpan perubahan");
        } else {
            tvKembali.setText("Tambah layanan");
            btnSimpan.setText("Tambah layanan");
        }

        btnSimpan.setOnClickListener(v -> simpan());
    }

    private void siapkan(Spinner sp, String[] opsi, String nilai) {
        List<String> daftar = new ArrayList<>(Arrays.asList(opsi));
        if (nilai != null && !nilai.isEmpty() && !daftar.contains(nilai)) {
            daftar.add(nilai); // nilai lama yang tidak ada di daftar tetap bisa dipilih
        }
        ArrayAdapter<String> a = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, daftar);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(a);
        if (nilai != null && !nilai.isEmpty()) sp.setSelection(daftar.indexOf(nilai));
    }

    private String nilai(Spinner sp) {
        Object o = sp.getSelectedItem();
        String s = o == null ? "" : o.toString();
        return "-".equals(s) ? "" : s;
    }

    private void simpan() {
        String nama = etNama.getText().toString().trim();
        String hargaTeks = etHarga.getText().toString().trim();

        if (nama.isEmpty()) {
            toast("Nama layanan wajib diisi");
            etNama.requestFocus();
            return;
        }
        long harga;
        try {
            harga = Long.parseLong(hargaTeks);
        } catch (NumberFormatException e) {
            harga = 0;
        }
        if (harga < 1) {
            toast("Isi harga dengan angka lebih dari 0");
            etHarga.requestFocus();
            return;
        }

        btnSimpan.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("id_admin", String.valueOf(session.getUserId()));
        body.put("id_layanan", String.valueOf(lama == null ? 0 : lama.id_layanan));
        body.put("nama_layanan", nama);
        body.put("kategori", nilai(spKategori));
        body.put("ukuran_kertas", nilai(spUkuran));
        body.put("jenis_kertas", nilai(spJenis));
        body.put("satuan", nilai(spSatuan));
        body.put("harga", String.valueOf(harga));
        body.put("deskripsi", etDeskripsi.getText().toString().trim());
        body.put("status", swAktif.isChecked() ? "aktif" : "nonaktif");

        ApiClient.get().adminLayananSimpan(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (isFinishing()) return;
                btnSimpan.setEnabled(true);
                if (res.isSuccessful() && res.body() != null) {
                    toast(res.body().message);
                    if (res.body().success) finish();
                } else {
                    toast("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (isFinishing()) return;
                btnSimpan.setEnabled(true);
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void konfirmasiHapus() {
        new AlertDialog.Builder(this)
                .setTitle("Hapus layanan?")
                .setMessage("\"" + lama.nama_layanan + "\" akan dihapus permanen. "
                        + "Layanan yang sudah pernah dipesan tidak bisa dihapus, nonaktifkan saja.")
                .setPositiveButton("Hapus", (d, w) -> hapus())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void hapus() {
        Map<String, String> body = new HashMap<>();
        body.put("id_admin", String.valueOf(session.getUserId()));
        body.put("id_layanan", String.valueOf(lama.id_layanan));

        ApiClient.get().adminLayananHapus(body).enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> res) {
                if (isFinishing()) return;
                if (res.isSuccessful() && res.body() != null) {
                    toast(res.body().message);
                    if (res.body().success) finish();
                } else {
                    toast("Server error: " + res.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                if (isFinishing()) return;
                toast("Tidak bisa terhubung ke server");
            }
        });
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}