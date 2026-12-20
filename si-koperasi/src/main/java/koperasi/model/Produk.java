package koperasi.model;

import koperasi.util.Validasi;

/** Superclass produk. Cara menghitung subtotal ditentukan subclass (polymorphism). */
public abstract class Produk {

    private String kode;
    private String nama;
    private double harga;
    private double stok;

    public Produk() {
    }

    public Produk(String kode, String nama, double harga, double stok) {
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = Validasi.teks(kode, "Kode produk");
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.teks(nama, "Nama produk");
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = Validasi.tidakNegatif(harga, "Harga");
    }

    public double getStok() {
        return stok;
    }

    public void setStok(double stok) {
        this.stok = Validasi.tidakNegatif(stok, "Stok");
    }

    /** Subtotal untuk jumlah (pcs) atau berat (kg) yang dibeli. */
    public abstract double hitungSubtotal(double jumlah);

    /** Nilai kolom produk.jenis. */
    public abstract String getJenis();

    @Override
    public String toString() {
        return kode + " " + nama;
    }
}
