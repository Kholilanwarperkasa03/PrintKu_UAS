<?php
require "config.php";
bersihkanKedaluwarsa($conn);

$idAdmin = (int)($_GET["id_admin"] ?? 0);
requireAdmin($conn, $idAdmin);

$hari = date("Y-m-d");

$st = $conn->prepare("SELECT COALESCE(SUM(jumlah_bayar),0) AS omzet, COUNT(*) AS n
                      FROM pembayaran
                      WHERE status_pembayaran='terkonfirmasi' AND DATE(tanggal_pembayaran)=?");
$st->bind_param("s", $hari);
$st->execute();
$o = $st->get_result()->fetch_assoc();

$st = $conn->prepare("SELECT COUNT(*) FROM pesanan WHERE DATE(tanggal_pesanan)=?");
$st->bind_param("s", $hari);
$st->execute();
$hariIni = (int)$st->get_result()->fetch_row()[0];

$diproses = (int)$conn->query("SELECT COUNT(*) FROM pesanan WHERE status_pesanan='Diproses'")->fetch_row()[0];
$perluCek = (int)$conn->query("SELECT COUNT(*) FROM pesanan WHERE status_pesanan='Verifikasi'")->fetch_row()[0];

$terbaru = $conn->query("SELECT p.id_pesanan, p.kode_pesanan, p.tanggal_pesanan, p.total_biaya, p.status_pesanan, u.nama,
          (SELECT GROUP_CONCAT(l.nama_layanan ORDER BY dp.id_detail SEPARATOR ' + ')
             FROM detail_pesanan dp JOIN layanan l ON l.id_layanan = dp.id_layanan
             WHERE dp.id_pesanan = p.id_pesanan) AS layanan
        FROM pesanan p JOIN users u ON u.id_user = p.id_user
        ORDER BY p.tanggal_pesanan DESC, p.id_pesanan DESC LIMIT 3")->fetch_all(MYSQLI_ASSOC);

respond(true, "OK", [
    "omzet"                => (float)$o["omzet"],
    "jumlah_terkonfirmasi" => (int)$o["n"],
    "pesanan_hari_ini"     => $hariIni,
    "diproses"             => $diproses,
    "perlu_dicek"          => $perluCek,
    "terbaru"              => $terbaru
]);