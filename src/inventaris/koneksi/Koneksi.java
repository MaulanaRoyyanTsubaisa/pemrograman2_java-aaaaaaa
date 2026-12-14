package inventaris.koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Satu class khusus untuk mengatur koneksi Java ke MySQL (JDBC).
 * Semua DAO dan laporan memakai koneksi yang sama lewat Koneksi.getKoneksi().
 */
public final class Koneksi {

    public static final String NAMA_DATABASE = "db_inventaris_toko";
    private static final String HOST = System.getProperty("inventaris.db.host", "localhost:3306");
    private static final String URL =
            "jdbc:mysql://" + HOST + "/" + NAMA_DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // default Laragon/XAMPP: kosong

    private static Connection koneksi;

    private Koneksi() {
    }

    public static Connection getKoneksi() throws SQLException {
        if (koneksi == null || koneksi.isClosed()) {
            koneksi = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return koneksi;
    }
}
