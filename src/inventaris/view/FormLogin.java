package inventaris.view;

import inventaris.dao.UserDAO;
import inventaris.model.User;
import inventaris.util.Keamanan;
import inventaris.util.Pesan;
import inventaris.util.Sesi;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;

/**
 * Jendela login. Pengguna mengisi username dan password; password dicocokkan
 * dengan hash PBKDF2 di database lewat UserDAO.login(). Maksimal 3 kali salah.
 */
public class FormLogin extends JDialog {

    private static final int BATAS_PERCOBAAN = 3;

    private final UserDAO userDAO = new UserDAO();
    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private int percobaan = 0;
    private boolean berhasil = false;

    public FormLogin() {
        super((java.awt.Frame) null, "Login - Sistem Inventaris Toko", true);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JLabel judul = new JLabel("Sistem Inventaris Toko", JLabel.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));
        JLabel sub = new JLabel("Silakan login untuk melanjutkan", JLabel.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = 0;
        form.add(new JLabel("Username"), g);
        g.gridx = 1;
        form.add(txtUsername, g);
        g.gridx = 0;
        g.gridy = 1;
        form.add(new JLabel("Password"), g);
        g.gridx = 1;
        form.add(txtPassword, g);

        JButton btnMasuk = new JButton("Masuk");
        JButton btnBatal = new JButton("Batal");
        btnMasuk.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());   // tekan Enter
        btnBatal.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnMasuk);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.add(btnBatal);
        tombol.add(btnMasuk);

        JPanel kepala = new JPanel(new BorderLayout(4, 4));
        kepala.add(judul, BorderLayout.NORTH);
        kepala.add(sub, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        isi.add(kepala, BorderLayout.NORTH);
        isi.add(form, BorderLayout.CENTER);
        isi.add(tombol, BorderLayout.SOUTH);
        setContentPane(isi);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void prosesLogin() {
        String username = txtUsername.getText().trim();
        char[] password = txtPassword.getPassword();
        try {
            if (username.isEmpty() || password.length == 0) {
                throw new IllegalArgumentException("Username dan password wajib diisi.");
            }
            User user = userDAO.login(username, password);
            if (user == null) {
                percobaan++;
                txtPassword.setText("");
                if (percobaan >= BATAS_PERCOBAAN) {
                    JOptionPane.showMessageDialog(this,
                            "Login gagal " + BATAS_PERCOBAAN + " kali. Aplikasi ditutup.",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                    dispose();
                    return;
                }
                throw new IllegalArgumentException("Username atau password salah. Sisa percobaan: "
                        + (BATAS_PERCOBAAN - percobaan) + ".");
            }
            Sesi.masuk(user);
            berhasil = true;
            dispose();
        } catch (Exception e) {
            Pesan.error(this, e);
        } finally {
            Keamanan.hapus(password);
        }
    }

    /** Menampilkan dialog login; true bila login berhasil. */
    public static boolean tampilkan() {
        FormLogin f = new FormLogin();
        f.setVisible(true);   // modal: menunggu sampai dialog ditutup
        return f.berhasil;
    }
}
