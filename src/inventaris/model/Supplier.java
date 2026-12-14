package inventaris.model;

/** Model (entity) untuk satu baris tabel supplier. */
public class Supplier {

    private int idSupplier;
    private String namaSupplier;
    private String alamat;
    private String noTelp;

    public Supplier() {
    }

    public Supplier(int idSupplier, String namaSupplier, String alamat, String noTelp) {
        this.idSupplier = idSupplier;
        setNamaSupplier(namaSupplier);
        setAlamat(alamat);
        setNoTelp(noTelp);
    }

    public int getIdSupplier() {
        return idSupplier;
    }

    public void setIdSupplier(int idSupplier) {
        this.idSupplier = idSupplier;
    }

    public String getNamaSupplier() {
        return namaSupplier;
    }

    public void setNamaSupplier(String namaSupplier) {
        if (namaSupplier == null || namaSupplier.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama supplier wajib diisi.");
        }
        this.namaSupplier = namaSupplier.trim();
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat == null ? "" : alamat.trim();
    }

    public String getNoTelp() {
        return noTelp;
    }

    public void setNoTelp(String noTelp) {
        String telp = noTelp == null ? "" : noTelp.trim();
        if (!telp.matches("[0-9+\\- ]*")) {
            throw new IllegalArgumentException("Nomor telepon hanya boleh berisi angka.");
        }
        this.noTelp = telp;
    }

    @Override
    public String toString() {
        return namaSupplier;
    }
}
