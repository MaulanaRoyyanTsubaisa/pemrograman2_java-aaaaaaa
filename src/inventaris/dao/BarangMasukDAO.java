package inventaris.dao;

import inventaris.koneksi.Koneksi;
import inventaris.model.BarangMasuk;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses database tabel barang_masuk. Setiap simpan/ubah/hapus juga menyesuaikan
 * stok di tabel barang, sehingga dijalankan dalam satu transaksi (commit/rollback).
 */
public class BarangMasukDAO implements CrudDAO<BarangMasuk> {

    @Override
    public List<BarangMasuk> cari(String kataKunci) throws SQLException {
        String pola = CrudDAO.pola(kataKunci);
        List<BarangMasuk> hasil = new ArrayList<>();
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "SELECT m.id_masuk, m.tanggal_masuk, m.id_barang, b.nama_barang, "
                + "       m.id_supplier, s.nama_supplier, m.jumlah, m.id_user, u.nama_user "
                + "FROM barang_masuk m "
                + "JOIN barang b   ON b.id_barang   = m.id_barang "
                + "JOIN supplier s ON s.id_supplier = m.id_supplier "
                + "JOIN `user` u   ON u.id_user     = m.id_user "
                + "WHERE b.nama_barang LIKE ? OR s.nama_supplier LIKE ? "
                + "   OR u.nama_user LIKE ? OR m.tanggal_masuk LIKE ? "
                + "ORDER BY m.tanggal_masuk DESC, m.id_masuk DESC")) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BarangMasuk m = new BarangMasuk();
                    m.setId(rs.getInt("id_masuk"));
                    m.setTanggal(rs.getDate("tanggal_masuk").toLocalDate());
                    m.setIdBarang(rs.getInt("id_barang"));
                    m.setNamaBarang(rs.getString("nama_barang"));
                    m.setIdSupplier(rs.getInt("id_supplier"));
                    m.setNamaSupplier(rs.getString("nama_supplier"));
                    m.setJumlah(rs.getInt("jumlah"));
                    m.setIdUser(rs.getInt("id_user"));
                    m.setNamaUser(rs.getString("nama_user"));
                    hasil.add(m);
                }
            }
        }
        return hasil;
    }

    @Override
    public void simpan(BarangMasuk m) throws SQLException {
        Stok.transaksi(c -> {
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO barang_masuk (id_barang, id_supplier, id_user, tanggal_masuk, jumlah) "
                    + "VALUES (?, ?, ?, ?, ?)")) {
                ps.setInt(1, m.getIdBarang());
                ps.setInt(2, m.getIdSupplier());
                ps.setInt(3, m.getIdUser());
                ps.setDate(4, Date.valueOf(m.getTanggal()));
                ps.setInt(5, m.getJumlah());
                ps.executeUpdate();
            }
            Stok.ubah(c, m.getIdBarang(), m.efekStok());   // stok bertambah
        });
    }

    @Override
    public void ubah(BarangMasuk m) throws SQLException {
        Stok.transaksi(c -> {
            int[] lama = Stok.dataLama(c, "barang_masuk", "id_masuk", m.getId());
            if (lama[0] == m.getIdBarang()) {
                Stok.ubah(c, m.getIdBarang(), m.getJumlah() - lama[1]);  // barang sama: cukup selisihnya
            } else {
                Stok.ubah(c, lama[0], -lama[1]);                  // batalkan efek transaksi lama
                Stok.ubah(c, m.getIdBarang(), m.efekStok());      // terapkan transaksi baru
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE barang_masuk SET id_barang = ?, id_supplier = ?, tanggal_masuk = ?, jumlah = ? "
                    + "WHERE id_masuk = ?")) {
                ps.setInt(1, m.getIdBarang());
                ps.setInt(2, m.getIdSupplier());
                ps.setDate(3, Date.valueOf(m.getTanggal()));
                ps.setInt(4, m.getJumlah());
                ps.setInt(5, m.getId());
                ps.executeUpdate();
            }
        });
    }

    @Override
    public void hapus(int id) throws SQLException {
        Stok.transaksi(c -> {
            int[] lama = Stok.dataLama(c, "barang_masuk", "id_masuk", id);
            Stok.ubah(c, lama[0], -lama[1]);
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM barang_masuk WHERE id_masuk = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        });
    }
}
