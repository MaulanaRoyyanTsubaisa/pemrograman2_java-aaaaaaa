package inventaris.model;

/**
 * Model (entity) untuk satu baris tabel user.
 * Hash dan salt password TIDAK disimpan di object ini, hanya di database.
 * Password polos hanya dibawa sementara saat menambah/mengganti password.
 */
public class User {

    private int idUser;
    private String namaUser;
    private String username;
    private String role = "petugas";
    private char[] passwordBaru;   // diisi hanya saat simpan / ganti password

    public User() {
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaUser() {
        return namaUser;
    }

    public void setNamaUser(String namaUser) {
        if (namaUser == null || namaUser.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna wajib diisi.");
        }
        this.namaUser = namaUser.trim();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        String u = username == null ? "" : username.trim().toLowerCase();
        if (!u.matches("[a-z0-9_.]{3,50}")) {
            throw new IllegalArgumentException(
                    "Username minimal 3 karakter, hanya huruf kecil, angka, titik, atau garis bawah.");
        }
        this.username = u;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (!"admin".equals(role) && !"petugas".equals(role)) {
            throw new IllegalArgumentException("Role harus admin atau petugas.");
        }
        this.role = role;
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }

    public char[] getPasswordBaru() {
        return passwordBaru;
    }

    /** null atau kosong berarti password tidak diganti. */
    public void setPasswordBaru(char[] passwordBaru) {
        if (passwordBaru != null && passwordBaru.length > 0 && passwordBaru.length < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }
        this.passwordBaru = (passwordBaru == null || passwordBaru.length == 0) ? null : passwordBaru;
    }

    @Override
    public String toString() {
        return namaUser + " (" + role + ")";
    }
}
