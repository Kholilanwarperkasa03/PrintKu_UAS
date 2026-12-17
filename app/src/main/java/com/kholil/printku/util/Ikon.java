package com.kholil.printku.util;

import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.widget.EditText;
import android.widget.TextView;

import com.kholil.printku.R;

public class Ikon {

    /** Ikon layanan sesuai mockup, dipilih dari nama/kategorinya. */
    public static int layanan(String nama, String kategori) {
        String s = ((nama == null ? "" : nama) + " " + (kategori == null ? "" : kategori)).toLowerCase();
        if (s.contains("jilid")) return R.drawable.ic_buku;
        if (s.contains("kopi")) return R.drawable.ic_copy;
        if (s.contains("warna") && !s.contains("hitam")) return R.drawable.ic_file;
        return R.drawable.ic_print;
    }

    /** Pasang ikon di kiri teks. */
    public static void kiri(TextView tv, int ikon, int warna) {
        tv.setCompoundDrawablesRelativeWithIntrinsicBounds(ikon, 0, 0, 0);
        tv.setCompoundDrawableTintList(ColorStateList.valueOf(warna));
        tv.setCompoundDrawablePadding((int) (10 * tv.getResources().getDisplayMetrics().density));
    }

    /** Jalankan aksi saat ikon di ujung kanan kolom isian diketuk. */
    public static void ketukKanan(EditText et, Runnable aksi) {
        et.setOnTouchListener((v, e) -> {
            Drawable d = et.getCompoundDrawablesRelative()[2];
            if (d == null) return false;
            int lebar = d.getBounds().width() + et.getPaddingEnd();
            boolean kena = et.getLayoutDirection() == android.view.View.LAYOUT_DIRECTION_RTL
                    ? e.getX() <= lebar : e.getX() >= et.getWidth() - lebar;
            if (!kena) return false;
            if (e.getAction() == MotionEvent.ACTION_UP) aksi.run();
            return true;
        });
    }
}
