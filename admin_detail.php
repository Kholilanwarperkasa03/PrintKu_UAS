<?php
require "config.php";

$idAdmin   = (int)($_GET["id_admin"] ?? 0);
$idPesanan = (int)($_GET["id_pesanan"] ?? 0);
requireAdmin($conn, $idAdmin);

$st = $conn->prepare("SELECT p.id_pesanan, p.kode_pesanan, p.tanggal_pesanan, p.total_biaya, p.status_pesanan,
                             p.perkiraan_selesai, p.catatan, u.nama, u.email, u.no_telepon,
                             (SELECT d.nama_file FROM dokumen d WHERE d.id_pesanan = p.id_pesanan LIMIT 1) AS nama_file,
                             (SELECT d.lokasi_file FROM dokumen d WHERE d.id_pesanan = p.id_pesanan LIMIT 1) AS file_dokumen
                      FROM pesanan p JOIN users u ON u.id_user = p.id_user
                      WHERE p.id_pesanan = ?");
$st->bind_param("i", $idPesanan);
$st->execute();
$p = $st->get_result()->fetch_assoc();
if (!$p) respond(false, "Pesanan tidak ditemukan");

$st = $conn->prepare("SELECT l.nama_layanan, dp.ukuran_kertas, dp.jenis_cetak, dp.sisi_cetak,
                             dp.jumlah_halaman, dp.jumlah_salinan, dp.subtotal
                      FROM detail_pesanan dp JOIN layanan l ON l.id_layanan = dp.id_layanan
                      WHERE dp.id_pesanan = ? ORDER BY dp.id_detail");
$st->bind_param("i", $idPesanan);
$st->execute();
$p["detail"] = $st->get_result()->fetch_all(MYSQLI_ASSOC);

$st = $conn->prepare("SELECT status, waktu_update FROM riwayat_status
                      WHERE id_pesanan = ? ORDER BY waktu_update, id_riwayat");
$st->bind_param("i", $idPesanan);
$st->execute();
$p["riwayat"] = $st->get_result()->fetch_all(MYSQLI_ASSOC);

$st = $conn->prepare("SELECT status_pembayaran, alasan_penolakan, tanggal_pembayaran, jumlah_bayar, bukti_pembayaran
                      FROM pembayaran WHERE id_pesanan = ?");
$st->bind_param("i", $idPesanan);
$st->execute();
$p["pembayaran"] = $st->get_result()->fetch_assoc() ?: null;

respond(true, "OK", $p);