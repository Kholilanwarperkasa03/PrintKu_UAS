package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminPelangganDetail;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.Format;
import com.kholil.printku.util.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminPelangganFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_pelanggan";

    private SessionManager session;
    private int idPelanggan; // 0 = pelanggan baru
    private boolean aktifAwal = true;
    private String namaPelanggan = "";

    private EditText etNama, etEmail, etTelepon, etPassword;
    private SwitchCompat swAktif;
    private TextView tvNamaHeader, tvSub, tvStat, tvTerakhirJudul, tvTerakhirInfo, tvRiwayat, tvCatatan;
    private View llHeader, llPassword, llTerakhir;
    private Button btnSimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_pelanggan_form);

        session = new SessionManager(this);
        if (!session.isLoggedIn() || !"admin".equals(session.getRole())) {
            finish();
            return;
        }
        idPelanggan = getIntent().getIntExtra(EXTRA_ID, 0);

        etNama = findViewById(R.id.etNama);
        etEmail = findViewById(R.id.etEmail);
        etTelepon = findViewById(R.id.etTelepon);
        etPassword = findViewById(R.id.etPassword);
        swAktif = findViewById(R.id.swAktif);
        tvNamaHeader = findViewById(R.id.tvNamaHeader);
        tvSub = findViewById(R.id.tvSub);
        tvStat = findViewById(R.id.tvStat);
        tvTerakhirJudul = findViewById(R.id.tvTerakhirJudul);
        tvTerakhirInfo = findViewById(R.id.tvTerakhirInfo);
        tvRiwayat = findViewById(R.id.tvRiwayat);
        tvCatatan = findViewById(R.id.tvCatatan);
        llHeader = findViewById(R.id.llHeader);
        llPassword = findViewById(R.id.llPassword);
        llTerakhir = findViewById(R.id.llTerakhir);
        btnSimpan = findViewById(R.id.btnSimpan);

        TextView tvKembali = findViewById(R.id.tvKembali);
        tvKembali.setOnClickListener(v -> finish());

        if (idPelanggan == 0) {
            tvKembali.setText("Tambah pelanggan");
            llHeader.setVisibility(View.GONE);
            llTerakhir.setVisibility(View.GONE);
            llPassword.setVisibility(View.VISIBLE);
            btnSimpan.setText("Tambah pelanggan");
        } else {
            btnSimpan.setEnabled(false); // aktif setelah data selesai dimuat
            muat();
        }

        btnSimpan.setOnClickListener(v -> simpan());
    }

    private void muat() {
        ApiClient.get().adminPelangganDetail(session.getUserId(), idPelanggan)
                .enqueue(new Callback<ApiResponse<AdminPelangganDetail>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<AdminPelangganDetail>> call,
                                           Response<ApiResponse<AdminPelangganDetail>> res) {
                        if (isFinishing()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success
                                && res.body().data != null) {
                            tampil(res.body().data);
                        } else {
                            toast(res.body() != null ? res.body().message : "Gagal memuat pelanggan");
                            finish();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<AdminPelangganDetail>> call, Throwable t) {
                        if (isFinishing()) return;
                        toast("Tidak bisa terhubung ke server");
                        finish();
                    }
                });
    }

    private void tampil(AdminPelangganDetail d) {
        namaPelanggan = d.nama;
        tvNamaHeader.setText(d.nama);
        tvSub.setText("Customer · Bergabung " + Format.tanggal(d.created_at));
        tvStat.setText(d.jumlah_pesanan + " pesanan · Total belanja " + Format.rupiah(d.total_belanja));

        etNama.setText(d.nama);
        etEmail.setText(d.email);
        etTelepon.setText(d.no_telepon == null ? "" : d.no_telepon);
        aktifAwal = "aktif".equals(d.status_akun);
        swAktif.setChecked(aktifAwal);

        if (d.pesanan_terakhir != null) {
            AdminPelangganDetail.Terakhir t = d.pesanan_terakhir;
            tvTerakhirJudul.setText("#" + t.kode_pesanan + " · "
                    + (t.nama_file == null ? "(dokumen)" : t.nama_file));
            tvTerakhirInfo.setText(Format.tanggal(t.tanggal_pesanan) + " · "
                    + Format.rupiah(t.total_biaya) + " · " + t.status_pesanan);
            tvRiwayat.setVisibility(View.VISIBLE);
            tvRiwayat.setOnClickListener(v -> {
                Intent i = new Intent(this, AdminRiwayatActivity.class);
                i.putExtra(AdminRiwayatActivity.EXTRA_ID, idPelanggan);
                i.putExtra(AdminRiwayatActivity.EXTRA_NAMA, namaPelanggan);
                startActivity(i);
            });
        } else {
            tvTerakhirJudul.setText("Belum ada pesanan");
            tvTerakhirInfo.setVisibility(View.GONE);
            tvRiwayat.setVisibility(View.GONE);
        }

        btnSimpan.setEnabled(true);
    }

    private void simpan() {
        String nama = etNama.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String telepon = etTelepon.getText().toString().trim();
        String pass = etPassword.getText().toString();

        if (nama.isEmpty()) {
            toast("Nama wajib diisi");
            etNama.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            toast("Format email tidak valid");
            etEmail.requestFocus();
            return;
        }
        if (idPelanggan == 0
                && (pass.length() < 8 || !pass.matches(".*[A-Za-z].*") || !pass.matches(".*\\d.*"))) {
            toast("Kata sandi minimal 8 karakter, termasuk huruf dan angka");
            etPassword.requestFocus();
            return;
        }

        // Menonaktifkan akun yang tadinya aktif: minta konfirmasi dulu
        if (idPelanggan != 0 && aktifAwal && !swAktif.isChecked()) {
            new AlertDialog.Builder(this)
                    .setTitle("Nonaktifkan akun?")
                    .setMessage("Pelanggan tidak bisa masuk atau membuat pesanan baru. "
                            + "Riwayat pesanan tetap tersimpan.")
                    .setPositiveButton("Nonaktifkan", (d, w) -> kirim(nama, email, telepon, pass))
                    .setNegativeButton("Batal", null)
                    .show();
            return;
        }
        kirim(nama, email, telepon, pass);
    }

    private void kirim(String nama, String email, String telepon, String pass) {
        btnSimpan.setEnabled(false);

        Map<String, String> body = new HashMap<>();
        body.put("id_admin", String.valueOf(session.getUserId()));
        body.put("id_pelanggan", String.valueOf(idPelanggan));
        body.put("nama", nama);
        body.put("email", email);
        body.put("no_telepon", telepon);
        body.put("status", swAktif.isChecked() ? "aktif" : "nonaktif");
        if (idPelanggan == 0) body.put("password", pass);

        ApiClient.get().adminPelangganSimpan(body).enqueue(new Callback<ApiResponse<Object>>() {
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

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}