package com.kholil.printku.util;

import android.text.TextUtils;

import com.kholil.printku.model.Layanan;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class Format {

    private static final TimeZone WIB = TimeZone.getTimeZone("Asia/Jakarta");
    private static final Locale ID = new Locale("id", "ID");

    public static String rupiah(double v) {
        return "Rp" + String.format(Locale.US, "%,d", (long) v).replace(',', '.');
    }

    public static String keterangan(Layanan l) {
        List<String> p = new ArrayList<>();
        if (l.ukuran_kertas != null && !l.ukuran_kertas.isEmpty()) p.add(l.ukuran_kertas);
        if (l.jenis_kertas != null && !l.jenis_kertas.isEmpty()) p.add(l.jenis_kertas);
        if (l.satuan != null && !l.satuan.isEmpty()) p.add("per " + l.satuan);
        return TextUtils.join(" · ", p);
    }

    public static Date parse(String s) {
        if (s == null) return null;
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            f.setTimeZone(WIB);
            return f.parse(s);
        } catch (ParseException e) {
            return null;
        }
    }

    private static String fmt(Date d, String pola) {
        if (d == null) return "-";
        SimpleDateFormat f = new SimpleDateFormat(pola, ID);
        f.setTimeZone(WIB);
        return f.format(d);
    }

    /** 30 Nov 2026 */
    public static String tanggal(String s) {
        return fmt(parse(s), "d MMM yyyy");
    }

    /** 09.10 */
    public static String jam(String s) {
        return fmt(parse(s), "HH.mm");
    }

    /** 30 November 2026 · 09.10 */
    public static String tanggalJam(String s) {
        return fmt(parse(s), "d MMMM yyyy · HH.mm");
    }

    /** "hari ini, 14.00" atau "1 Des, 14.00" */
    public static String estimasi(String s) {
        Date d = parse(s);
        if (d == null) return "-";
        String hariIni = fmt(new Date(), "yyyyMMdd");
        if (hariIni.equals(fmt(d, "yyyyMMdd"))) return "hari ini, " + fmt(d, "HH.mm");
        return fmt(d, "d MMM, HH.mm");
    }
}