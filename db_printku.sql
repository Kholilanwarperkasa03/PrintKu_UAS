-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 17 Des 2026 pada 11.33
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_printku`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `detail_pesanan`
--

CREATE TABLE `detail_pesanan` (
  `id_detail` int(11) NOT NULL,
  `id_pesanan` int(11) NOT NULL,
  `id_layanan` int(11) NOT NULL,
  `ukuran_kertas` varchar(30) DEFAULT NULL,
  `jenis_cetak` varchar(30) DEFAULT NULL,
  `sisi_cetak` varchar(30) DEFAULT NULL,
  `jumlah_halaman` int(11) NOT NULL DEFAULT 1,
  `jumlah_salinan` int(11) NOT NULL DEFAULT 1,
  `subtotal` decimal(12,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `detail_pesanan`
--

INSERT INTO `detail_pesanan` (`id_detail`, `id_pesanan`, `id_layanan`, `ukuran_kertas`, `jenis_cetak`, `sisi_cetak`, `jumlah_halaman`, `jumlah_salinan`, `subtotal`) VALUES
(1, 1, 1, 'A4', 'Hitam putih', 'Satu sisi', 25, 1, 12500.00),
(2, 1, 4, NULL, NULL, NULL, 1, 1, 5000.00),
(3, 2, 1, 'A4', 'Hitam putih', 'Satu sisi', 20, 1, 10000.00),
(4, 3, 1, 'A4', 'Hitam putih', 'Satu sisi', 79, 1, 39500.00),
(5, 3, 4, NULL, NULL, NULL, 1, 1, 5000.00),
(6, 4, 1, 'A4', 'Hitam putih', 'Satu sisi', 20, 1, 10000.00),
(7, 4, 4, NULL, NULL, NULL, 1, 1, 5000.00);

-- --------------------------------------------------------

--
-- Struktur dari tabel `dokumen`
--

CREATE TABLE `dokumen` (
  `id_dokumen` int(11) NOT NULL,
  `id_pesanan` int(11) NOT NULL,
  `nama_file` varchar(255) NOT NULL,
  `format_file` varchar(20) DEFAULT NULL,
  `ukuran_file` int(11) DEFAULT NULL,
  `lokasi_file` varchar(255) NOT NULL,
  `tanggal_upload` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `dokumen`
--

INSERT INTO `dokumen` (`id_dokumen`, `id_pesanan`, `nama_file`, `format_file`, `ukuran_file`, `lokasi_file`, `tanggal_upload`) VALUES
(1, 1, 'Untitled.pdf', 'pdf', 2797713, 'uploads/PK-0312-001_5578e663818ce66c.pdf', '2026-12-03 15:58:48'),
(2, 2, 'Laporan Perancangan Aplikasi PrintKu.docx', 'docx', 2225379, 'uploads/PK-0312-002_278d429b078a7005.docx', '2026-12-03 16:06:37'),
(3, 3, 'Materi_COSO_Framework_Modul_Belajar.pdf', 'pdf', 191348, 'uploads/PK-0712-001_28afbc29a61a03c0.pdf', '2026-12-07 14:53:47'),
(4, 4, 'Artikel_Ilmiah_2459201019_5B_revisi3.pdf', 'pdf', 2300390, 'uploads/PK-1712-001_062d512256f062b2.pdf', '2026-12-17 15:46:41');

-- --------------------------------------------------------

--
-- Struktur dari tabel `layanan`
--

CREATE TABLE `layanan` (
  `id_layanan` int(11) NOT NULL,
  `nama_layanan` varchar(100) NOT NULL,
  `kategori` varchar(50) DEFAULT NULL,
  `ukuran_kertas` varchar(20) DEFAULT NULL,
  `jenis_kertas` varchar(50) DEFAULT NULL,
  `deskripsi` text DEFAULT NULL,
  `harga` decimal(12,2) NOT NULL,
  `satuan` varchar(30) DEFAULT NULL,
  `status` enum('aktif','nonaktif') NOT NULL DEFAULT 'aktif'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `layanan`
--

INSERT INTO `layanan` (`id_layanan`, `nama_layanan`, `kategori`, `ukuran_kertas`, `jenis_kertas`, `deskripsi`, `harga`, `satuan`, `status`) VALUES
(1, 'Print hitam putih', 'Cetak dokumen', 'A4', 'HVS 80 gsm', 'Cetak dokumen hitam putih yang tajam dan rapi. Cocok untuk tugas dan laporan.', 500.00, 'halaman', 'aktif'),
(2, 'Print warna', 'Cetak dokumen', 'A4', 'HVS 80 gsm', 'Cetak warna tajam untuk portofolio dan presentasi.', 1500.00, 'halaman', 'aktif'),
(3, 'Fotokopi', 'Fotokopi', 'A4', 'HVS 80 gsm', 'Fotokopi satu sisi.', 300.00, 'lembar', 'aktif'),
(4, 'Penjilidan spiral', 'Penjilidan', NULL, 'Sampul bening', 'Jilid spiral dengan sampul bening.', 5000.00, 'dokumen', 'aktif');

-- --------------------------------------------------------

--
-- Struktur dari tabel `pembayaran`
--

CREATE TABLE `pembayaran` (
  `id_pembayaran` int(11) NOT NULL,
  `id_pesanan` int(11) NOT NULL,
  `id_admin` int(11) DEFAULT NULL,
  `tanggal_pembayaran` datetime DEFAULT current_timestamp(),
  `jumlah_bayar` decimal(12,2) NOT NULL,
  `bukti_pembayaran` varchar(255) DEFAULT NULL,
  `status_pembayaran` enum('menunggu','terkonfirmasi','ditolak') NOT NULL DEFAULT 'menunggu',
  `alasan_penolakan` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `pembayaran`
--

INSERT INTO `pembayaran` (`id_pembayaran`, `id_pesanan`, `id_admin`, `tanggal_pembayaran`, `jumlah_bayar`, `bukti_pembayaran`, `status_pembayaran`, `alasan_penolakan`) VALUES
(1, 2, 1, '2026-12-03 16:07:13', 10000.00, 'uploads/bukti/PK-0312-002_a61e874a4784ca63.jpg', 'terkonfirmasi', NULL),
(2, 3, 1, '2026-12-07 14:54:04', 44500.00, 'uploads/bukti/PK-0712-001_efd0f469e2bc3f2c.jpg', 'terkonfirmasi', NULL),
(3, 4, 1, '2026-12-17 15:47:46', 15000.00, 'uploads/bukti/PK-1712-001_4d5b22fce2dcc36d.jpg', 'terkonfirmasi', NULL);

-- --------------------------------------------------------

--
-- Struktur dari tabel `pesanan`
--

CREATE TABLE `pesanan` (
  `id_pesanan` int(11) NOT NULL,
  `id_user` int(11) NOT NULL,
  `kode_pesanan` varchar(20) NOT NULL,
  `tanggal_pesanan` datetime DEFAULT current_timestamp(),
  `total_biaya` decimal(12,2) NOT NULL DEFAULT 0.00,
  `status_pesanan` enum('Menunggu Bayar','Verifikasi','Diproses','Siap Diambil','Selesai','Ditolak') NOT NULL DEFAULT 'Menunggu Bayar',
  `perkiraan_selesai` datetime DEFAULT NULL,
  `catatan` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `pesanan`
--

INSERT INTO `pesanan` (`id_pesanan`, `id_user`, `kode_pesanan`, `tanggal_pesanan`, `total_biaya`, `status_pesanan`, `perkiraan_selesai`, `catatan`) VALUES
(1, 2, 'PK-0312-001', '2026-12-03 15:58:48', 17500.00, 'Selesai', '2026-12-03 18:58:48', NULL),
(2, 2, 'PK-0312-002', '2026-12-03 16:06:37', 10000.00, 'Selesai', '2026-12-03 19:06:37', NULL),
(3, 2, 'PK-0712-001', '2026-12-07 14:53:47', 44500.00, 'Selesai', '2026-12-07 17:53:47', NULL),
(4, 3, 'PK-1712-001', '2026-12-17 15:46:41', 15000.00, 'Siap Diambil', '2026-12-17 18:46:41', NULL);

-- --------------------------------------------------------

--
-- Struktur dari tabel `riwayat_status`
--

CREATE TABLE `riwayat_status` (
  `id_riwayat` int(11) NOT NULL,
  `id_pesanan` int(11) NOT NULL,
  `status` varchar(30) NOT NULL,
  `waktu_update` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `riwayat_status`
--

INSERT INTO `riwayat_status` (`id_riwayat`, `id_pesanan`, `status`, `waktu_update`) VALUES
(1, 1, 'Menunggu Bayar', '2026-12-03 15:58:48'),
(2, 2, 'Menunggu Bayar', '2026-12-03 16:06:37'),
(3, 2, 'Verifikasi', '2026-12-03 16:07:13'),
(4, 1, 'Diproses', '2026-12-03 16:21:25'),
(5, 2, 'Diproses', '2026-12-03 16:41:08'),
(6, 2, 'Siap Diambil', '2026-12-03 16:41:24'),
(7, 2, 'Selesai', '2026-12-03 16:41:28'),
(8, 1, 'Siap Diambil', '2026-12-07 14:50:49'),
(9, 1, 'Selesai', '2026-12-07 14:50:54'),
(10, 3, 'Menunggu Bayar', '2026-12-07 14:53:47'),
(11, 3, 'Verifikasi', '2026-12-07 14:54:04'),
(12, 3, 'Diproses', '2026-12-07 15:09:40'),
(13, 3, 'Siap Diambil', '2026-12-07 15:09:45'),
(14, 3, 'Selesai', '2026-12-07 15:09:46'),
(15, 4, 'Menunggu Bayar', '2026-12-17 15:46:41'),
(16, 4, 'Verifikasi', '2026-12-17 15:47:46'),
(17, 4, 'Diproses', '2026-12-17 15:50:49'),
(18, 4, 'Siap Diambil', '2026-12-17 15:51:41');

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id_user` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `no_telepon` varchar(15) DEFAULT NULL,
  `alamat` text DEFAULT NULL,
  `role` enum('admin','customer') NOT NULL DEFAULT 'customer',
  `status_akun` enum('aktif','nonaktif') NOT NULL DEFAULT 'aktif',
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id_user`, `nama`, `email`, `password`, `no_telepon`, `alamat`, `role`, `status_akun`, `created_at`) VALUES
(1, 'Admin Printku', 'admin@printku.id', '$2y$10$nuwziUjNanjk4JG4oXMcPe9YGCD22EgKzJ6POx5NYlPKzalML1Hsi', '089512345678', NULL, 'admin', 'aktif', '2026-12-02 17:01:51'),
(2, 'Kholil Anwar', 'kholilanwar@gmail.com', '$2y$10$Jaoex3iVbiKrbGLTe3csq.o4TxmnD1Ee8HILcrBM2nZA8f9an/Sue', '089523456789', 'Jl. Mangga Besar', 'customer', 'aktif', '2026-12-02 17:03:57'),
(3, 'Anwar Perkasa', 'anwar@gmail.com', '$2y$10$cOinMTwJyiggzpnZ4Kcsluu7HuuvnxTB.pN1apNaIzXlOXF4uNsoG', '08952345678910', NULL, 'customer', 'aktif', '2026-12-17 15:34:42');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `detail_pesanan`
--
ALTER TABLE `detail_pesanan`
  ADD PRIMARY KEY (`id_detail`),
  ADD KEY `fk_detail_pesanan` (`id_pesanan`),
  ADD KEY `fk_detail_layanan` (`id_layanan`);

--
-- Indeks untuk tabel `dokumen`
--
ALTER TABLE `dokumen`
  ADD PRIMARY KEY (`id_dokumen`),
  ADD UNIQUE KEY `id_pesanan` (`id_pesanan`);

--
-- Indeks untuk tabel `layanan`
--
ALTER TABLE `layanan`
  ADD PRIMARY KEY (`id_layanan`);

--
-- Indeks untuk tabel `pembayaran`
--
ALTER TABLE `pembayaran`
  ADD PRIMARY KEY (`id_pembayaran`),
  ADD UNIQUE KEY `id_pesanan` (`id_pesanan`),
  ADD KEY `fk_pembayaran_admin` (`id_admin`);

--
-- Indeks untuk tabel `pesanan`
--
ALTER TABLE `pesanan`
  ADD PRIMARY KEY (`id_pesanan`),
  ADD UNIQUE KEY `kode_pesanan` (`kode_pesanan`),
  ADD KEY `fk_pesanan_user` (`id_user`);

--
-- Indeks untuk tabel `riwayat_status`
--
ALTER TABLE `riwayat_status`
  ADD PRIMARY KEY (`id_riwayat`),
  ADD KEY `fk_riwayat_pesanan` (`id_pesanan`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id_user`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `detail_pesanan`
--
ALTER TABLE `detail_pesanan`
  MODIFY `id_detail` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT untuk tabel `dokumen`
--
ALTER TABLE `dokumen`
  MODIFY `id_dokumen` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT untuk tabel `layanan`
--
ALTER TABLE `layanan`
  MODIFY `id_layanan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT untuk tabel `pembayaran`
--
ALTER TABLE `pembayaran`
  MODIFY `id_pembayaran` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT untuk tabel `pesanan`
--
ALTER TABLE `pesanan`
  MODIFY `id_pesanan` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT untuk tabel `riwayat_status`
--
ALTER TABLE `riwayat_status`
  MODIFY `id_riwayat` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id_user` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `detail_pesanan`
--
ALTER TABLE `detail_pesanan`
  ADD CONSTRAINT `fk_detail_layanan` FOREIGN KEY (`id_layanan`) REFERENCES `layanan` (`id_layanan`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_detail_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `dokumen`
--
ALTER TABLE `dokumen`
  ADD CONSTRAINT `fk_dokumen_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `pembayaran`
--
ALTER TABLE `pembayaran`
  ADD CONSTRAINT `fk_pembayaran_admin` FOREIGN KEY (`id_admin`) REFERENCES `users` (`id_user`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_pembayaran_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `pesanan`
--
ALTER TABLE `pesanan`
  ADD CONSTRAINT `fk_pesanan_user` FOREIGN KEY (`id_user`) REFERENCES `users` (`id_user`) ON UPDATE CASCADE;

--
-- Ketidakleluasaan untuk tabel `riwayat_status`
--
ALTER TABLE `riwayat_status`
  ADD CONSTRAINT `fk_riwayat_pesanan` FOREIGN KEY (`id_pesanan`) REFERENCES `pesanan` (`id_pesanan`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
