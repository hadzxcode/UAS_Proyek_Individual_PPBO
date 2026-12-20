package koperasi.model;

import koperasi.util.Validasi;

public class Timbang extends Produk {

    private double minBeratKg = 0.1;

    public Timbang() {
    }

    public Timbang(String kode, String nama, double hargaPerKg, double stokKg, double minBeratKg) {
        super(kode, nama, hargaPerKg, stokKg);
        setMinBeratKg(minBeratKg);
    }

    public double getMinBeratKg() {
        return minBeratKg;
    }

    public void setMinBeratKg(double minBeratKg) {
        this.minBeratKg = Validasi.positif(minBeratKg, "Berat minimum");
    }

    /** Harga per kg dikali berat (kg), dibulatkan ke rupiah; berat di bawah minimum ditolak. */
    @Override
    public double hitungSubtotal(double berat) {
        Validasi.positif(berat, "Berat");
        if (berat < minBeratKg) {
            throw new IllegalArgumentException("Berat minimal " + minBeratKg + " kg.");
        }
        return Math.round(getHarga() * berat);
    }

    @Override
    public String getJenis() {
        return "TIMBANG";
    }
}
