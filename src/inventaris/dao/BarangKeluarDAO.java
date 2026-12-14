package inventaris.dao;

import inventaris.koneksi.Koneksi;
import inventaris.model.BarangKeluar;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses database tabel barang_keluar. Stok dikurangi dalam transaksi yang sama,
 * dan transaksi dibatalkan (rollback) bila stok tidak mencukupi.
 */
public class BarangKeluarDAO implements CrudDAO<BarangKeluar> {

    @Override
    public List<BarangKeluar> cari(String kataKunci) throws SQLException {
        String pola = CrudDAO.pola(kataKunci);
        List<BarangKeluar> hasil = new ArrayList<>();
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "SELECT k.id_keluar, k.tanggal_keluar, k.id_barang, b.nama_barang, "
                + "       k.jumlah, k.id_user, u.nama_user "
                + "FROM barang_keluar k "
                + "JOIN barang b ON b.id_barang = k.id_barang "
                + "JOIN `user` u ON u.id_user   = k.id_user "
                + "WHERE b.nama_barang LIKE ? OR u.nama_user LIKE ? OR k.tanggal_keluar LIKE ? "
                + "ORDER BY k.tanggal_keluar DESC, k.id_keluar DESC")) {
            for (int i = 1; i <= 3; i++) {
                ps.setString(i, pola);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BarangKeluar k = new BarangKeluar();
                    k.setId(rs.getInt("id_keluar"));
                    k.setTanggal(rs.getDate("tanggal_keluar").toLocalDate());
                    k.setIdBarang(rs.getInt("id_barang"));
                    k.setNamaBarang(rs.getString("nama_barang"));
                    k.setJumlah(rs.getInt("jumlah"));
                    k.setIdUser(rs.getInt("id_user"));
                    k.setNamaUser(rs.getString("nama_user"));
                    hasil.add(k);
                }
            }
        }
        return hasil;
    }

    @Override
    public void simpan(BarangKeluar k) throws SQLException {
        Stok.transaksi(c -> {
            Stok.ubah(c, k.getIdBarang(), k.efekStok());   // gagal bila stok tidak cukup
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO barang_keluar (id_barang, id_user, tanggal_keluar, jumlah) VALUES (?, ?, ?, ?)")) {
                ps.setInt(1, k.getIdBarang());
                ps.setInt(2, k.getIdUser());
                ps.setDate(3, Date.valueOf(k.getTanggal()));
                ps.setInt(4, k.getJumlah());
                ps.executeUpdate();
            }
        });
    }

    @Override
    public void ubah(BarangKeluar k) throws SQLException {
        Stok.transaksi(c -> {
            int[] lama = Stok.dataLama(c, "barang_keluar", "id_keluar", k.getId());
            Stok.ubah(c, lama[0], +lama[1]);               // kembalikan stok transaksi lama
            Stok.ubah(c, k.getIdBarang(), k.efekStok());   // kurangi sesuai transaksi baru
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE barang_keluar SET id_barang = ?, tanggal_keluar = ?, jumlah = ? WHERE id_keluar = ?")) {
                ps.setInt(1, k.getIdBarang());
                ps.setDate(2, Date.valueOf(k.getTanggal()));
                ps.setInt(3, k.getJumlah());
                ps.setInt(4, k.getId());
                ps.executeUpdate();
            }
        });
    }

    @Override
    public void hapus(int id) throws SQLException {
        Stok.transaksi(c -> {
            int[] lama = Stok.dataLama(c, "barang_keluar", "id_keluar", id);
            Stok.ubah(c, lama[0], +lama[1]);
            try (PreparedStatement ps = c.prepareStatement("DELETE FROM barang_keluar WHERE id_keluar = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        });
    }
}
