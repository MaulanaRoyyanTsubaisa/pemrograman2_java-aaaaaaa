package inventaris.view;

import inventaris.dao.UserDAO;
import inventaris.model.User;
import inventaris.util.Pesan;
import inventaris.util.Sesi;
import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Form CRUD tabel user. Hanya tampil untuk role admin. */
public class FormUser extends FormDasar<User> {

    private final JTextField txtNama = new JTextField(25);
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"petugas", "admin"});

    public FormUser() {
        super("Data Pengguna", new String[]{"ID", "Nama Pengguna", "Username", "Role"}, new UserDAO());
        tambahInput("Nama Pengguna", txtNama);
        tambahInput("Username", txtUsername);
        tambahInput("Password (kosongkan bila tidak diganti)", txtPassword);
        tambahInput("Role", cmbRole);
    }

    @Override
    protected Object[] keBaris(User u) {
        return new Object[]{u.getIdUser(), u.getNamaUser(), u.getUsername(), u.getRole()};
    }

    @Override
    protected User bacaForm() {
        User u = new User();
        u.setNamaUser(txtNama.getText());
        u.setUsername(txtUsername.getText());
        u.setRole((String) cmbRole.getSelectedItem());
        u.setPasswordBaru(txtPassword.getPassword());
        return u;
    }

    @Override
    protected void ubah() throws Exception {
        User lama = terpilih();
        User u = bacaForm();
        u.setIdUser(lama.getIdUser());
        if (u.getIdUser() == Sesi.getIdUser() && !u.isAdmin()) {
            throw new IllegalStateException("Role akun yang sedang dipakai tidak bisa diturunkan menjadi petugas.");
        }
        dao.ubah(u);
        Pesan.info(this, "Pengguna berhasil diubah.");
    }

    @Override
    protected void hapus() throws Exception {
        if (terpilih().getIdUser() == Sesi.getIdUser()) {
            throw new IllegalStateException("Pengguna yang sedang login tidak bisa dihapus.");
        }
        super.hapus();
    }

    @Override
    protected int idDari(User u) {
        return u.getIdUser();
    }

    @Override
    protected void isiForm(User u) {
        txtNama.setText(u.getNamaUser());
        txtUsername.setText(u.getUsername());
        txtPassword.setText("");
        cmbRole.setSelectedItem(u.getRole());
    }

    @Override
    protected void bersihkan() {
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        cmbRole.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
