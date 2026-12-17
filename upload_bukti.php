<?php
require "config.php";
bersihkanKedaluwarsa($conn);

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");
if (empty($_POST) && empty($_FILES)) {
    respond(false, "Data tidak terkirim. Cek upload_max_filesize dan post_max_size di php.ini");
}

$idUser    = (int)($_POST["id_user"] ?? 0);
$idPesanan = (int)($_POST["id_pesanan"] ?? 0);

if (!isset($_FILES["bukti"]) || $_FILES["bukti"]["error"] !== UPLOAD_ERR_OK) {
    respond(false, "File bukti gagal diunggah");
}
$f = $_FILES["bukti"];
if ($f["size"] > 5 * 1024 * 1024) respond(false, "Ukuran bukti maksimal 5 MB");

// Jenis file dicek dari isinya, bukan dari nama
$finfo  = new finfo(FILEINFO_MIME_TYPE);
$mime   = $finfo->file($f["tmp_name"]);
$extMap = ["image/jpeg" => "jpg", "image/png" => "png", "application/pdf" => "pdf"];
if (!isset($extMap[$mime])) respond(false, "Format bukti harus JPG, PNG, atau PDF");
$ext = $extMap[$mime];

// Pesanan harus milik user yang login
$st = $conn->prepare("SELECT p.id_pesanan, p.kode_pesanan, p.total_biaya, p.status_pesanan
                      FROM pesanan p JOIN users u ON u.id_user = p.id_user
                      WHERE p.id_pesanan=? AND p.id_user=? AND u.status_akun='aktif'");
$st->bind_param("ii", $idPesanan, $idUser);
$st->execute();
$pes = $st->get_result()->fetch_assoc();
if (!$pes) respond(false, "Pesanan tidak ditemukan");

if ($pes["status_pesanan"] === "Verifikasi") respond(false, "Bukti sudah dikirim, menunggu verifikasi admin");
if ($pes["status_pesanan"] !== "Menunggu Bayar") respond(false, "Pesanan ini tidak dapat dibayar (status: " . $pes["status_pesanan"] . ")");

// Pembayaran sebelumnya (kalau pernah ditolak, kita perbarui barisnya)
$st = $conn->prepare("SELECT id_pembayaran, bukti_pembayaran FROM pembayaran WHERE id_pesanan=?");
$st->bind_param("i", $idPesanan);
$st->execute();
$lama = $st->get_result()->fetch_assoc();

$dir = __DIR__ . "/uploads/bukti";
if (!is_dir($dir)) mkdir($dir, 0775, true);

$namaDisk = $pes["kode_pesanan"] . "_" . bin2hex(random_bytes(8)) . "." . $ext;
$lokasi   = $dir . "/" . $namaDisk;
$rel      = "uploads/bukti/" . $namaDisk;
$jumlah   = (float)$pes["total_biaya"];
$now      = date("Y-m-d H:i:s");

if (!move_uploaded_file($f["tmp_name"], $lokasi)) respond(false, "Gagal menyimpan file bukti");

$conn->begin_transaction();
try {
    if ($lama) {
        $idBayar = (int)$lama["id_pembayaran"];
        $st = $conn->prepare("UPDATE pembayaran SET tanggal_pembayaran=?, jumlah_bayar=?, bukti_pembayaran=?,
                              status_pembayaran='menunggu', alasan_penolakan=NULL, id_admin=NULL
                              WHERE id_pembayaran=?");
        $st->bind_param("sdsi", $now, $jumlah, $rel, $idBayar);
    } else {
        $st = $conn->prepare("INSERT INTO pembayaran (id_pesanan, tanggal_pembayaran, jumlah_bayar, bukti_pembayaran, status_pembayaran)
                              VALUES (?,?,?,?, 'menunggu')");
        $st->bind_param("isds", $idPesanan, $now, $jumlah, $rel);
    }
    $st->execute();

    $st = $conn->prepare("UPDATE pesanan SET status_pesanan='Verifikasi' WHERE id_pesanan=?");
    $st->bind_param("i", $idPesanan);
    $st->execute();

    $st = $conn->prepare("INSERT INTO riwayat_status (id_pesanan, status, waktu_update) VALUES (?, 'Verifikasi', ?)");
    $st->bind_param("is", $idPesanan, $now);
    $st->execute();

    $conn->commit();

    // Hapus bukti lama (kalau ini unggah ulang setelah ditolak)
    if ($lama && !empty($lama["bukti_pembayaran"])) {
        $lamaFile = __DIR__ . "/" . $lama["bukti_pembayaran"];
        if (is_file($lamaFile)) unlink($lamaFile);
    }

    respond(true, "Bukti pembayaran terkirim", [
        "kode_pesanan" => $pes["kode_pesanan"],
        "status"       => "Verifikasi"
    ]);
} catch (Throwable $e) {
    $conn->rollback();
    if (is_file($lokasi)) unlink($lokasi);
    respond(false, "Gagal menyimpan pembayaran: " . $e->getMessage());
}