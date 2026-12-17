<?php
require "config.php";

$id = (int)($_GET["id_user"] ?? 0);

$st = $conn->prepare("SELECT id_user, nama, email, no_telepon, alamat, role
                      FROM users WHERE id_user=? AND status_akun='aktif'");
$st->bind_param("i", $id);
$st->execute();
$u = $st->get_result()->fetch_assoc();

if (!$u) respond(false, "Akun tidak ditemukan atau nonaktif");
respond(true, "OK", $u);