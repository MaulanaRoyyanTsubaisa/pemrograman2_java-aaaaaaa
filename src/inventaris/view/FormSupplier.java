package inventaris.view;

import inventaris.dao.SupplierDAO;
import inventaris.model.Supplier;
import inventaris.util.Pesan;
import javax.swing.JTextField;

/** Form CRUD tabel supplier. */
public class FormSupplier extends FormDasar<Supplier> {

    private final JTextField txtNama = new JTextField(25);
    private final JTextField txtAlamat = new JTextField(25);
    private final JTextField txtTelp = new JTextField(15);

    public FormSupplier() {
        super("Data Supplier", new String[]{"ID", "Nama Supplier", "Alamat", "No. Telepon"}, new SupplierDAO());
        tambahInput("Nama Supplier", txtNama);
        tambahInput("Alamat", txtAlamat);
        tambahInput("No. Telepon", txtTelp);
    }

    @Override
    protected Object[] keBaris(Supplier s) {
        return new Object[]{s.getIdSupplier(), s.getNamaSupplier(), s.getAlamat(), s.getNoTelp()};
    }

    @Override
    protected Supplier bacaForm() {
        Supplier s = new Supplier();
        s.setNamaSupplier(txtNama.getText());
        s.setAlamat(txtAlamat.getText());
        s.setNoTelp(txtTelp.getText());
        return s;
    }

    @Override
    protected void ubah() throws Exception {
        Supplier s = bacaForm();
        s.setIdSupplier(terpilih().getIdSupplier());
        dao.ubah(s);
        Pesan.info(this, "Supplier berhasil diubah.");
    }

    @Override
    protected int idDari(Supplier s) {
        return s.getIdSupplier();
    }

    @Override
    protected void isiForm(Supplier s) {
        txtNama.setText(s.getNamaSupplier());
        txtAlamat.setText(s.getAlamat());
        txtTelp.setText(s.getNoTelp());
    }

    @Override
    protected void bersihkan() {
        txtNama.setText("");
        txtAlamat.setText("");
        txtTelp.setText("");
        tabel.clearSelection();
    }
}
