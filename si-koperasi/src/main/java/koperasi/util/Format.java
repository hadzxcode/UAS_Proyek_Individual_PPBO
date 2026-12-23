package koperasi.util;

import java.util.Locale;

public final class Format {

    private Format() {
    }

    /** 12500 menjadi "Rp 12.500", sama di semua locale komputer. */
    public static String rupiah(double n) {
        return String.format(Locale.US, "Rp %,.0f", n).replace(',', '.');
    }
}
