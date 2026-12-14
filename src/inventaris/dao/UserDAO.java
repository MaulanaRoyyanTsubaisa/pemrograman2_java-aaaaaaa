package inventaris.dao;

import inventaris.koneksi.Koneksi;
import inventaris.model.User;
import inventaris.util.Keamanan;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;

/** Akses database tabel user, termasuk proses login. */
public class UserDAO implements CrudDAO<User> {

    /**
     * Login: cari user berdasarkan username, lalu cocokkan hash password.
     *
     * @return User bila username dan password benar, null bila salah
     */
    public User login(String username, char[] password) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "SELECT id_user, nama_user, username, role, password_hash, salt "
                + "FROM `user` WHERE username = ?")) {
            ps.setString(1, username == null ? "" : username.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;   // username tidak ada
                }
                if (!Keamanan.cocok(password, rs.getString("salt"), rs.getString("password_hash"))) {
                    return null;   // password salah
                }
                return baca(rs);
            }
        }
    }

    @Override
    public List<User> cari(String kataKunci) throws SQLException {
        String pola = CrudDAO.pola(kataKunci);
        List<User> hasil = new ArrayList<>();
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "SELECT id_user, nama_user, username, role FROM `user` "
                + "WHERE nama_user LIKE ? OR username LIKE ? OR role LIKE ? ORDER BY id_user")) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(baca(rs));
                }
            }
        }
        return hasil;
    }

    private static User baca(ResultSet rs) throws SQLException {
        User u = new User();
        u.setIdUser(rs.getInt("id_user"));
        u.setNamaUser(rs.getString("nama_user"));
        u.setUsername(rs.getString("username"));
        u.setRole(rs.getString("role"));
        return u;
    }

    @Override
    public void simpan(User u) throws SQLException {
        if (u.getPasswordBaru() == null) {
            throw new IllegalArgumentException("Password wajib diisi untuk pengguna baru.");
        }
        String salt = Keamanan.buatSalt();
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "INSERT INTO `user` (nama_user, username, role, password_hash, salt) VALUES (?, ?, ?, ?, ?)")) {
            ps.setString(1, u.getNamaUser());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getRole());
            ps.setString(4, Keamanan.hash(u.getPasswordBaru(), salt));
            ps.setString(5, salt);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Username sudah dipakai, gunakan username lain.");
        } finally {
            Keamanan.hapus(u.getPasswordBaru());
        }
    }

    /** Ubah data user. Password hanya diganti bila diisi. */
    @Override
    public void ubah(User u) throws SQLException {
        boolean gantiPassword = u.getPasswordBaru() != null;
        String sql = gantiPassword
                ? "UPDATE `user` SET nama_user = ?, username = ?, role = ?, password_hash = ?, salt = ? WHERE id_user = ?"
                : "UPDATE `user` SET nama_user = ?, username = ?, role = ? WHERE id_user = ?";
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(sql)) {
            ps.setString(1, u.getNamaUser());
            ps.setString(2, u.getUsername());
            ps.setString(3, u.getRole());
            int i = 4;
            if (gantiPassword) {
                String salt = Keamanan.buatSalt();
                ps.setString(i++, Keamanan.hash(u.getPasswordBaru(), salt));
                ps.setString(i++, salt);
            }
            ps.setInt(i, u.getIdUser());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Username sudah dipakai, gunakan username lain.");
        } finally {
            Keamanan.hapus(u.getPasswordBaru());
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        try (PreparedStatement ps = Koneksi.getKoneksi().prepareStatement(
                "DELETE FROM `user` WHERE id_user = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException("Pengguna sudah tercatat pada transaksi, tidak bisa dihapus.");
        }
    }
}
