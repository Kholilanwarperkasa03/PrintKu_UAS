<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

$in        = input();
$idAdmin   = (int)($in["id_admin"] ?? 0);
$idPesanan = (int)($in["id_pesanan"] ?? 0);
$baru      = $in["status"] ?? "";

requireAdmin($conn, $idAdmin);

// Urutan yang diizinkan
$alur = ["Diproses" => "Siap Diambil", "Siap Diambil" => "Selesai"];

$st = $conn->prepare("SELECT status_pesanan FROM pesanan WHERE id_pesanan=?");
$st->bind_param("i", $idPesanan);
$st->execute();
$r = $st->get_result()->fetch_assoc();
if (!$r) respond(false, "Pesanan tidak ditemukan");

$lama = $r["status_pesanan"];
if (!isset($alur[$lama]) || $alur[$lama] !== $baru) {
    respond(false, "Perubahan status dari '$lama' ke '$baru' tidak diizinkan");
}

$now = date("Y-m-d H:i:s");
$conn->begin_transaction();
try {
    $st = $conn->prepare("UPDATE pesanan SET status_pesanan=? WHERE id_pesanan=? AND status_pesanan=?");
    $st->bind_param("sis", $baru, $idPesanan, $lama);
    $st->execute();
    if ($st->affected_rows !== 1) throw new Exception("Status pesanan sudah berubah");

    $st = $conn->prepare("INSERT INTO riwayat_status (id_pesanan, status, waktu_update) VALUES (?, ?, ?)");
    $st->bind_param("iss", $idPesanan, $baru, $now);
    $st->execute();

    $conn->commit();
    respond(true, "Status diubah menjadi $baru");
} catch (Throwable $e) {
    $conn->rollback();
    respond(false, "Gagal mengubah status: " . $e->getMessage());
}       