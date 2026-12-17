package com.kholil.printku;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.kholil.printku.ui.AdminMainActivity;
import com.kholil.printku.ui.HomeFragment;
import com.kholil.printku.ui.LayananFragment;
import com.kholil.printku.ui.PesananFragment;
import com.kholil.printku.ui.ProfilFragment;
import com.kholil.printku.util.SessionManager;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_TAB = "tab";

    private BottomNavigationView nav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);

        // Admin yang sudah login langsung ke halaman Admin
        if (session.isLoggedIn() && "admin".equals(session.getRole())) {
            startActivity(new Intent(this, AdminMainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);
        nav = findViewById(R.id.bottomNav);

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment f;
            if (id == R.id.nav_beranda) {
                f = new HomeFragment();
            } else if (id == R.id.nav_layanan) {
                f = new LayananFragment();
            } else if (id == R.id.nav_pesanan) {
                f = new PesananFragment();
            } else {
                f = new ProfilFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.container, f)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(getIntent().getIntExtra(EXTRA_TAB, R.id.nav_beranda));
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        int tab = intent.getIntExtra(EXTRA_TAB, 0);
        if (nav != null && tab != 0) nav.setSelectedItemId(tab);
    }

    public void pindahTab(int menuId) {
        nav.setSelectedItemId(menuId);
    }
}