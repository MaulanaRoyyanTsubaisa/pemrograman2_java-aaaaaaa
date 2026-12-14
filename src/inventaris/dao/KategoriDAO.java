package inventaris.dao;

import inventaris.koneksi.Koneksi;
import inventaris.model.Kategori;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Akses database tabel kategori. */
public class KategoriDAO implements CrudDAO<Kategori> {

    @Override
    public List<Kategori> cari(String kataKunci) throws SQLException {
        List<Kategori> hasil = new ArrayList<>();
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "SELECT id_kategori, nama_kategori FROM kategori "
                + "WHERE nama_kategori LIKE ? ORDER BY id_kategori")) {
            ps.setString(1, CrudDAO.pola(kataKunci));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Kategori(rs.getInt("id_kategori"), rs.getString("nama_kategori")));
                }
            }
        }
        return hasil;
    }

    @Override
    public void simpan(Kategori k) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "INSERT INTO kategori (nama_kategori) VALUES (?)")) {
            ps.setString(1, k.getNamaKategori());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Kategori k) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?")) {
            ps.setString(1, k.getNamaKategori());
            ps.setInt(2, k.getIdKategori());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "DELETE FROM kategori WHERE id_kategori = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Kategori masih dipakai oleh data barang, tidak bisa dihapus.");
        }
    }
}
