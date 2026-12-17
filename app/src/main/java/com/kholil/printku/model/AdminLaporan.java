package com.kholil.printku.model;

import java.util.List;

public class AdminLaporan {
    public String periode, dari, sampai;
    public double omzet;
    public int total_pesanan, pesanan_selesai;
    public List<Harian> harian;
    public List<PerLayanan> layanan;

    public static class Harian {
        public String tanggal;
        public double omzet;
    }

    public static class PerLayanan {
        public String nama_layanan;
        public double omzet;
    }
}