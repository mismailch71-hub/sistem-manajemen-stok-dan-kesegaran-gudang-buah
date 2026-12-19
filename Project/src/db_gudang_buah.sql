-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: localhost:3306
-- Generation Time: Dec 19, 2026 at 08:13 AM
-- Server version: 8.4.3
-- PHP Version: 8.3.36

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_gudang_buah`
--

-- --------------------------------------------------------

--
-- Table structure for table `batch_buah`
--

CREATE TABLE `batch_buah` (
  `id_batch` varchar(20) NOT NULL,
  `id_jenis` int NOT NULL,
  `stok_kg` double NOT NULL DEFAULT '0',
  `harga_awal_per_kg` double NOT NULL DEFAULT '0',
  `harga_aktif_per_kg` double NOT NULL DEFAULT '0',
  `usia_hari` int NOT NULL DEFAULT '0',
  `level_kesegaran` int NOT NULL DEFAULT '5',
  `kesegaran_dan_kegunaan` varchar(120) NOT NULL,
  `tanggal_masuk` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Table structure for table `jenis_buah`
--

CREATE TABLE `jenis_buah` (
  `id_jenis` int NOT NULL,
  `nama_buah` varchar(50) NOT NULL,
  `kategori_daya_tahan` enum('TAHAN_LAMA','SEDANG','CEPAT_MATANG') NOT NULL,
  `susut_harga_per_hari` double NOT NULL DEFAULT '0',
  `umur_simpan_maks_hari` int NOT NULL DEFAULT '7'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Table structure for table `staf_gudang`
--

CREATE TABLE `staf_gudang` (
  `id_staf` int NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `dibuat_pada` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `staf_gudang`
--

INSERT INTO `staf_gudang` (`id_staf`, `username`, `password`, `nama_lengkap`, `dibuat_pada`) VALUES
(1, 'admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Operator Utama Gudang', '2026-12-14 19:31:33'),
(2, 'staf1', 'd55ed37faf535e9b24d7baa04173735b9565d3421d4fb672b18f2730e27fc5c8', 'Staf Operasional 1', '2026-12-14 19:31:33');

-- --------------------------------------------------------

--
-- Table structure for table `stok_keluar`
--

CREATE TABLE `stok_keluar` (
  `id_keluar` int NOT NULL,
  `id_transaksi` varchar(25) NOT NULL,
  `id_batch` varchar(20) NOT NULL,
  `id_staf` int NOT NULL,
  `jumlah_keluar_kg` double NOT NULL,
  `harga_per_kg` double NOT NULL,
  `total_keluar` double NOT NULL,
  `keterangan` varchar(150) DEFAULT 'Penjualan Reguler',
  `tanggal_keluar` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- --------------------------------------------------------

--
-- Table structure for table `transaksi_gudang`
--

CREATE TABLE `transaksi_gudang` (
  `id_transaksi` varchar(25) NOT NULL,
  `id_batch` varchar(20) NOT NULL,
  `id_staf` int NOT NULL,
  `jenis_transaksi` enum('MASUK','KELUAR') NOT NULL,
  `jumlah_kg` double NOT NULL,
  `harga_satuan` double NOT NULL,
  `total_nilai` double NOT NULL,
  `tanggal_transaksi` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `batch_buah`
--
ALTER TABLE `batch_buah`
  ADD PRIMARY KEY (`id_batch`),
  ADD KEY `fk_batch_jenis` (`id_jenis`);

--
-- Indexes for table `jenis_buah`
--
ALTER TABLE `jenis_buah`
  ADD PRIMARY KEY (`id_jenis`),
  ADD UNIQUE KEY `nama_buah` (`nama_buah`);

--
-- Indexes for table `staf_gudang`
--
ALTER TABLE `staf_gudang`
  ADD PRIMARY KEY (`id_staf`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `stok_keluar`
--
ALTER TABLE `stok_keluar`
  ADD PRIMARY KEY (`id_keluar`),
  ADD KEY `fk_keluar_trx` (`id_transaksi`),
  ADD KEY `fk_keluar_batch` (`id_batch`),
  ADD KEY `fk_keluar_staf` (`id_staf`);

--
-- Indexes for table `transaksi_gudang`
--
ALTER TABLE `transaksi_gudang`
  ADD PRIMARY KEY (`id_transaksi`),
  ADD KEY `fk_trx_batch` (`id_batch`),
  ADD KEY `fk_trx_staf` (`id_staf`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `jenis_buah`
--
ALTER TABLE `jenis_buah`
  MODIFY `id_jenis` int NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `staf_gudang`
--
ALTER TABLE `staf_gudang`
  MODIFY `id_staf` int NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `stok_keluar`
--
ALTER TABLE `stok_keluar`
  MODIFY `id_keluar` int NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `batch_buah`
--
ALTER TABLE `batch_buah`
  ADD CONSTRAINT `fk_batch_jenis` FOREIGN KEY (`id_jenis`) REFERENCES `jenis_buah` (`id_jenis`) ON DELETE RESTRICT ON UPDATE CASCADE;

--
-- Constraints for table `stok_keluar`
--
ALTER TABLE `stok_keluar`
  ADD CONSTRAINT `fk_keluar_batch` FOREIGN KEY (`id_batch`) REFERENCES `batch_buah` (`id_batch`) ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_keluar_staf` FOREIGN KEY (`id_staf`) REFERENCES `staf_gudang` (`id_staf`) ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_keluar_trx` FOREIGN KEY (`id_transaksi`) REFERENCES `transaksi_gudang` (`id_transaksi`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `transaksi_gudang`
--
ALTER TABLE `transaksi_gudang`
  ADD CONSTRAINT `fk_trx_batch` FOREIGN KEY (`id_batch`) REFERENCES `batch_buah` (`id_batch`) ON DELETE RESTRICT ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_trx_staf` FOREIGN KEY (`id_staf`) REFERENCES `staf_gudang` (`id_staf`) ON DELETE RESTRICT ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
