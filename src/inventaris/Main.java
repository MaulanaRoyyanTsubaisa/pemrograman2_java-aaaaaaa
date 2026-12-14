package inventaris;

import inventaris.koneksi.Koneksi;
import inventaris.view.FormLogin;
import inventaris.view.MenuUtama;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Titik awal aplikasi: cek koneksi database, login, lalu buka menu utama. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai tampilan bawaan Java
        }
        SwingUtilities.invokeLater(() -> {
            try {
                Koneksi.getKoneksi();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null,
                        "Gagal terhubung ke MySQL.\nPastikan MySQL (Laragon/XAMPP) sudah berjalan dan database "
                        + Koneksi.NAMA_DATABASE + " sudah diimpor.\n\n" + e.getMessage(),
                        "Koneksi Gagal", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
            if (!FormLogin.tampilkan()) {
                System.exit(0);
            }
            new MenuUtama().setVisible(true);
        });
    }
}
