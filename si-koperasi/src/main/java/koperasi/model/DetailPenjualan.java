package koperasi.model;

import koperasi.util.Validasi;

/** Satu baris produk dalam Penjualan (composition: tidak berdiri sendiri). */
public class DetailPenjualan {

    private Produk produk;
    private double jumlah;
    private double hargaSatuan;
    private double subtotal;

    public DetailPenjualan() {
    }

    public DetailPenjualan(Produk produk, double jumlah) {
        setProduk(produk);
        setJumlah(jumlah);
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException("Produk tidak boleh kosong.");
        }
        if (jumlah > 0) {
            subtotal = produk.hitungSubtotal(jumlah);
        }
        this.produk = produk;
        this.hargaSatuan = produk.getHarga();
    }

    public double getJumlah() {
        return jumlah;
    }

    /** Subtotal dihitung ulang lewat produk.hitungSubtotal() (dynamic binding). */
    public void setJumlah(double jumlah) {
        Validasi.positif(jumlah, "Jumlah");
        if (produk != null) {
            subtotal = produk.hitungSubtotal(jumlah);
        }
        this.jumlah = jumlah;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        this.hargaSatuan = Validasi.tidakNegatif(hargaSatuan, "Harga satuan");
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = Validasi.tidakNegatif(subtotal, "Subtotal");
    }
}
