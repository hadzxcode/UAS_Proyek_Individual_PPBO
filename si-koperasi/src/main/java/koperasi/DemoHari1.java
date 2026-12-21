package koperasi;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import koperasi.model.AnggotaKoperasi;
import koperasi.model.Pelanggan;
import koperasi.model.Penjualan;
import koperasi.model.Petugas;
import koperasi.model.Produk;
import koperasi.model.Satuan;
import koperasi.model.Timbang;
import koperasi.model.Umum;

/** Demo Hari 1: polymorphism, upcasting, dan validasi, semua di konsol. */
public class DemoHari1 {

    private static final Locale ID = Locale.forLanguageTag("id-ID");

    public static void main(String[] args) {
        Produk beras = new Timbang("P-001", "Beras Premium", 14000, 50, 0.1);
        Produk buku = new Satuan("P-014", "Buku Tulis A5", 6000, 120, "pcs");
        Produk pulpen = new Satuan("P-020", "Pulpen Gel", 3500, 200, "pcs");

        System.out.println("== 1. Subtotal produk (upcasting ke Produk) ==");
        List<Produk> daftar = List.of(beras, buku, pulpen);
        double[] jumlah = {2.5, 4, 2};
        for (int i = 0; i < daftar.size(); i++) {
            Produk p = daftar.get(i);
            System.out.println(String.format(ID, "%-8s %-15s x %5.2f = %s",
                    p.getJenis(), p.getNama(), jumlah[i], rp(p.hitungSubtotal(jumlah[i]))));
        }

        System.out.println("\n== 2. Diskon pelanggan (upcasting ke Pelanggan) ==");
        List<Pelanggan> pelanggan = List.of(
                new Umum(1, "Rudi Hartono", "081398765432"),
                new AnggotaKoperasi(2, "Budi Santoso", "081234567890", "KP-0001"));
        for (Pelanggan p : pelanggan) {
            System.out.println(String.format(ID, "%-8s %-15s diskon %.0f%%",
                    p.getJenis(), p.getNama(), p.getPersenDiskon()));
        }

        System.out.println("\n== 3. Penjualan: subtotal, diskon, total ==");
        Petugas kasir = new Petugas(1, "kasir01", "kasir123", "Jihad Al Qudsi");
        double[] harapan = {66000, 59400};
        for (int i = 0; i < pelanggan.size(); i++) {
            Penjualan pj = new Penjualan("PJ-DEMO-00" + (i + 1), LocalDateTime.now(), pelanggan.get(i), kasir);
            pj.tambahDetail(beras, 2.5);
            pj.tambahDetail(buku, 4);
            pj.tambahDetail(pulpen, 2);
            System.out.println(String.format(ID, "%s | subtotal %s | diskon %s | total %s | %s",
                    pelanggan.get(i).getNama(), rp(pj.getSubtotal()), rp(pj.getDiskon()),
                    rp(pj.getTotalBayar()), pj.getTotalBayar() == harapan[i] ? "OK" : "GAGAL"));
        }

        System.out.println("\n== 4. Validasi (harus ditolak) ==");
        cobaTolak("stok negatif", () -> buku.setStok(-1));
        cobaTolak("nama kosong", () -> buku.setNama(" "));
        cobaTolak("berat di bawah minimum", () -> beras.hitungSubtotal(0.05));
        cobaTolak("jumlah satuan pecahan", () -> buku.hitungSubtotal(1.5));
        cobaTolak("no. HP salah", () -> pelanggan.get(0).setNoHp("123"));
    }

    private static void cobaTolak(String kasus, Runnable aksi) {
        try {
            aksi.run();
            System.out.println("GAGAL, tidak ditolak: " + kasus);
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak (" + kasus + "): " + e.getMessage());
        }
    }

    private static String rp(double nilai) {
        return String.format(ID, "Rp %,.0f", nilai);
    }
}
