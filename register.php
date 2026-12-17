<?php
require "config.php";
$in = input();
$nama=$in["nama"]??""; $email=$in["email"]??""; $tel=$in["no_telepon"]??""; $pass=$in["password"]??"";

if (!$nama || !$email || strlen($pass) < 8) respond(false, "Data tidak valid");

$cek = $conn->prepare("SELECT id_user FROM users WHERE email=?");
$cek->bind_param("s", $email); $cek->execute();
if ($cek->get_result()->num_rows > 0) respond(false, "Email sudah terdaftar");

$hash = password_hash($pass, PASSWORD_DEFAULT);
$st = $conn->prepare("INSERT INTO users (nama,email,password,no_telepon,role) VALUES (?,?,?,?,'customer')");
$st->bind_param("ssss", $nama, $email, $hash, $tel);
$st->execute() ? respond(true, "Registrasi berhasil") : respond(false, "Gagal mendaftar");