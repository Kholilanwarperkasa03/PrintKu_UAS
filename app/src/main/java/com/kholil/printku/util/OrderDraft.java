package com.kholil.printku.util;

import android.net.Uri;

import com.kholil.printku.model.Layanan;

public class OrderDraft {
    private static OrderDraft instance;

    // Dokumen
    public Uri uri;
    public String namaFile;
    public long ukuranBytes;
    public int halaman;

    // Spesifikasi
    public String ukuranKertas = "A4";
    public boolean warna = false;
    public boolean bolakBalik = false;
    public int salinan = 1;
    public boolean jilid = false;
    public String catatan = "";

    // Layanan terpilih (diambil dari database)
    public Layanan layananCetak;
    public Layanan layananJilid;

    public static OrderDraft get() {
        if (instance == null) instance = new OrderDraft();
        return instance;
    }

    public boolean adaFile() {
        return uri != null;
    }

    public double biayaCetak() {
        return layananCetak == null ? 0 : layananCetak.harga * halaman * salinan;
    }

    public double biayaJilid() {
        return (jilid && layananJilid != null) ? layananJilid.harga * salinan : 0;
    }

    public double total() {
        return biayaCetak() + biayaJilid();
    }

    public void reset() {
        uri = null;
        namaFile = null;
        ukuranBytes = 0;
        halaman = 0;
        ukuranKertas = "A4";
        warna = false;
        bolakBalik = false;
        salinan = 1;
        jilid = false;
        catatan = "";
        layananCetak = null;
        layananJilid = null;
    }
}