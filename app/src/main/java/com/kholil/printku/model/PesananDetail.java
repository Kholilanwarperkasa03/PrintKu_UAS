package com.kholil.printku.model;

import java.util.List;

public class PesananDetail {
    public int id_pesanan;
    public String kode_pesanan, tanggal_pesanan, status_pesanan, perkiraan_selesai, catatan, nama_file;
    public double total_biaya;
    public List<Item> detail;
    public List<Riwayat> riwayat;
    public Bayar pembayaran;

    public static class Item {
        public String nama_layanan, ukuran_kertas, jenis_cetak, sisi_cetak;
        public int jumlah_halaman, jumlah_salinan;
        public double subtotal;
    }

    public static class Riwayat {
        public String status, waktu_update;
    }
    public static class Bayar {
        public String status_pembayaran, alasan_penolakan, tanggal_pembayaran;
        public double jumlah_bayar;
        public String bukti_pembayaran;
    }
}