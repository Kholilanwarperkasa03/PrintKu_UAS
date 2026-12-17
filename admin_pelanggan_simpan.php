<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

$in = input();
requireAdmin($conn, (int)($in["id_admin"] ?? 0));

$id     = (int)($in["id_pelanggan"] ?? 0);
$nama   = trim($in["nama"] ?? "");
$email  = strtolower(trim($in["email"] ?? ""));
$tel    = preg_replace('/[^0-9+]/', '', $in["no_telepon"] ?? "");
$status = $in["status"] ?? "aktif";
$pass   = $in["password"] ?? "";

if ($nama === "" || mb_strlen($nama) > 100) respond(false, "Nama wajib diisi (maks. 100 karakter)");
if (!filter_var($email, FILTER_VALIDATE_EMAIL) || mb_strlen($email) > 100) respond(false, "Format email tidak valid");
if ($tel !== "" && !preg_match('/^\+?[0-9]{8,14}$/', $tel)) respond(false, "Nomor telepon tidak valid");
if (!in_array($status, ["aktif", "nonaktif"], true)) respond(false, "Status tidak valid");
$tel = $tel === "" ? null : $tel;

try {
    if ($id > 0) {
        $cek = $conn->prepare("SELECT id_user FROM users WHERE id_user=? AND role='customer'");
        $cek->bind_param("i", $id);
        $cek->execute();
        if (!$cek->get_result()->fetch_assoc()) respond(false, "Pelanggan tidak ditemukan");

        $st = $conn->prepare("UPDATE users SET nama=?, email=?, no_telepon=?, status_akun=?
                              WHERE id_user=? AND role='customer'");
        $st->bind_param("ssssi", $nama, $email, $tel, $status, $id);
        $st->execute();
        respond(true, "Perubahan disimpan");
    } else {
        if (strlen($pass) < 8 || !preg_match('/[A-Za-z]/', $pass) || !preg_match('/\d/', $pass)) {
            respond(false, "Kata sandi minimal 8 karakter, termasuk huruf dan angka");
        }
        $hash = password_hash($pass, PASSWORD_DEFAULT);
        $st = $conn->prepare("INSERT INTO users (nama, email, password, no_telepon, role, status_akun)
                              VALUES (?,?,?,?, 'customer', ?)");
        $st->bind_param("sssss", $nama, $email, $hash, $tel, $status);
        $st->execute();
        respond(true, "Pelanggan ditambahkan");
    }
} catch (mysqli_sql_exception $e) {
    if ($e->getCode() == 1062) respond(false, "Email sudah dipakai akun lain");
    respond(false, "Gagal menyimpan: " . $e->getMessage());
}