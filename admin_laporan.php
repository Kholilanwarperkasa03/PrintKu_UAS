<?php
require "config.php";

$idAdmin = (int)($_GET["id_admin"] ?? 0);
requireAdmin($conn, $idAdmin);

$periode = $_GET["periode"] ?? "7";
$sampai  = date("Y-m-d");
switch ($periode) {
    case "hari":
        $dari = $sampai;
        break;
    case "30":
        $dari = date("Y-m-d", strtotime("-29 days"));
        break;
    case "bulan":
        $dari = date("Y-m-01");
        break;
    default:
        $periode = "7";
        $dari = date("Y-m-d", strtotime("-6 days"));
}

// Total omzet
$st = $conn->prepare("SELECT COALESCE(SUM(jumlah_bayar),0) FROM pembayaran
                      WHERE status_pembayaran='terkonfirmasi' AND DATE(tanggal_pembayaran) BETWEEN ? AND ?");
$st->bind_param("ss", $dari, $sampai);
$st->execute();
$omzet = (float)$st->get_result()->fetch_row()[0];

// Total pesanan dan pesanan selesai
$st = $conn->prepare("SELECT COUNT(*), COALESCE(SUM(status_pesanan='Selesai'),0) FROM pesanan
                      WHERE DATE(tanggal_pesanan) BETWEEN ? AND ?");
$st->bind_param("ss", $dari, $sampai);
$st->execute();
$p = $st->get_result()->fetch_row();
$totalPesanan   = (int)$p[0];
$pesananSelesai = (int)$p[1];

// Omzet harian (hari tanpa omzet tetap muncul dengan nilai 0)
$st = $conn->prepare("SELECT DATE(tanggal_pembayaran) AS tgl, SUM(jumlah_bayar) AS total
                      FROM pembayaran
                      WHERE status_pembayaran='terkonfirmasi' AND DATE(tanggal_pembayaran) BETWEEN ? AND ?
                      GROUP BY DATE(tanggal_pembayaran)");
$st->bind_param("ss", $dari, $sampai);
$st->execute();
$map = [];
foreach ($st->get_result()->fetch_all(MYSQLI_ASSOC) as $r) {
    $map[$r["tgl"]] = (float)$r["total"];
}
$harian = [];
for ($t = strtotime($dari); $t <= strtotime($sampai); $t = strtotime("+1 day", $t)) {
    $k = date("Y-m-d", $t);
    $harian[] = ["tanggal" => $k, "omzet" => $map[$k] ?? 0];
}

// Kontribusi per layanan
$st = $conn->prepare("SELECT l.nama_layanan, SUM(dp.subtotal) AS omzet
                      FROM detail_pesanan dp
                      JOIN layanan l ON l.id_layanan = dp.id_layanan
                      JOIN pembayaran b ON b.id_pesanan = dp.id_pesanan
                      WHERE b.status_pembayaran='terkonfirmasi' AND DATE(b.tanggal_pembayaran) BETWEEN ? AND ?
                      GROUP BY l.id_layanan, l.nama_layanan
                      ORDER BY omzet DESC");
$st->bind_param("ss", $dari, $sampai);
$st->execute();
$layanan = $st->get_result()->fetch_all(MYSQLI_ASSOC);
foreach ($layanan as &$row) $row["omzet"] = (float)$row["omzet"];
unset($row);

respond(true, "OK", [
    "periode"         => $periode,
    "dari"            => $dari,
    "sampai"          => $sampai,
    "omzet"           => $omzet,
    "total_pesanan"   => $totalPesanan,
    "pesanan_selesai" => $pesananSelesai,
    "harian"          => $harian,
    "layanan"         => $layanan
]);