<?php
require "config.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") respond(false, "Metode harus POST");
if (empty($_POST) && empty($_FILES)) {
    respond(false, "Data tidak terkirim. Cek upload_max_filesize dan post_max_size di php.ini");
}

$idUser  = (int)($_POST["id_user"] ?? 0);
$idCetak = (int)($_POST["id_layanan_cetak"] ?? 0);
$idJilid = (int)($_POST["id_layanan_jilid"] ?? 0);
$ukuran  = $_POST["ukuran_kertas"] ?? "";
$jenis   = $_POST["jenis_cetak"] ?? "";
$sisi    = $_POST["sisi_cetak"] ?? "";
$halaman = (int)($_POST["jumlah_halaman"] ?? 0);
$salinan = (int)($_POST["jumlah_salinan"] ?? 0);
$catatan = trim($_POST["catatan"] ?? "");

if (!in_array($ukuran, ["A4", "F4", "A3"], true)) respond(false, "Ukuran kertas tidak valid");
if (!in_array($jenis, ["Hitam putih", "Warna"], true)) respond(false, "Mode warna tidak valid");
if (!in_array($sisi, ["Satu sisi", "Bolak-balik"], true)) respond(false, "Sisi cetak tidak valid");
if ($halaman < 1 || $halaman > 1000) respond(false, "Jumlah halaman tidak valid");
if ($salinan < 1 || $salinan > 99) respond(false, "Jumlah salinan tidak valid");
if (mb_strlen($catatan) > 500) $catatan = mb_substr($catatan, 0, 500);
if ($catatan === "") $catatan = null;

// Akun harus customer yang aktif
$st = $conn->prepare("SELECT role, status_akun FROM users WHERE id_user=?");
$st->bind_param("i", $idUser);
$st->execute();
$u = $st->get_result()->fetch_assoc();
if (!$u || $u["role"] !== "customer" || $u["status_akun"] !== "aktif") {
    respond(false, "Akun tidak dapat membuat pesanan");
}

// Harga selalu diambil dari database
function ambilLayanan($conn, $id) {
    $st = $conn->prepare("SELECT id_layanan, harga FROM layanan WHERE id_layanan=? AND status='aktif'");
    $st->bind_param("i", $id);
    $st->execute();
    return $st->get_result()->fetch_assoc();
}
$lc = ambilLayanan($conn, $idCetak);
if (!$lc) respond(false, "Layanan cetak tidak tersedia");
$lj = null;
if ($idJilid > 0) {
    $lj = ambilLayanan($conn, $idJilid);
    if (!$lj) respond(false, "Layanan jilid tidak tersedia");
}

// Validasi file
if (!isset($_FILES["dokumen"]) || $_FILES["dokumen"]["error"] !== UPLOAD_ERR_OK) {
    respond(false, "File dokumen gagal diunggah");
}
$f = $_FILES["dokumen"];
$ext = strtolower(pathinfo($f["name"], PATHINFO_EXTENSION));
if (!in_array($ext, ["pdf", "doc", "docx"], true)) respond(false, "Format file harus PDF, DOC, atau DOCX");
if ($f["size"] > 20 * 1024 * 1024) respond(false, "Ukuran file maksimal 20 MB");

$subCetak = $lc["harga"] * $halaman * $salinan;
$subJilid = $lj ? $lj["harga"] * $salinan : 0;
$total    = $subCetak + $subJilid;

// Perkiraan selesai: 3 jam dari sekarang, di dalam jam buka 08.00-20.00
function hitungEstimasi() {
    $t = time() + 3 * 3600;
    $jam = (int)date("G", $t);
    $tgl = date("Y-m-d", $t);
    if ($jam < 8) return "$tgl 10:00:00";
    if ($jam >= 20) return date("Y-m-d", strtotime("$tgl +1 day")) . " 10:00:00";
    return date("Y-m-d H:i:s", $t);
}

$dir = __DIR__ . "/uploads";
if (!is_dir($dir)) mkdir($dir, 0775, true);

$lokasi = null;
$conn->begin_transaction();
try {
    $now = date("Y-m-d H:i:s");
    $hariIni = date("Y-m-d");
    $est = hitungEstimasi();

    // Kode pesanan: PK-DDMM-NNN (contoh PK-0312-001)
    $count = (int)$conn->query("SELECT COUNT(*) FROM pesanan WHERE DATE(tanggal_pesanan)='$hariIni'")->fetch_row()[0];
    $st = $conn->prepare("INSERT INTO pesanan (id_user,kode_pesanan,tanggal_pesanan,total_biaya,status_pesanan,perkiraan_selesai,catatan) VALUES (?,?,?,?,'Menunggu Bayar',?,?)");
    $idPesanan = 0;
    $kode = "";
    for ($i = 1; $i <= 5 && !$idPesanan; $i++) {
        $kode = sprintf("PK-%s-%03d", date("dm"), $count + $i);
        try {
            $st->bind_param("issdss", $idUser, $kode, $now, $total, $est, $catatan);
            $st->execute();
            $idPesanan = $conn->insert_id;
        } catch (mysqli_sql_exception $e) {
            if ($e->getCode() != 1062) throw $e; // 1062 = kode kembar, coba nomor berikutnya
        }
    }
    if (!$idPesanan) throw new Exception("Gagal membuat kode pesanan");

    // Baris detail: cetak
    $idL = (int)$lc["id_layanan"];
    $st = $conn->prepare("INSERT INTO detail_pesanan (id_pesanan,id_layanan,ukuran_kertas,jenis_cetak,sisi_cetak,jumlah_halaman,jumlah_salinan,subtotal) VALUES (?,?,?,?,?,?,?,?)");
    $st->bind_param("iisssiid", $idPesanan, $idL, $ukuran, $jenis, $sisi, $halaman, $salinan, $subCetak);
    $st->execute();

    // Baris detail: jilid (kalau dipilih)
    if ($lj) {
        $idJ = (int)$lj["id_layanan"];
        $st = $conn->prepare("INSERT INTO detail_pesanan (id_pesanan,id_layanan,jumlah_halaman,jumlah_salinan,subtotal) VALUES (?,?,1,?,?)");
        $st->bind_param("iiid", $idPesanan, $idJ, $salinan, $subJilid);
        $st->execute();
    }

    // Simpan file dengan nama acak
    $namaDisk = $kode . "_" . bin2hex(random_bytes(8)) . "." . $ext;
    $lokasi = $dir . "/" . $namaDisk;
    if (!move_uploaded_file($f["tmp_name"], $lokasi)) throw new Exception("Gagal menyimpan file");

    $namaAsli = mb_substr(basename($f["name"]), 0, 255);
    $rel = "uploads/" . $namaDisk;
    $ukFile = (int)$f["size"];
    $st = $conn->prepare("INSERT INTO dokumen (id_pesanan,nama_file,format_file,ukuran_file,lokasi_file,tanggal_upload) VALUES (?,?,?,?,?,?)");
    $st->bind_param("ississ", $idPesanan, $namaAsli, $ext, $ukFile, $rel, $now);
    $st->execute();

    // Riwayat status pertama
    $st = $conn->prepare("INSERT INTO riwayat_status (id_pesanan,status,waktu_update) VALUES (?, 'Menunggu Bayar', ?)");
    $st->bind_param("is", $idPesanan, $now);
    $st->execute();

    $conn->commit();
    respond(true, "Pesanan berhasil dibuat", [
        "id_pesanan"        => $idPesanan,
        "kode_pesanan"      => $kode,
        "total_biaya"       => $total,
        "tanggal_pesanan"   => $now,
        "perkiraan_selesai" => $est
    ]);
} catch (Throwable $e) {
    $conn->rollback();
    if ($lokasi && file_exists($lokasi)) unlink($lokasi);
    respond(false, "Gagal membuat pesanan: " . $e->getMessage());
}