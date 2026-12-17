package com.kholil.printku.util;

import android.content.Context;
import android.widget.TextView;

import com.kholil.printku.R;

public class StatusUi {

    public static String label(String s) {
        if (s == null) return "-";
        if ("Menunggu Bayar".equals(s)) return "Menunggu bayar";
        if ("Ditolak".equals(s)) return "Dibatalkan";
        return s;
    }

    /** Aktif = belum selesai diproses. Selain itu masuk tab "Selesai". */
    public static boolean aktif(String s) {
        return "Menunggu Bayar".equals(s) || "Verifikasi".equals(s)
                || "Diproses".equals(s) || "Siap Diambil".equals(s);
    }

    public static void pasang(TextView tv, String status) {
        Context c = tv.getContext();
        int bg, warna;
        if ("Menunggu Bayar".equals(status) || "Verifikasi".equals(status)) {
            bg = R.drawable.bg_warn;
            warna = 0xFF9A5B00;
        } else if ("Ditolak".equals(status)) {
            bg = R.drawable.bg_badge_merah;
            warna = c.getColor(R.color.merah);
        } else {
            bg = R.drawable.bg_info;
            warna = c.getColor(R.color.teal);
        }
        tv.setText(label(status));
        tv.setBackgroundResource(bg);
        tv.setTextColor(warna);
        float d = c.getResources().getDisplayMetrics().density;
        tv.setPadding((int) (12 * d), (int) (5 * d), (int) (12 * d), (int) (5 * d));
    }
}