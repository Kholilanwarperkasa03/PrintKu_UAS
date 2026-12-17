package com.kholil.printku.ui;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.kholil.printku.MainActivity;
import com.kholil.printku.R;

/** Navigasi bawah untuk halaman detail; memilih tab akan kembali ke MainActivity. */
class NavBawah {

    static void pasang(Activity a, int terpilih) {
        BottomNavigationView nav = a.findViewById(R.id.bottomNav);
        nav.setSelectedItemId(terpilih);
        nav.setOnItemSelectedListener(item -> {
            Intent i = new Intent(a, MainActivity.class);
            i.putExtra(MainActivity.EXTRA_TAB, item.getItemId());
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            a.startActivity(i);
            a.finish();
            return true;
        });
    }
}
