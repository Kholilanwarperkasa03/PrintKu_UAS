<?php
header("Content-Type: application/json; charset=UTF-8");
date_default_timezone_set("Asia/Jakarta");
$conn = new mysqli("localhost", "root", "", "db_printku");
if ($conn->connect_error) {
    http_response_code(500);
    echo json_encode(["success"=>false,"message"=>"Koneksi DB gagal"]);
    exit;
}
$conn->set_charset("utf8mb4");

function respond($success, $message, $data = null) {
    echo json_encode(["success"=>$success,"message"=>$message,"data"=>$data]);
    exit;
}
function input() {
    return json_decode(file_get_contents("php://input"), true) ?? [];
}
function requireAdmin($conn, $idAdmin) {
    $st = $conn->prepare("SELECT id_user FROM users WHERE id_user=? AND role='admin' AND status_akun='aktif'");
    $st->bind_param("i", $idAdmin);
    $st->execute();
    if (!$st->get_result()->fetch_assoc()) respond(false, "Akses ditolak");
}

function bersihkanKedaluwarsa($conn) {
    $batasBaru  = date("Y-m-d H:i:s", time() - 3 * 3600);   // belum pernah kirim bukti
    $batasUlang = date("Y-m-d H:i:s", time() - 24 * 3600);  // bukti ditolak, belum unggah ulang

    $st = $conn->prepare("SELECT p.id_pesanan
                          FROM pesanan p
                          LEFT JOIN pembayaran b ON b.id_pesanan = p.id_pesanan
                          WHERE p.status_pesanan = 'Menunggu Bayar'
                            AND ( (b.id_pembayaran IS NULL AND p.tanggal_pesanan < ?)
                               OR (b.status_pembayaran = 'ditolak' AND b.tanggal_pembayaran < ?) )");
    $st->bind_param("ss", $batasBaru, $batasUlang);
    $st->execute();
    $daftar = $st->get_result()->fetch_all(MYSQLI_ASSOC);
    if (!$daftar) return;

    $now = date("Y-m-d H:i:s");
    foreach ($daftar as $r) {
        $id = (int)$r["id_pesanan"];

        $u = $conn->prepare("UPDATE pesanan SET status_pesanan='Ditolak'
                             WHERE id_pesanan=? AND status_pesanan='Menunggu Bayar'");
        $u->bind_param("i", $id);
        $u->execute();

        if ($u->affected_rows === 1) {
            $h = $conn->prepare("INSERT INTO riwayat_status (id_pesanan, status, waktu_update) VALUES (?, 'Ditolak', ?)");
            $h->bind_param("is", $id, $now);
            $h->execute();
        }
    }
}