package praktikum7.dao;

import praktikum7.db.Koneksi;
import praktikum7.model.Buku;
import praktikum7.model.Pelanggan;
import praktikum7.model.Penjualan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PenjualanDAO {

    public List<Penjualan> getAll() throws SQLException {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.penjualan_id, p.jumlah, p.total_harga, p.tanggal, "
                + "pl.pelanggan_id, pl.nama, pl.email, pl.telepon, "
                + "b.buku_id, b.judul, b.penulis, b.harga, b.stok "
                + "FROM penjualan p "
                + "JOIN pelanggan pl ON p.pelanggan_id = pl.pelanggan_id "
                + "JOIN buku b ON p.buku_id = b.buku_id "
                + "ORDER BY p.penjualan_id";
        try (Connection c = Koneksi.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Pelanggan pel = new Pelanggan(
                        rs.getInt("pelanggan_id"), rs.getString("nama"),
                        rs.getString("email"), rs.getString("telepon"));
                Buku buku = new Buku(
                        rs.getInt("buku_id"), rs.getString("judul"),
                        rs.getString("penulis"), rs.getDouble("harga"), rs.getInt("stok"));
                list.add(new Penjualan(
                        rs.getInt("penjualan_id"),
                        rs.getInt("jumlah"),
                        rs.getDouble("total_harga"),
                        rs.getDate("tanggal").toLocalDate(),
                        pel, buku));
            }
        }
        return list;
    }

    public void insert(Penjualan p) throws SQLException {
        String sql = "INSERT INTO penjualan (jumlah, total_harga, tanggal, pelanggan_id, buku_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getJumlah());
            ps.setDouble(2, p.getTotalHarga());
            ps.setDate(3, Date.valueOf(p.getTanggal()));
            ps.setInt(4, p.getPelanggan().getPelangganId());
            ps.setInt(5, p.getBuku().getBukuId());
            ps.executeUpdate();
        }
    }

    public void update(Penjualan p) throws SQLException {
        String sql = "UPDATE penjualan SET jumlah=?, total_harga=?, tanggal=?, "
                + "pelanggan_id=?, buku_id=? WHERE penjualan_id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getJumlah());
            ps.setDouble(2, p.getTotalHarga());
            ps.setDate(3, Date.valueOf(p.getTanggal()));
            ps.setInt(4, p.getPelanggan().getPelangganId());
            ps.setInt(5, p.getBuku().getBukuId());
            ps.setInt(6, p.getPenjualanId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM penjualan WHERE penjualan_id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
