package inventaris.dao;

import inventaris.koneksi.Koneksi;
import inventaris.model.Supplier;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Akses database tabel supplier. */
public class SupplierDAO implements CrudDAO<Supplier> {

    @Override
    public List<Supplier> cari(String kataKunci) throws SQLException {
        List<Supplier> hasil = new ArrayList<>();
        String pola = CrudDAO.pola(kataKunci);
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "SELECT id_supplier, nama_supplier, alamat, no_telp FROM supplier "
                + "WHERE nama_supplier LIKE ? OR alamat LIKE ? OR no_telp LIKE ? "
                + "ORDER BY id_supplier")) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Supplier(rs.getInt("id_supplier"), rs.getString("nama_supplier"),
                            rs.getString("alamat"), rs.getString("no_telp")));
                }
            }
        }
        return hasil;
    }

    @Override
    public void simpan(Supplier s) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "INSERT INTO supplier (nama_supplier, alamat, no_telp) VALUES (?, ?, ?)")) {
            ps.setString(1, s.getNamaSupplier());
            ps.setString(2, s.getAlamat());
            ps.setString(3, s.getNoTelp());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Supplier s) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "UPDATE supplier SET nama_supplier = ?, alamat = ?, no_telp = ? WHERE id_supplier = ?")) {
            ps.setString(1, s.getNamaSupplier());
            ps.setString(2, s.getAlamat());
            ps.setString(3, s.getNoTelp());
            ps.setInt(4, s.getIdSupplier());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "DELETE FROM supplier WHERE id_supplier = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Supplier masih memiliki transaksi barang masuk, tidak bisa dihapus.");
        }
    }
}
