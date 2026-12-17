package com.kholil.printku.model;

public class AdminPelangganDetail {
    public int id_user, jumlah_pesanan;
    public String nama, email, no_telepon, status_akun, created_at;
    public double total_belanja;
    public Terakhir pesanan_terakhir;

    public static class Terakhir {
        public int id_pesanan;
        public String kode_pesanan, nama_file, tanggal_pesanan, status_pesanan;
        public double total_biaya;
    }
}