<?php
require "config.php";

$idAdmin = (int)($_GET["id_admin"] ?? 0);
requireAdmin($conn, $idAdmin);

$r = $conn->query("SELECT id_layanan, nama_layanan, kategori, ukuran_kertas, jenis_kertas,
                          deskripsi, harga, satuan, status
                   FROM layanan ORDER BY id_layanan");
respond(true, "OK", $r->fetch_all(MYSQLI_ASSOC));