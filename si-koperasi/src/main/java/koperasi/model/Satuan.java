package koperasi.model;

import koperasi.util.Validasi;

public class Satuan extends Produk {

    private String kemasan = "pcs";

    public Satuan() {
    }

    public Satuan(String kode, String nama, double harga, double stok, String kemasan) {
        super(kode, nama, harga, stok);
        setKemasan(kemasan);
    }

    public String getKemasan() {
        return kemasan;
    }

    public void setKemasan(String kemasan) {
        this.kemasan = Validasi.teks(kemasan, "Kemasan");
    }

    /** Harga dikali jumlah; jumlah harus bilangan bulat. */
    @Override
    public double hitungSubtotal(double jumlah) {
        Validasi.positif(jumlah, "Jumlah");
        if (jumlah != Math.floor(jumlah)) {
            throw new IllegalArgumentException("Jumlah produk satuan harus bilangan bulat.");
        }
        return getHarga() * jumlah;
    }

    @Override
    public String getJenis() {
        return "SATUAN";
    }
}
