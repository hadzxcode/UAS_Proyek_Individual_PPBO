package koperasi.model;

import java.time.LocalDate;
import koperasi.util.Validasi;

public class AnggotaKoperasi extends Pelanggan {

    private static final double PERSEN_DISKON = 10;

    private String noAnggota;
    private LocalDate tglDaftar = LocalDate.now();

    public AnggotaKoperasi() {
    }

    public AnggotaKoperasi(int idPelanggan, String nama, String noHp, String noAnggota) {
        super(idPelanggan, nama, noHp);
        setNoAnggota(noAnggota);
    }

    public AnggotaKoperasi(int idPelanggan, String nama, String noHp, String noAnggota, LocalDate tglDaftar) {
        this(idPelanggan, nama, noHp, noAnggota);
        setTglDaftar(tglDaftar);
    }

    public String getNoAnggota() {
        return noAnggota;
    }

    public void setNoAnggota(String noAnggota) {
        this.noAnggota = Validasi.teks(noAnggota, "No. anggota");
    }

    public LocalDate getTglDaftar() {
        return tglDaftar;
    }

    public void setTglDaftar(LocalDate tglDaftar) {
        if (tglDaftar == null) {
            throw new IllegalArgumentException("Tanggal daftar tidak boleh kosong.");
        }
        this.tglDaftar = tglDaftar;
    }

    @Override
    public double getPersenDiskon() {
        return PERSEN_DISKON;
    }

    @Override
    public String getJenis() {
        return "ANGGOTA";
    }

    @Override
    public double getPersenDendaPerHari() {
        return 0.5; // anggota lebih ringan: 0,5% per hari
    }
}
