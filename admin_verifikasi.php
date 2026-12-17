<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

$in        = input();
$idAdmin   = (int)($in["id_admin"] ?? 0);
$idPesanan = (int)($in["id_pesanan"] ?? 0);
$aksi      = $in["aksi"] ?? "";
$alasan    = trim($in["alasan"] ?? "");

requireAdmin($conn, $idAdmin);
if (!in_array($aksi, ["setuju", "tolak"], true)) respond(false, "Aksi tidak valid");
if ($aksi === "tolak" && $alasan === "") respond(false, "Alasan penolakan wajib diisi");
if (mb_strlen($alasan) > 255) $alasan = mb_substr($alasan, 0, 255);

$st = $conn->prepare("SELECT p.status_pesanan, b.id_pembayaran, b.status_pembayaran
                      FROM pesanan p JOIN pembayaran b ON b.id_pesanan = p.id_pesanan
                      WHERE p.id_pesanan = ?");
$st->bind_param("i", $idPesanan);
$st->execute();
$r = $st->get_result()->fetch_assoc();
if (!$r) respond(false, "Pembayaran tidak ditemukan");
if ($r["status_pesanan"] !== "Verifikasi" || $r["status_pembayaran"] !== "menunggu") {
    respond(false, "Pembayaran ini sudah diproses");
}

$idBayar = (int)$r["id_pembayaran"];
$now = date("Y-m-d H:i:s");

$conn->begin_transaction();
try {
    if ($aksi === "setuju") {
        $st = $conn->prepare("UPDATE pembayaran SET status_pembayaran='terkonfirmasi', id_admin=?, alasan_penolakan=NULL WHERE id_pembayaran=?");
        $st->bind_param("ii", $idAdmin, $idBayar);
        $st->execute();
        $statusBaru = "Diproses";
    } else {
        $st = $conn->prepare("UPDATE pembayaran SET status_pembayaran='ditolak', id_admin=?, alasan_penolakan=? WHERE id_pembayaran=?");
        $st->bind_param("isi", $idAdmin, $alasan, $idBayar);
        $st->execute();
        $statusBaru = "Menunggu Bayar"; // pelanggan bisa unggah ulang bukti
    }

    $st = $conn->prepare("UPDATE pesanan SET status_pesanan=? WHERE id_pesanan=? AND status_pesanan='Verifikasi'");
    $st->bind_param("si", $statusBaru, $idPesanan);
    $st->execute();
    if ($st->affected_rows !== 1) throw new Exception("Status pesanan sudah berubah");

    if ($aksi === "setuju") {
        $st = $conn->prepare("INSERT INTO riwayat_status (id_pesanan, status, waktu_update) VALUES (?, 'Diproses', ?)");
        $st->bind_param("is", $idPesanan, $now);
        $st->execute();
    }

    $conn->commit();
    respond(true, $aksi === "setuju" ? "Pembayaran disetujui, pesanan diproses" : "Pembayaran ditolak");
} catch (Throwable $e) {
    $conn->rollback();
    respond(false, "Gagal memproses: " . $e->getMessage());
}