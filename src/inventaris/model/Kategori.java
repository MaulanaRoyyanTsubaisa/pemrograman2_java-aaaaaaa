package inventaris.model;

/** Model (entity) untuk satu baris tabel kategori. */
public class Kategori {

    private int idKategori;
    private String namaKategori;

    public Kategori() {
    }

    public Kategori(int idKategori, String namaKategori) {
        this.idKategori = idKategori;
        setNamaKategori(namaKategori);
    }

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        if (namaKategori == null || namaKategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori wajib diisi.");
        }
        this.namaKategori = namaKategori.trim();
    }

    /** Teks yang tampil di JComboBox. */
    @Override
    public String toString() {
        return namaKategori;
    }
}
