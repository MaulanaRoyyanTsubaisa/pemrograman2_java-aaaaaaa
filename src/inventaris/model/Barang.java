package inventaris.model;

import java.math.BigDecimal;

/**
 * Model (entity) untuk satu baris tabel barang.
 * Semua atribut private: nilai hanya bisa diubah lewat setter yang memeriksa
 * datanya dulu, sehingga object Barang tidak pernah berisi stok atau harga negatif.
 */
public class Barang {

    private int idBarang;
    private String namaBarang;
    private int idKategori;
    private String namaKategori;   // hasil JOIN, hanya untuk tampilan
    private int stok;
    private BigDecimal harga = BigDecimal.ZERO;

    public Barang() {
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        if (namaBarang == null || namaBarang.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama barang wajib diisi.");
        }
        this.namaBarang = namaBarang.trim();
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        if (idKategori <= 0) {
            throw new IllegalArgumentException("Pilih kategori barang terlebih dahulu.");
        }
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        if (harga == null || harga.signum() < 0) {
            throw new IllegalArgumentException("Harga tidak boleh kosong atau negatif.");
        }
        this.harga = harga;
    }

    /** Nilai persediaan = stok x harga. */
    public BigDecimal getNilaiPersediaan() {
        return harga.multiply(BigDecimal.valueOf(stok));
    }

    /** Teks yang tampil di JComboBox transaksi. */
    @Override
    public String toString() {
        return namaBarang + " (stok " + stok + ")";
    }
}
