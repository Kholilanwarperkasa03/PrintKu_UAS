<?php
require "config.php";

$idAdmin = (int)($_GET["id_admin"] ?? 0);
requireAdmin($conn, $idAdmin);

$sql = "SELECT u.id_user, u.nama, u.email, u.no_telepon, u.status_akun,
          (SELECT COUNT(*) FROM pesanan p WHERE p.id_user = u.id_user) AS jumlah_pesanan
        FROM users u
        WHERE u.role = 'customer'
        ORDER BY u.nama";

respond(true, "OK", $conn->query($sql)->fetch_all(MYSQLI_ASSOC));