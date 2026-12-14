package inventaris.view;

import inventaris.dao.CrudDAO;
import inventaris.util.Pesan;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Kerangka tampilan form CRUD: form input, tombol aksi, kolom pencarian, dan JTable.
 * Setiap tabel database punya subclass sendiri (FormKategori, FormBarang, dst).
 * Form tidak berisi query SQL; semua akses database lewat DAO.
 *
 * @param <T> class model yang ditampilkan, misalnya Barang
 */
public abstract class FormDasar<T> extends JPanel {

    protected final CrudDAO<T> dao;
    protected final DefaultTableModel model;
    protected final JTable tabel;
    private final JPanel panelInput = new JPanel(new GridBagLayout());
    private final JTextField txtCari = new JTextField(20);
    private final JLabel lblJumlah = new JLabel();
    private List<T> daftar = new ArrayList<>();
    private int barisInput = 0;

    protected FormDasar(String judul, String[] kolom, CrudDAO<T> dao) {
        super(new BorderLayout(8, 8));
        this.dao = dao;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowHeight(24);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                isiForm(daftar.get(tabel.getSelectedRow()));
            }
        });

        panelInput.setBorder(BorderFactory.createTitledBorder(judul));

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersih = new JButton("Bersihkan");
        btnSimpan.addActionListener(e -> jalankan(this::simpan));
        btnUbah.addActionListener(e -> jalankan(this::ubah));
        btnHapus.addActionListener(e -> jalankan(this::hapus));
        btnBersih.addActionListener(e -> bersihkan());

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.add(btnSimpan);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersih);

        // ---- pencarian data ----
        JButton btnCari = new JButton("Cari");
        JButton btnSemua = new JButton("Tampilkan Semua");
        btnCari.addActionListener(e -> cari());
        txtCari.addActionListener(e -> cari());          // tekan Enter
        btnSemua.addActionListener(e -> {
            txtCari.setText("");
            cari();
        });
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.add(new JLabel("Cari:"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnSemua);
        panelCari.add(lblJumlah);

        JPanel bawahTombol = new JPanel(new BorderLayout());
        bawahTombol.add(panelTombol, BorderLayout.NORTH);
        bawahTombol.add(panelCari, BorderLayout.SOUTH);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(panelInput, BorderLayout.CENTER);
        atas.add(bawahTombol, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
    }

    /** Menambah satu baris label + komponen input pada form. */
    protected void tambahInput(String label, JComponent komponen) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.gridy = barisInput++;
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        panelInput.add(new JLabel(label), g);
        g.gridx = 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        panelInput.add(komponen, g);
    }

    /** Object yang sedang dipilih di tabel; error bila belum ada yang dipilih. */
    protected T terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            throw new IllegalStateException("Pilih data pada tabel terlebih dahulu.");
        }
        return daftar.get(baris);
    }

    /**
     * Read: ambil data dari database lewat DAO (sesuai kata kunci pencarian),
     * lalu isi ulang DefaultTableModel baris demi baris.
     */
    protected void muatData() throws Exception {
        daftar = dao.cari(txtCari.getText());
        model.setRowCount(0);
        for (T data : daftar) {
            model.addRow(keBaris(data));
        }
        lblJumlah.setText("  " + daftar.size() + " data");
    }

    private void cari() {
        try {
            muatData();
        } catch (Exception e) {
            Pesan.error(this, e);
        }
    }

    /** Setiap aksi: jalankan, muat ulang tabel, kosongkan form. Error ditampilkan sebagai dialog. */
    private void jalankan(Aksi aksi) {
        try {
            aksi.run();
            muatPilihan();
            muatData();
            bersihkan();
        } catch (Exception e) {
            Pesan.error(this, e);
        }
    }

    @FunctionalInterface
    private interface Aksi {
        void run() throws Exception;
    }

    /** Dipanggil ketika tab dibuka, agar combobox dan tabel selalu berisi data terbaru. */
    public void segarkan() {
        try {
            muatPilihan();
            muatData();
        } catch (Exception e) {
            Pesan.error(this, e);
        }
    }

    protected void muatPilihan() throws Exception {
        // diisi oleh form yang punya combobox foreign key
    }

    /** Mengubah satu object model menjadi satu baris JTable. */
    protected abstract Object[] keBaris(T data);

    /** Membaca isi form menjadi object model (validasi terjadi di setter model). */
    protected abstract T bacaForm();

    protected abstract void isiForm(T data);

    protected abstract void bersihkan();

    protected void simpan() throws Exception {
        dao.simpan(bacaForm());
        Pesan.info(this, "Data berhasil disimpan.");
    }

    protected abstract void ubah() throws Exception;

    /** Primary key object model, dipakai saat menghapus. */
    protected abstract int idDari(T data);

    protected void hapus() throws Exception {
        T data = terpilih();
        if (!Pesan.konfirmasi(this, "Hapus data yang dipilih?")) {
            return;
        }
        dao.hapus(idDari(data));
        Pesan.info(this, "Data berhasil dihapus.");
    }
}
