CREATE DATABASE IF NOT EXISTS db_toko_buku;
USE db_toko_buku;

CREATE TABLE IF NOT EXISTS pelanggan (
    pelanggan_id INT AUTO_INCREMENT PRIMARY KEY,
    nama         VARCHAR(100) NOT NULL,
    email        VARCHAR(100),
    telepon      VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS buku (
    buku_id  INT AUTO_INCREMENT PRIMARY KEY,
    judul    VARCHAR(150) NOT NULL,
    penulis  VARCHAR(100),
    harga    DOUBLE NOT NULL,
    stok     INT NOT NULL
);

CREATE TABLE IF NOT EXISTS penjualan (
    penjualan_id INT AUTO_INCREMENT PRIMARY KEY,
    jumlah       INT NOT NULL,
    total_harga  DOUBLE NOT NULL,
    tanggal      DATE NOT NULL,
    pelanggan_id INT NOT NULL,
    buku_id      INT NOT NULL,
    FOREIGN KEY (pelanggan_id) REFERENCES pelanggan(pelanggan_id) ON DELETE CASCADE,
    FOREIGN KEY (buku_id)      REFERENCES buku(buku_id)           ON DELETE CASCADE
);
