package inventaris.model;

import java.time.LocalDate;

/**
 * Class induk (abstract) untuk transaksi barang masuk dan barang keluar.
 * Atribut yang sama-sama dimiliki keduanya cukup ditulis sekali di sini (pewarisan).
 */
public abstract class Transaksi {

    private int id;
    private LocalDate tanggal = LocalDate.now();
    private int idBarang;
    private String namaBarang;     // hasil JOIN, untuk tampilan
    private int jumlah = 1;
    private int idUser;
    private String namaUser;       // hasil JOIN, untuk tampilan

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public void setIdBarang(int idBarang) {
        if (idBarang <= 0) {
            throw new IllegalArgumentException("Pilih barang terlebih dahulu.");
        }
        this.idBarang = idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public String getNamaUser() {
        return namaUser;
    }

    public void setNamaUser(String namaUser) {
        this.namaUser = namaUser;
    }

    /** Pengaruh transaksi ke stok: +jumlah untuk masuk, -jumlah untuk keluar (polymorphism). */
    public abstract int efekStok();
}
