package inventaris.model;

/** Model tabel barang_masuk. Mewarisi atribut umum dari Transaksi, ditambah supplier. */
public class BarangMasuk extends Transaksi {

    private int idSupplier;
    private String namaSupplier;   // hasil JOIN, untuk tampilan

    public int getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(int idSupplier) {
        if (idSupplier <= 0) {
            throw new IllegalArgumentException("Pilih supplier terlebih dahulu.");
        }
        this.idSupplier = idSupplier;
    }

    public String getNamaSupplier() {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) {
        this.namaSupplier = namaSupplier;
    }

    /** Barang masuk menambah stok. */
    @Override
    public int efekStok() {
        return getJumlah();
    }
}
