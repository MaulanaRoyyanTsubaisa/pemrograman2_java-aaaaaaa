package inventaris.view;

import inventaris.dao.KategoriDAO;
import inventaris.model.Kategori;
import inventaris.util.Pesan;
import javax.swing.JTextField;

/** Form CRUD tabel kategori. */
public class FormKategori extends FormDasar<Kategori> {

    private final JTextField txtNama = new JTextField(25);

    public FormKategori() {
        super("Data Kategori", new String[]{"ID", "Nama Kategori"}, new KategoriDAO());
        tambahInput("Nama Kategori", txtNama);
    }

    @Override
    protected Object[] keBaris(Kategori k) {
        return new Object[]{k.getIdKategori(), k.getNamaKategori()};
    }

    @Override
    protected Kategori bacaForm() {
        Kategori k = new Kategori();
        k.setNamaKategori(txtNama.getText());
        return k;
    }

    @Override
    protected void ubah() throws Exception {
        Kategori k = bacaForm();
        k.setIdKategori(terpilih().getIdKategori());
        dao.ubah(k);
        Pesan.info(this, "Kategori berhasil diubah.");
    }

    @Override
    protected int idDari(Kategori k) {
        return k.getIdKategori();
    }

    @Override
    protected void isiForm(Kategori k) {
        txtNama.setText(k.getNamaKategori());
    }

    @Override
    protected void bersihkan() {
        txtNama.setText("");
        tabel.clearSelection();
    }
}
