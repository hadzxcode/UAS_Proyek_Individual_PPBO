package koperasi.util;

/** Pemeriksaan nilai yang dipakai setter di semua class model. */
public final class Validasi {

    private Validasi() {
    }

    public static String teks(String nilai, String label) {
        if (nilai == null || nilai.isBlank()) {
            throw new IllegalArgumentException(label + " tidak boleh kosong.");
        }
        return nilai.trim();
    }

    public static double tidakNegatif(double nilai, String label) {
        if (!(nilai >= 0)) {
            throw new IllegalArgumentException(label + " tidak boleh negatif.");
        }
        return nilai;
    }

    public static double positif(double nilai, String label) {
        if (!(nilai > 0)) {
            throw new IllegalArgumentException(label + " harus lebih dari 0.");
        }
        return nilai;
    }
}
