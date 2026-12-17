package com.kholil.printku.util;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.kholil.printku.R;

public class Rows {

    public static void baris(Context c, LinearLayout parent, String label, String nilai, boolean labelAbu) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 12);
        row.setLayoutParams(lp);

        TextView l = new TextView(c);
        l.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        l.setText(label);
        l.setTextColor(labelAbu ? 0xFF6B7F7C : c.getColor(R.color.hijau_tua));
        if (!labelAbu) l.setTypeface(l.getTypeface(), Typeface.BOLD);

        TextView n = new TextView(c);
        n.setText(nilai);
        n.setGravity(Gravity.END);
        n.setTextColor(c.getColor(R.color.hijau_tua));
        n.setTypeface(n.getTypeface(), Typeface.BOLD);

        row.addView(l);
        row.addView(n);
        parent.addView(row);
    }

    public static void kecil(Context c, LinearLayout parent, String teks) {
        TextView t = new TextView(c);
        t.setText(teks);
        t.setTextColor(0xFF6B7F7C);
        t.setTextSize(13);
        parent.addView(t);
    }

    private static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }
}