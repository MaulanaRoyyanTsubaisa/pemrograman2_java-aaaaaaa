package inventaris.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Kontrak (interface) operasi CRUD yang wajib dimiliki setiap DAO.
 * Form (view) cukup memanggil method ini tanpa tahu query SQL-nya.
 *
 * @param <T> class model yang dikelola, misalnya Barang atau Kategori
 */
public interface CrudDAO<T> {

    /** Read + pencarian. Kata kunci kosong berarti tampilkan semua data. */
    List<T> cari(String kataKunci) throws SQLException;

    /** Create. */
    void simpan(T data) throws SQLException;

    /** Update. */
    void ubah(T data) throws SQLException;

    /** Delete berdasarkan primary key. */
    void hapus(int id) throws SQLException;

    /** Pola LIKE untuk pencarian: "mi" menjadi "%mi%". */
    static String pola(String kataKunci) {
        return "%" + (kataKunci == null ? "" : kataKunci.trim()) + "%";
    }
}
