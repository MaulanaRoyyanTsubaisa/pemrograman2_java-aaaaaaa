package inventaris.model;

/** Model tabel barang_keluar. */
public class BarangKeluar extends Transaksi {

    /** Barang keluar mengurangi stok. */
    @Override
    public int efekStok() {
        return -getJumlah();
    }
}
