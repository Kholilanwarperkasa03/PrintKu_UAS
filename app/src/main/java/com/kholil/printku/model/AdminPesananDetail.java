package com.kholil.printku.model;

public class AdminPesananDetail extends PesananDetail {
    public String nama, email, no_telepon;
    /** Lokasi dokumen di server, mis. "uploads/dokumen/abc.pdf" (dikirim admin_detail.php). */
    public String file_dokumen;
}