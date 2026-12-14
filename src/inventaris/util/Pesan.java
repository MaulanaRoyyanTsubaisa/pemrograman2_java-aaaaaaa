package inventaris.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Dialog pesan untuk pengguna (informasi, kesalahan, konfirmasi). */
public final class Pesan {

    private Pesan() {
    }

    /**
     * Mode pengujian otomatis: dialog tidak ditampilkan, pesan terakhir disimpan
     * di {@link #pesanTerakhir} dan konfirmasi dianggap "Ya".
     */
    public static boolean modeOtomatis = false;
    public static String pesanTerakhir = "";

    public static void info(Component parent, String pesan) {
        pesanTerakhir = pesan;
        if (!modeOtomatis) {
            JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Menampilkan pesan error yang mudah dipahami pengguna. */
    public static void error(Component parent, Exception e) {
        String pesan = e.getMessage();
        if (e instanceof SQLException) {
            pesan = "Terjadi kesalahan database:\n" + e.getMessage()
                    + "\n\nPastikan MySQL menyala dan database sudah diimpor.";
        } else if (pesan == null || pesan.isEmpty()) {
            pesan = "Terjadi kesalahan: " + e.getClass().getSimpleName();
        }
        pesanTerakhir = pesan;
        if (!modeOtomatis) {
            JOptionPane.showMessageDialog(parent, pesan, "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return modeOtomatis || JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
