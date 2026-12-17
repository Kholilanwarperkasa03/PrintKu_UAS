package com.kholil.printku.model;

import java.io.Serializable;

public class Layanan implements Serializable {
    public int id_layanan;
    public String nama_layanan, kategori, ukuran_kertas, jenis_kertas, deskripsi, satuan;
    public double harga;
}