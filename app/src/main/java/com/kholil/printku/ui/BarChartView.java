package com.kholil.printku.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;

public class BarChartView extends View {

    private float[] nilai = new float[0];
    private String[] label = new String[0];

    private final Paint barBiasa = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barSorot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint teks = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint teksSorot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float d;

    public BarChartView(Context c) {
        this(c, null);
    }

    public BarChartView(Context c, @Nullable AttributeSet attrs) {
        super(c, attrs);
        d = getResources().getDisplayMetrics().density;
        float sp = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11,
                getResources().getDisplayMetrics());

        barBiasa.setColor(0xFFB9D9D2);
        barSorot.setColor(0xFF087F73);

        teks.setColor(0xFF6B7F7C);
        teks.setTextSize(sp);
        teks.setTextAlign(Paint.Align.CENTER);

        teksSorot.setColor(0xFF087F73);
        teksSorot.setTextSize(sp);
        teksSorot.setTextAlign(Paint.Align.CENTER);
        teksSorot.setTypeface(Typeface.DEFAULT_BOLD);
    }

    public void setData(float[] nilai, String[] label) {
        this.nilai = nilai == null ? new float[0] : nilai;
        this.label = label == null ? new String[0] : label;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int n = nilai.length;
        if (n == 0) return;

        float w = getWidth();
        float h = getHeight();
        float areaAtas = 20 * d;          // ruang untuk angka di atas batang
        float areaBawah = h - 24 * d;     // ruang untuk label tanggal
        float tinggiArea = areaBawah - areaAtas;

        float max = 0;
        int idxMax = 0;
        for (int i = 0; i < n; i++) {
            if (nilai[i] > max) {
                max = nilai[i];
                idxMax = i;
            }
        }
        if (max <= 0) max = 1;

        float slot = w / n;
        float lebarBar = Math.min(slot * 0.62f, 36 * d);

        for (int i = 0; i < n; i++) {
            float cx = slot * i + slot / 2f;
            boolean sorot = i == n - 1;

            float tinggi = (nilai[i] / max) * tinggiArea;
            if (tinggi < 2 * d) tinggi = 2 * d;

            RectF r = new RectF(cx - lebarBar / 2f, areaBawah - tinggi,
                    cx + lebarBar / 2f, areaBawah);
            canvas.drawRoundRect(r, 6 * d, 6 * d, sorot ? barSorot : barBiasa);

            // Angka di atas batang: semua kalau sedikit, kalau banyak cukup yang tertinggi dan terakhir
            boolean tampilNilai = n <= 8 || i == n - 1 || i == idxMax;
            if (tampilNilai && nilai[i] > 0) {
                String s = String.valueOf(Math.round(nilai[i] / 1000f));
                canvas.drawText(s, cx, areaBawah - tinggi - 5 * d, sorot ? teksSorot : teks);
            }

            // Label tanggal: kalau banyak batang, jarangkan supaya tidak bertumpuk
            boolean tampilLabel = n <= 10 || (i % 5 == 0 && i <= n - 3) || i == n - 1;
            if (tampilLabel && i < label.length) {
                canvas.drawText(label[i], cx, h - 6 * d, sorot ? teksSorot : teks);
            }
        }
    }
}