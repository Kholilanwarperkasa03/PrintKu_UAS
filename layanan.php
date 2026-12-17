<?php
require "config.php";
$r = $conn->query("SELECT id_layanan,nama_layanan,kategori,ukuran_kertas,jenis_kertas,deskripsi,harga,satuan FROM layanan WHERE status='aktif'");
respond(true, "OK", $r->fetch_all(MYSQLI_ASSOC));