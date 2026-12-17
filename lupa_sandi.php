<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

function normalisasi($n) {
    $n = preg_replace('/[^0-9]/', '', $n ?? "");
    if (strpos($n, "62") === 0) $n = "0" . substr($n, 2); // 62812... sama dengan 0812...
    return $n;
}

$in    = input();
$email = strtolower(trim($in["email"] ?? ""));
$tel   = normalisasi($in["no_telepon"] ?? "");
$pass  = $in["password_baru"] ?? "";

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) respond(false, "Format email tidak valid");
if (strlen($tel) < 8) respond(false, "Isi nomor telepon yang terdaftar");
if (strlen($pass) < 8 || !preg_match('/[A-Za-z]/', $pass) || !preg_match('/\d/', $pass)) {
    respond(false, "Kata sandi minimal 8 karakter, termasuk huruf dan angka");
}

usleep(500000); // jeda setengah detik untuk memperlambat tebak-tebakan

$st = $conn->prepare("SELECT id_user, no_telepon FROM users
                      WHERE email=? AND role='customer' AND status_akun='aktif'");
$st->bind_param("s", $email);
$st->execute();
$u = $st->get_result()->fetch_assoc();

$telDb = $u ? normalisasi($u["no_telepon"]) : "";
if (!$u || $telDb === "" || !hash_equals($telDb, $tel)) {
    respond(false, "Email atau nomor telepon tidak cocok dengan data akun");
}

$hash = password_hash($pass, PASSWORD_DEFAULT);
$id = (int)$u["id_user"];
$st = $conn->prepare("UPDATE users SET password=? WHERE id_user=?");
$st->bind_param("si", $hash, $id);
$st->execute();

respond(true, "Kata sandi berhasil diubah. Silakan masuk.");