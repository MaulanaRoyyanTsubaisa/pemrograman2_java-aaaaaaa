package inventaris.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Arrays;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash password dengan PBKDF2-HMAC-SHA256 + salt acak (bawaan JDK, tanpa library tambahan).
 * Database hanya menyimpan salt dan hash, tidak pernah password aslinya.
 */
public final class Keamanan {

    private static final int ITERASI = 120_000;
    private static final int PANJANG_BIT = 256;
    private static final SecureRandom ACAK = new SecureRandom();

    private Keamanan() {
    }

    /** Salt acak 16 byte dalam bentuk hex (32 karakter). */
    public static String buatSalt() {
        byte[] salt = new byte[16];
        ACAK.nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    /** Hash 256 bit dalam bentuk hex (64 karakter). */
    public static String hash(char[] password, String saltHex) {
        PBEKeySpec spec = new PBEKeySpec(password, HexFormat.of().parseHex(saltHex), ITERASI, PANJANG_BIT);
        try {
            byte[] hasil = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return HexFormat.of().formatHex(hasil);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia.", e);
        } finally {
            spec.clearPassword();
        }
    }

    /** Membandingkan password yang diketik dengan hash di database (waktu konstan). */
    public static boolean cocok(char[] password, String saltHex, String hashTersimpan) {
        byte[] a = hash(password, saltHex).getBytes();
        byte[] b = hashTersimpan.getBytes();
        return MessageDigest.isEqual(a, b);
    }

    /** Menghapus isi password dari memori setelah dipakai. */
    public static void hapus(char[] password) {
        if (password != null) {
            Arrays.fill(password, '\0');
        }
    }

    /** Alat bantu: java -cp build inventaris.util.Keamanan admin123 */
    public static void main(String[] args) {
        for (String p : args) {
            String salt = buatSalt();
            System.out.println(p + "  salt=" + salt + "  hash=" + hash(p.toCharArray(), salt));
        }
    }
}
