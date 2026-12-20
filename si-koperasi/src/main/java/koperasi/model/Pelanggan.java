package koperasi.model;

import koperasi.util.Validasi;

/** Superclass pelanggan. Aturan diskon ditentukan subclass (polymorphism). */
public abstract class Pelanggan {

    private int idPelanggan;
    private String nama;
    private String noHp = "";

    public Pelanggan() {
    }

    public Pelanggan(int idPelanggan, String nama, String noHp) {
        this.idPelanggan = idPelanggan;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = Validasi.teks(nama, "Nama");
    }

    public String getNoHp() {
        return noHp;
    }

    /** No. HP boleh kosong; bila diisi harus 10 sampai 13 digit angka. */
    public void setNoHp(String noHp) {
        String nilai = noHp == null ? "" : noHp.trim();
        if (!nilai.isEmpty() && !nilai.matches("\\d{10,13}")) {
            throw new IllegalArgumentException("No. HP harus 10 sampai 13 digit angka.");
        }
        this.noHp = nilai;
    }

    /** Persen diskon, misalnya 10 berarti 10%. */
    public abstract double getPersenDiskon();

    /** Nilai kolom pelanggan.jenis. */
    public abstract String getJenis();

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}
