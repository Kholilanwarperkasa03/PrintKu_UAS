<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

$in = input();
requireAdmin($conn, (int)($in["id_admin"] ?? 0));
$id = (int)($in["id_layanan"] ?? 0);

$st = $conn->prepare("SELECT COUNT(*) FROM detail_pesanan WHERE id_layanan=?");
$st->bind_param("i", $id);
$st->execute();
if ((int)$st->get_result()->fetch_row()[0] > 0) {
    respond(false, "Layanan ini sudah dipakai di pesanan, jadi tidak bisa dihapus. Nonaktifkan saja.");
}

$st = $conn->prepare("DELETE FROM layanan WHERE id_layanan=?");
$st->bind_param("i", $id);
$st->execute();
respond(true, "Layanan dihapus");