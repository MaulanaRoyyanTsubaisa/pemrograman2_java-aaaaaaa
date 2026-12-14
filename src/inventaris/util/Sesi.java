package inventaris.util;

import inventaris.model.User;

/**
 * Menyimpan pengguna yang sedang login.
 * Dipakai untuk mencatat siapa yang melakukan transaksi dan perubahan harga,
 * serta untuk membatasi menu khusus admin.
 */
public final class Sesi {

    private static User user;

    private Sesi() {
    }

    public static void masuk(User u) {
        user = u;
    }

    public static void keluar() {
        user = null;
    }

    public static boolean sudahLogin() {
        return user != null;
    }

    public static int getIdUser() {
        if (user == null) {
            throw new IllegalStateException("Belum ada pengguna yang login.");
        }
        return user.getIdUser();
    }

    public static String getNamaUser() {
        return user == null ? "-" : user.getNamaUser();
    }

    public static String getRole() {
        return user == null ? "-" : user.getRole();
    }

    public static boolean isAdmin() {
        return user != null && user.isAdmin();
    }
}
