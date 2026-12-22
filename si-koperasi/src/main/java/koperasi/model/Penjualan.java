package koperasi.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import koperasi.util.Validasi;

public class Penjualan {

    private String noPenjualan;
    private LocalDateTime tanggal = LocalDateTime.now();
    private Pelanggan pelanggan;   // aggregation: pelanggan hidup tanpa penjualan
    private Petugas petugas;       // association
    private String status = "SELESAI";
    private LocalDate jatuhTempo;
    private LocalDate tanggalBayar;
    private double totalTersimpan = -1;
    private final List<DetailPenjualan> details = new ArrayList<>(); // composition

    public Penjualan() {
    }

    public Penjualan(String noPenjualan, LocalDateTime tanggal, Pelanggan pelanggan, Petugas petugas) {
        setNoPenjualan(noPenjualan);
        setTanggal(tanggal);
        setPelanggan(pelanggan);
        setPetugas(petugas);
    }

    public String getNoPenjualan() {
        return noPenjualan;
    }

    public void setNoPenjualan(String noPenjualan) {
        this.noPenjualan = Validasi.teks(noPenjualan, "No. penjualan");
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal tidak boleh kosong.");
        }
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException("Pelanggan harus dipilih.");
        }
        this.pelanggan = pelanggan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas tidak boleh kosong.");
        }
        this.petugas = petugas;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = Validasi.teks(status, "Status");
    }

    public List<DetailPenjualan> getDetails() {
        return Collections.unmodifiableList(details);
    }

    public void tambahDetail(DetailPenjualan detail) {
        if (detail == null) {
            throw new IllegalArgumentException("Detail tidak boleh kosong.");
        }
        details.add(detail);
    }

    /** Overloading: langsung dari produk dan jumlah. */
    public void tambahDetail(Produk produk, double jumlah) {
        tambahDetail(new DetailPenjualan(produk, jumlah));
    }

    public double getSubtotal() {
        double total = 0;
        for (DetailPenjualan d : details) {
            total += d.getSubtotal();
        }
        return total;
    }

    public double getDiskon() {
        if (pelanggan == null) {
            throw new IllegalStateException("Pelanggan belum dipilih.");
        }
        return Math.round(getSubtotal() * pelanggan.getPersenDiskon() / 100);
    }

    public double getTotalBayar() {
        if (details.isEmpty() && totalTersimpan >= 0) {
            return totalTersimpan; // penjualan lama dibaca dari database
        }
        return getSubtotal() - getDiskon();
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public void setJatuhTempo(LocalDate jatuhTempo) {
        if (jatuhTempo == null) {
            throw new IllegalArgumentException("Jatuh tempo tidak boleh kosong.");
        }
        this.jatuhTempo = jatuhTempo;
    }

    public LocalDate getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(LocalDate tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public void setTotalTersimpan(double totalTersimpan) {
        this.totalTersimpan = totalTersimpan;
    }
}
