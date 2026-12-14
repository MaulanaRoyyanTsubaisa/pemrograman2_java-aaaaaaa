package inventaris.view;

import inventaris.dao.BarangDAO;
import inventaris.dao.KategoriDAO;
import inventaris.model.Barang;
import inventaris.model.Kategori;
import inventaris.util.Pesan;
import java.math.BigDecimal;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Form CRUD tabel barang (relasi ke kategori). */
public class FormBarang extends FormDasar<Barang> {

    private final BarangDAO barangDAO;
    private final KategoriDAO kategoriDAO = new KategoriDAO();
    private final JTextField txtNama = new JTextField(25);
    private final JComboBox<Kategori> cmbKategori = new JComboBox<>();
    private final JSpinner spnStok = new JSpinner(new SpinnerNumberModel(0, 0, 1_000_000, 1));
    private final JTextField txtHarga = new JTextField(12);

    public FormBarang() {
        this(new BarangDAO());
    }

    private FormBarang(BarangDAO dao) {
        super("Data Barang", new String[]{"ID", "Nama Barang", "Kategori", "Stok", "Harga"}, dao);
        this.barangDAO = dao;
        tambahInput("Nama Barang", txtNama);
        tambahInput("Kategori", cmbKategori);
        tambahInput("Stok Awal", spnStok);
        tambahInput("Harga (Rp)", txtHarga);
    }

    @Override
    protected void muatPilihan() throws Exception {
        cmbKategori.removeAllItems();
        for (Kategori k : kategoriDAO.cari("")) {
            cmbKategori.addItem(k);
        }
    }

    @Override
    protected Object[] keBaris(Barang b) {
        return new Object[]{b.getIdBarang(), b.getNamaBarang(), b.getNamaKategori(), b.getStok(), b.getHarga()};
    }

    @Override
    protected Barang bacaForm() {
        Barang b = new Barang();
        b.setNamaBarang(txtNama.getText());
        Kategori k = (Kategori) cmbKategori.getSelectedItem();
        if (k == null) {
            throw new IllegalArgumentException("Isi data kategori terlebih dahulu.");
        }
        b.setIdKategori(k.getIdKategori());
        b.setStok((Integer) spnStok.getValue());
        try {
            // format Indonesia: 12.500 atau 12.500,50
            b.setHarga(new BigDecimal(txtHarga.getText().trim().replace(".", "").replace(",", ".")));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa angka, contoh 12500.");
        }
        return b;
    }

    @Override
    protected void ubah() throws Exception {
        Barang b = bacaForm();
        b.setIdBarang(terpilih().getIdBarang());
        boolean hargaBerubah = barangDAO.ubahDanCatatHarga(b);
        Pesan.info(this, hargaBerubah
                ? "Barang berhasil diubah. Perubahan harga dicatat di riwayat harga."
                : "Barang berhasil diubah.");
    }

    @Override
    protected int idDari(Barang b) {
        return b.getIdBarang();
    }

    @Override
    protected void isiForm(Barang b) {
        txtNama.setText(b.getNamaBarang());
        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
            if (cmbKategori.getItemAt(i).getIdKategori() == b.getIdKategori()) {
                cmbKategori.setSelectedIndex(i);
            }
        }
        spnStok.setValue(b.getStok());
        txtHarga.setText(b.getHarga().stripTrailingZeros().toPlainString().replace('.', ','));
    }

    @Override
    protected void bersihkan() {
        txtNama.setText("");
        if (cmbKategori.getItemCount() > 0) {
            cmbKategori.setSelectedIndex(0);
        }
        spnStok.setValue(0);
        txtHarga.setText("");
        tabel.clearSelection();
    }
}
