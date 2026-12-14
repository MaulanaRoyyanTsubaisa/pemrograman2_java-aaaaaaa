package inventaris.view;

import inventaris.dao.BarangDAO;
import inventaris.dao.BarangKeluarDAO;
import inventaris.model.Barang;
import inventaris.model.BarangKeluar;
import inventaris.util.Pesan;
import inventaris.util.Sesi;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Form transaksi barang_keluar. Setiap transaksi keluar mengurangi stok barang. */
public class FormBarangKeluar extends FormDasar<BarangKeluar> {

    private final BarangDAO barangDAO = new BarangDAO();
    private final JComboBox<Barang> cmbBarang = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(10);
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 1_000_000, 1));

    public FormBarangKeluar() {
        super("Transaksi Barang Keluar",
                new String[]{"ID", "Tanggal", "Barang", "Jumlah", "Petugas"}, new BarangKeluarDAO());
        tambahInput("Tanggal (yyyy-mm-dd)", txtTanggal);
        tambahInput("Barang", cmbBarang);
        tambahInput("Jumlah", spnJumlah);
        txtTanggal.setText(LocalDate.now().toString());
    }

    @Override
    protected void muatPilihan() throws Exception {
        cmbBarang.removeAllItems();
        for (Barang b : barangDAO.semuaUrutNama()) {
            cmbBarang.addItem(b);
        }
    }

    @Override
    protected Object[] keBaris(BarangKeluar k) {
        return new Object[]{k.getId(), k.getTanggal(), k.getNamaBarang(), k.getJumlah(), k.getNamaUser()};
    }

    @Override
    protected BarangKeluar bacaForm() {
        BarangKeluar k = new BarangKeluar();
        try {
            k.setTanggal(LocalDate.parse(txtTanggal.getText().trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus yyyy-mm-dd, contoh 2026-12-14.");
        }
        Barang b = (Barang) cmbBarang.getSelectedItem();
        k.setIdBarang(b == null ? 0 : b.getIdBarang());
        k.setJumlah((Integer) spnJumlah.getValue());
        k.setIdUser(Sesi.getIdUser());   // petugas yang sedang login
        return k;
    }

    @Override
    protected void simpan() throws Exception {
        BarangKeluar k = bacaForm();
        dao.simpan(k);
        Pesan.info(this, "Barang keluar tersimpan, stok berkurang " + k.getJumlah() + ".");
    }

    @Override
    protected void ubah() throws Exception {
        BarangKeluar k = bacaForm();
        k.setId(terpilih().getId());
        dao.ubah(k);
        Pesan.info(this, "Transaksi barang keluar berhasil diubah dan stok disesuaikan.");
    }

    @Override
    protected int idDari(BarangKeluar k) {
        return k.getId();
    }

    @Override
    protected void isiForm(BarangKeluar k) {
        txtTanggal.setText(k.getTanggal().toString());
        for (int i = 0; i < cmbBarang.getItemCount(); i++) {
            if (cmbBarang.getItemAt(i).getIdBarang() == k.getIdBarang()) {
                cmbBarang.setSelectedIndex(i);
            }
        }
        spnJumlah.setValue(k.getJumlah());
    }

    @Override
    protected void bersihkan() {
        txtTanggal.setText(LocalDate.now().toString());
        spnJumlah.setValue(1);
        tabel.clearSelection();
    }
}
