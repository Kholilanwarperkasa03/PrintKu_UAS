<?php
require "config.php";
bersihkanKedaluwarsa($conn);

$idUser = (int)($_GET["id_user"] ?? 0);
if ($idUser <= 0) respond(false, "id_user tidak valid");

$sql = "SELECT p.id_pesanan, p.kode_pesanan, p.tanggal_pesanan, p.total_biaya, p.status_pesanan,
          (SELECT d.nama_file FROM dokumen d WHERE d.id_pesanan = p.id_pesanan LIMIT 1) AS nama_file,
          (SELECT dp.jumlah_halaman FROM detail_pesanan dp WHERE dp.id_pesanan = p.id_pesanan
             ORDER BY dp.id_detail LIMIT 1) AS jumlah_halaman,
          (SELECT GROUP_CONCAT(l.nama_layanan ORDER BY dp2.id_detail SEPARATOR ' + ')
             FROM detail_pesanan dp2 JOIN layanan l ON l.id_layanan = dp2.id_layanan
             WHERE dp2.id_pesanan = p.id_pesanan) AS layanan
        FROM pesanan p
        WHERE p.id_user = ?
        ORDER BY p.tanggal_pesanan DESC, p.id_pesanan DESC";

$st = $conn->prepare($sql);
$st->bind_param("i", $idUser);
$st->execute();
respond(true, "OK", $st->get_result()->fetch_all(MYSQLI_ASSOC));