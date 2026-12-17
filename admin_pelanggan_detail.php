<?php
require "config.php";

$idAdmin = (int)($_GET["id_admin"] ?? 0);
$idPel   = (int)($_GET["id_pelanggan"] ?? 0);
requireAdmin($conn, $idAdmin);

$st = $conn->prepare("SELECT id_user, nama, email, no_telepon, status_akun, created_at
                      FROM users WHERE id_user=? AND role='customer'");
$st->bind_param("i", $idPel);
$st->execute();
$u = $st->get_result()->fetch_assoc();
if (!$u) respond(false, "Pelanggan tidak ditemukan");

$st = $conn->prepare("SELECT COUNT(*) FROM pesanan WHERE id_user=?");
$st->bind_param("i", $idPel);
$st->execute();
$u["jumlah_pesanan"] = (int)$st->get_result()->fetch_row()[0];

$st = $conn->prepare("SELECT COALESCE(SUM(b.jumlah_bayar),0)
                      FROM pembayaran b JOIN pesanan p ON p.id_pesanan = b.id_pesanan
                      WHERE p.id_user=? AND b.status_pembayaran='terkonfirmasi'");
$st->bind_param("i", $idPel);
$st->execute();
$u["total_belanja"] = (float)$st->get_result()->fetch_row()[0];

$st = $conn->prepare("SELECT p.id_pesanan, p.kode_pesanan, p.tanggal_pesanan, p.total_biaya, p.status_pesanan,
                        (SELECT d.nama_file FROM dokumen d WHERE d.id_pesanan = p.id_pesanan LIMIT 1) AS nama_file
                      FROM pesanan p WHERE p.id_user=?
                      ORDER BY p.tanggal_pesanan DESC, p.id_pesanan DESC LIMIT 1");
$st->bind_param("i", $idPel);
$st->execute();
$u["pesanan_terakhir"] = $st->get_result()->fetch_assoc() ?: null;

respond(true, "OK", $u);