package inventaris.view;

import inventaris.koneksi.Koneksi;
import inventaris.util.Pesan;
import inventaris.util.Sesi;
import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;

/** Jendela utama Sistem Inventaris Toko (tampil setelah login berhasil). */
public class MenuUtama extends JFrame {

    public MenuUtama() {
        super("Sistem Inventaris Toko - " + Koneksi.NAMA_DATABASE);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Kategori", new FormKategori());
        tab.addTab("Supplier", new FormSupplier());
        tab.addTab("Barang", new FormBarang());
        tab.addTab("Barang Masuk", new FormBarangMasuk());
        tab.addTab("Barang Keluar", new FormBarangKeluar());
        if (Sesi.isAdmin()) {
            tab.addTab("Pengguna", new FormUser());   // hanya admin yang boleh mengelola pengguna
        }
        tab.addTab("Cetak Laporan", new PanelLaporan());

        // setiap kali tab dibuka, data dan pilihan combobox dimuat ulang dari database
        tab.addChangeListener(e -> segarkan(tab.getSelectedComponent()));
        segarkan(tab.getSelectedComponent());

        JLabel status = new JLabel("Login sebagai: " + Sesi.getNamaUser() + " (" + Sesi.getRole() + ")"
                + "   |   Database: " + Koneksi.NAMA_DATABASE);
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> logout());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        bawah.add(status, BorderLayout.CENTER);
        bawah.add(btnLogout, BorderLayout.EAST);

        JPanel isi = new JPanel(new BorderLayout());
        isi.add(tab, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);
        setSize(960, 680);
        setLocationRelativeTo(null);
    }

    private static void segarkan(Component c) {
        if (c instanceof FormDasar) {
            ((FormDasar<?>) c).segarkan();
        }
    }

    private void logout() {
        if (!Pesan.konfirmasi(this, "Logout dari aplikasi?")) {
            return;
        }
        Sesi.keluar();
        dispose();
        if (FormLogin.tampilkan()) {
            new MenuUtama().setVisible(true);
        } else {
            System.exit(0);
        }
    }
}
