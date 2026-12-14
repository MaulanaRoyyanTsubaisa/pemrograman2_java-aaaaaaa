package inventaris.view;

import inventaris.dao.BarangDAO;
import inventaris.dao.BarangMasukDAO;
import inventaris.dao.SupplierDAO;
import inventaris.model.Barang;
import inventaris.model.BarangMasuk;
import inventaris.model.Supplier;
import inventaris.util.Pesan;
import inventaris.util.Sesi;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Form transaksi barang_masuk. Setiap transaksi masuk menambah stok barang. */
public class FormBarangMasuk extends FormDasar<BarangMasuk> {

    private final BarangDAO barangDAO = new BarangDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final JComboBox<Barang> cmbBarang = new JComboBox<>();
    private final JComboBox<Supplier> cmbSupplier = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(10);
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));

    public FormBarangMasuk() {
        super("Transaksi Barang Masuk",
                new String[]{"ID", "Tanggal", "Barang", "Supplier", "Jumlah", "Petugas"}, new BarangMasukDAO());
        tambahInput("Tanggal (yyyy-mm-dd)", txtTanggal);
        tambahInput("Barang", cmbBarang);
        tambahInput("Supplier", cmbSupplier);
        tambahInput("Jumlah", spnJumlah);
        txtTanggal.setText(LocalDate.now().toString());
    }

    @Override
    protected void muatPilihan() throws Exception {
        cmbBarang.removeAllItems();
        for (Barang b : barangDAO.semuaUrutNama()) {
            cmbBarang.addItem(b);
        }
        cmbSupplier.removeAllItems();
        for (Supplier s : supplierDAO.cari("")) {
            cmbSupplier.addItem(s);
        }
    }

    @Override
    protected Object[] keBaris(BarangMasuk m) {
        return new Object[]{m.getId(), m.getTanggal(), m.getNamaBarang(), m.getNamaSupplier(),
            m.getJumlah(), m.getNamaUser()};
    }

    @Override
    protected BarangMasuk bacaForm() {
        BarangMasuk m = new BarangMasuk();
        try {
            m.setTanggal(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-mm-dd, contoh 2026-12-14.");
        }
        Barang b = (Barang) cmbBarang.getSelectedItem();
        Supplier s = (Supplier) cmbSupplier.getSelectedItem();
        m.setIdBarang(b == null ? 0 : b.getIdBarang());
        m.setIdSupplier(s == null ? 0 : s.getIdSupplier());
        m.setJumlah((Integer) spnJumlah.getValue());
        m.setIdUser(Sesi.getIdUser());   // petugas yang sedang login
        return m;
    }

    @Override
    protected void simpan() throws Exception {
        BarangMasuk m = bacaForm();
        dao.simpan(m);
        Pesan.info(this, "Barang masuk tersimpan, stok bertambah " + m.getJumlah() + ".");
    }

    @Override
    protected void ubah() throws Exception {
        BarangMasuk m = bacaForm();
        m.setId(terpilih().getId());
        dao.ubah(m);
        Pesan.info(this, "Transaksi barang masuk berhasil diubah dan stok disesuaikan.");
    }

    @Override
    protected int idDari(BarangMasuk m) {
        return m.getId();
    }

    @Override
    protected void isiForm(BarangMasuk m) {
        txtTanggal.setText(m.getTanggal().toString());
        for (int i = 0; i < cmbBarang.getItemCount(); i++) {
            if (cmbBarang.getItemAt(i).getIdBarang() == m.getIdBarang()) {
                cmbBarang.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < cmbSupplier.getItemCount(); i++) {
            if (cmbSupplier.getItemAt(i).getIdSupplier() == m.getIdSupplier()) {
                cmbSupplier.setSelectedIndex(i);
            }
        }
        spnJumlah.setValue(m.getJumlah());
    }

    @Override
    protected void bersihkan() {
        txtTanggal.setText(LocalDate.now().toString());
        spnJumlah.setValue(1);
        tabel.clearSelection();
    }
}
