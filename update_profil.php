<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");

$in     = input();
$id     = (int)($in["id_user"] ?? 0);
$nama   = trim($in["nama"] ?? "");
$email  = strtolower(trim($in["email"] ?? ""));
$tel    = preg_replace('/[^0-9+]/', '', $in["no_telepon"] ?? "");
$alamat = trim($in["alamat"] ?? "");

if ($nama === "" || mb_strlen($nama) > 100) respond(false, "Nama wajib diisi (maks. 100 karakter)");
if (!filter_var($email, FILTER_VALIDATE_EMAIL) || mb_strlen($email) > 100) respond(false, "Format email tidak valid");
if ($tel !== "" && !preg_match('/^\+?[0-9]{8,14}$/', $tel)) respond(false, "Nomor telepon tidak valid");
if (mb_strlen($alamat) > 255) respond(false, "Alamat maksimal 255 karakter");

$tel    = $tel === "" ? null : $tel;
$alamat = $alamat === "" ? null : $alamat;

// Hanya akun customer yang aktif yang boleh mengubah profilnya sendiri
$cek = $conn->prepare("SELECT id_user FROM users WHERE id_user=? AND role='customer' AND status_akun='aktif'");
$cek->bind_param("i", $id);
$cek->execute();
if (!$cek->get_result()->fetch_assoc()) respond(false, "Akun tidak dapat mengubah profil");

try {
    $st = $conn->prepare("UPDATE users SET nama=?, email=?, no_telepon=?, alamat=? WHERE id_user=?");
    $st->bind_param("ssssi", $nama, $email, $tel, $alamat, $id);
    $st->execute();
    respond(true, "Profil diperbarui");
} catch (mysqli_sql_exception $e) {
    if ($e->getCode() == 1062) respond(false, "Email sudah dipakai akun lain");
    respond(false, "Gagal menyimpan: " . $e->getMessage());
}