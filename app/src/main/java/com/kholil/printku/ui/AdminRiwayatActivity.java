package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.kholil.printku.R;
import com.kholil.printku.api.ApiClient;
import com.kholil.printku.model.AdminPesananItem;
import com.kholil.printku.model.ApiResponse;
import com.kholil.printku.util.SessionManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminRiwayatActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_pelanggan";
    public static final String EXTRA_NAMA = "nama";

    private SessionManager session;
    private int idPelanggan;
    private AdminPesananAdapter adapter;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_riwayat);

        session = new SessionManager(this);
        idPelanggan = getIntent().getIntExtra(EXTRA_ID, 0);
        if (idPelanggan == 0 || !session.isLoggedIn() || !"admin".equals(session.getRole())) {
            finish();
            return;
        }

        tvStatus = findViewById(R.id.tvStatus);
        ((TextView) findViewById(R.id.tvNamaPelanggan)).setText(getIntent().getStringExtra(EXTRA_NAMA));
        findViewById(R.id.tvKembali).setOnClickListener(v -> finish());

        adapter = new AdminPesananAdapter(p -> {
            Intent i = new Intent(this, AdminDetailActivity.class);
            i.putExtra(AdminDetailActivity.EXTRA_ID, p.id_pesanan);
            startActivity(i);
        });
        RecyclerView rv = findViewById(R.id.rvRiwayat);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat(); // dimuat ulang setiap kembali dari Detail pesanan
    }

    private void muat() {
        ApiClient.get().adminPelangganPesanan(session.getUserId(), idPelanggan)
                .enqueue(new Callback<ApiResponse<List<AdminPesananItem>>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<List<AdminPesananItem>>> call,
                                           Response<ApiResponse<List<AdminPesananItem>>> res) {
                        if (isFinishing()) return;
                        if (res.isSuccessful() && res.body() != null && res.body().success) {
                            adapter.setData(res.body().data);
                            tampilkanStatus(res.body().data.isEmpty() ? "Belum ada pesanan" : null);
                        } else {
                            tampilkanStatus(res.body() != null ? res.body().message
                                    : "Gagal memuat riwayat");
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<List<AdminPesananItem>>> call, Throwable t) {
                        if (isFinishing()) return;
                        tampilkanStatus("Tidak bisa terhubung ke server");
                    }
                });
    }

    private void tampilkanStatus(@Nullable String pesan) {
        if (pesan == null) {
            tvStatus.setVisibility(View.GONE);
        } else {
            tvStatus.setText(pesan);
            tvStatus.setVisibility(View.VISIBLE);
        }
    }
}