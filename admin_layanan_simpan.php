<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

$in = input();
requireAdmin($conn, (int)($in["id_admin"] ?? 0));

$id        = (int)($in["id_layanan"] ?? 0);
$nama      = trim($in["nama_layanan"] ?? "");
$kategori  = trim($in["kategori"] ?? "");
$ukuran    = trim($in["ukuran_kertas"] ?? "");
$jenis     = trim($in["jenis_kertas"] ?? "");
$deskripsi = trim($in["deskripsi"] ?? "");
$satuan    = trim($in["satuan"] ?? "");
$status    = $in["status"] ?? "aktif";
$harga     = (float)($in["harga"] ?? 0);

if ($nama === "" || mb_strlen($nama) > 100) respond(false, "Nama layanan wajib diisi (maks. 100 karakter)");
if (mb_strlen($kategori) > 50 || mb_strlen($jenis) > 50 || mb_strlen($satuan) > 30 || mb_strlen($ukuran) > 20) {
    respond(false, "Ada isian yang terlalu panjang");
}
if ($harga <= 0 || $harga > 10000000) respond(false, "Harga harus antara Rp1 dan Rp10.000.000");
if (!in_array($status, ["aktif", "nonaktif"], true)) respond(false, "Status tidak valid");

$kategori  = $kategori  === "" ? null : $kategori;
$ukuran    = $ukuran    === "" ? null : $ukuran;
$jenis     = $jenis     === "" ? null : $jenis;
$deskripsi = $deskripsi === "" ? null : $deskripsi;
$satuan    = $satuan    === "" ? null : $satuan;

try {
    if ($id > 0) {
        $cek = $conn->prepare("SELECT id_layanan FROM layanan WHERE id_layanan=?");
        $cek->bind_param("i", $id);
        $cek->execute();
        if (!$cek->get_result()->fetch_assoc()) respond(false, "Layanan tidak ditemukan");

        $st = $conn->prepare("UPDATE layanan SET nama_layanan=?, kategori=?, ukuran_kertas=?, jenis_kertas=?,
                              deskripsi=?, harga=?, satuan=?, status=? WHERE id_layanan=?");
        $st->bind_param("sssssdssi", $nama, $kategori, $ukuran, $jenis, $deskripsi, $harga, $satuan, $status, $id);
        $st->execute();
        respond(true, "Perubahan disimpan");
    } else {
        $st = $conn->prepare("INSERT INTO layanan (nama_layanan, kategori, ukuran_kertas, jenis_kertas,
                              deskripsi, harga, satuan, status) VALUES (?,?,?,?,?,?,?,?)");
        $st->bind_param("sssssdss", $nama, $kategori, $ukuran, $jenis, $deskripsi, $harga, $satuan, $status);
        $st->execute();
        respond(true, "Layanan ditambahkan");
    }
} catch (Throwable $e) {
    respond(false, "Gagal menyimpan: " . $e->getMessage());
}