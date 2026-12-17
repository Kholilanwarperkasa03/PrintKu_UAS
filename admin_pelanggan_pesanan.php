<?php
require "config.php";

$idAdmin = (int)($_GET["id_admin"] ?? 0);
$idPel   = (int)($_GET["id_pelanggan"] ?? 0);
requireAdmin($conn, $idAdmin);

$sql = "SELECT p.id_pesanan, p.kode_pesanan, p.tanggal_pesanan, p.total_biaya, p.status_pesanan, u.nama,
          (SELECT dp.jumlah_halaman FROM detail_pesanan dp WHERE dp.id_pesanan = p.id_pesanan ORDER BY dp.id_detail LIMIT 1) AS jumlah_halaman,
          (SELECT dp.ukuran_kertas  FROM detail_pesanan dp WHERE dp.id_pesanan = p.id_pesanan ORDER BY dp.id_detail LIMIT 1) AS ukuran_kertas,
          (SELECT dp.jenis_cetak    FROM detail_pesanan dp WHERE dp.id_pesanan = p.id_pesanan ORDER BY dp.id_detail LIMIT 1) AS jenis_cetak,
          (SELECT GROUP_CONCAT(l.nama_layanan ORDER BY dp2.id_detail SEPARATOR ' + ')
             FROM detail_pesanan dp2 JOIN layanan l ON l.id_layanan = dp2.id_layanan
             WHERE dp2.id_pesanan = p.id_pesanan) AS layanan
        FROM pesanan p JOIN users u ON u.id_user = p.id_user
        WHERE p.id_user = ?
        ORDER BY p.tanggal_pesanan DESC, p.id_pesanan DESC";

$st = $conn->prepare($sql);
$st->bind_param("i", $idPel);
$st->execute();
respond(true, "OK", $st->get_result()->fetch_all(MYSQLI_ASSOC));