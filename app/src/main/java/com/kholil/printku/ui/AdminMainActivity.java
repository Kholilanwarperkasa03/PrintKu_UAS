package com.kholil.printku.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.kholil.printku.MainActivity;
import com.kholil.printku.R;
import com.kholil.printku.util.SessionManager;

public class AdminMainActivity extends AppCompatActivity {

    private BottomNavigationView nav;
    private SessionManager session;

    /** Filter awal untuk tab Pesanan: -1 = tidak ada, 0 = Semua, 1 = Verifikasi, 2 = Diproses */
    public int filterAwal = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (!session.isLoggedIn() || !"admin".equals(session.getRole())) {
            keluar();
            return;
        }

        setContentView(R.layout.activity_admin_main);
        nav = findViewById(R.id.bottomNavAdmin);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f;
            if (id == R.id.nav_a_ringkasan) {
                f = new AdminRingkasanFragment();
            } else if (id == R.id.nav_a_pesanan) {
                f = new AdminPesananFragment();
            } else if (id == R.id.nav_a_layanan) {
                f = new AdminLayananFragment();
            } else if (id == R.id.nav_a_pelanggan) {
                f = new AdminPelangganFragment();
            } else {
                f = new AdminLaporanFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.containerAdmin, f)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_a_ringkasan);
        }
    }

    public void pindahTab(int menuId, int filter) {
        filterAwal = filter;
        nav.setSelectedItemId(menuId);
    }

    public void keluar() {
        session.logout();
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
    }
}
