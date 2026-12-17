package com.kholil.printku.model;

import java.io.Serializable;

public class AdminLayanan implements Serializable {
    public int id_layanan;
    public String nama_layanan, kategori, ukuran_kertas, jenis_kertas, deskripsi, satuan, status;
    public double harga;
}