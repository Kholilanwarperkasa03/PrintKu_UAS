<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

$in = input();
requireAdmin($conn, (int)($in["id_admin"] ?? 0));

$id     = (int)($in["id_layanan"] ?? 0);
$status = $in["status"] ?? "";
if (!in_array($status, ["aktif", "nonaktif"], true)) respond(false, "Status tidak valid");

$st = $conn->prepare("UPDATE layanan SET status=? WHERE id_layanan=?");
$st->bind_param("si", $status, $id);
$st->execute();

respond(true, $status === "aktif" ? "Layanan diaktifkan" : "Layanan dinonaktifkan");