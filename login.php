<?php
require "config.php";
$in = input();
$email = $in["email"] ?? ""; $pass = $in["password"] ?? "";

$st = $conn->prepare("SELECT id_user,nama,email,password,no_telepon,alamat,role,status_akun FROM users WHERE email=?");
$st->bind_param("s", $email); $st->execute();
$u = $st->get_result()->fetch_assoc();

if (!$u || !password_verify($pass, $u["password"])) respond(false, "Email atau kata sandi salah");
if ($u["status_akun"] !== "aktif") respond(false, "Akun nonaktif");
unset($u["password"]);
respond(true, "Login berhasil", $u);