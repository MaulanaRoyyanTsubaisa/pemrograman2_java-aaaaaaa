package inventaris.dao;

import inventaris.koneksi.Koneksi;
import inventaris.model.Barang;
import inventaris.util.Sesi;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Akses database tabel barang (JOIN kategori) dan pencatatan riwayat_harga. */
public class BarangDAO implements CrudDAO<Barang> {

    private static final String SELECT =
            "SELECT b.id_barang, b.nama_barang, b.id_kategori, k.nama_kategori, b.stok, b.harga "
            + "FROM barang b JOIN kategori k ON k.id_kategori = b.id_kategori ";

    @Override
    public List<Barang> cari(String kataKunci) throws SQLException {
        String pola = CrudDAO.pola(kataKunci);
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                SELECT + "WHERE b.nama_barang LIKE ? OR k.nama_kategori LIKE ? ORDER BY b.id_barang")) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            return baca(ps);
        }
    }

    /** Daftar barang untuk combobox transaksi, urut nama. */
    public List<Barang> semuaUrutNama() throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(SELECT + "ORDER BY b.nama_barang")) {
            return baca(ps);
        }
    }

    private List<Barang> baca(PreparedStatement ps) throws SQLException {
        List<Barang> hasil = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Barang b = new Barang();
                b.setIdBarang(rs.getInt("id_barang"));
                b.setNamaBarang(rs.getString("nama_barang"));
                b.setIdKategori(rs.getInt("id_kategori"));
                b.setNamaKategori(rs.getString("nama_kategori"));
                b.setStok(rs.getInt("stok"));
                b.setHarga(rs.getBigDecimal("harga"));
                hasil.add(b);
            }
        }
        return hasil;
    }

    @Override
    public void simpan(Barang b) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "INSERT INTO barang (nama_barang, id_kategori, stok, harga) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, b.getNamaBarang());
            ps.setInt(2, b.getIdKategori());
            ps.setInt(3, b.getStok());
            ps.setBigDecimal(4, b.getHarga());
            ps.executeUpdate();
        }
    }

    /**
     * Mengubah barang. Jika harga berubah, harga lama dan baru dicatat ke riwayat_harga
     * dalam transaksi yang sama (commit/rollback).
     *
     * @return true bila harga ikut berubah
     */
    public boolean ubahDanCatatHarga(Barang b) throws SQLException {
        final boolean[] hargaBerubah = new boolean[1];
        Stok.transaksi(c -> {
            BigDecimal hargaLama;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT harga FROM barang WHERE id_barang = ? FOR UPDATE")) {
                ps.setInt(1, b.getIdBarang());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Data barang tidak ditemukan.");
                    }
                    hargaLama = rs.getBigDecimal(1);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE barang SET nama_barang = ?, id_kategori = ?, stok = ?, harga = ? WHERE id_barang = ?")) {
                ps.setString(1, b.getNamaBarang());
                ps.setInt(2, b.getIdKategori());
                ps.setInt(3, b.getStok());
                ps.setBigDecimal(4, b.getHarga());
                ps.setInt(5, b.getIdBarang());
                ps.executeUpdate();
            }
            if (hargaLama.compareTo(b.getHarga()) != 0) {
                hargaBerubah[0] = true;
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO riwayat_harga (id_barang, id_user, harga_lama, harga_baru) VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, b.getIdBarang());
                    ps.setInt(2, Sesi.getIdUser());
                    ps.setBigDecimal(3, hargaLama);
                    ps.setBigDecimal(4, b.getHarga());
                    ps.executeUpdate();
                }
            }
        });
        return hargaBerubah[0];
    }

    @Override
    public void ubah(Barang b) throws SQLException {
        ubahDanCatatHarga(b);
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "DELETE FROM barang WHERE id_barang = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Barang sudah memiliki riwayat transaksi, tidak bisa dihapus.");
        }
    }
}
