package koperasi.model;

public class Umum extends Pelanggan {

    public Umum() {
    }

    public Umum(int idPelanggan, String nama, String noHp) {
        super(idPelanggan, nama, noHp);
    }

    @Override
    public double getPersenDiskon() {
        return 0;
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }

    @Override
    public double getPersenDendaPerHari() {
        return 1; // 1% per hari
    }
}
