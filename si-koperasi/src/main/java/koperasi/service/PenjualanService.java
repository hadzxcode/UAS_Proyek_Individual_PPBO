package koperasi.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import koperasi.dao.PenjualanDao;
import koperasi.model.DetailPenjualan;
import koperasi.model.Penjualan;
import koperasi.util.Koneksi;

/**
 * Aturan bisnis transaksi Hari 4.
 * Seluruh penulisan (header, detail, stok, pelunasan) berada dalam satu
 * transaksi JDBC: setAutoCommit(false) -> commit, atau rollback bila gagal.
 */
public class PenjualanService {

    private final PenjualanDao dao = new PenjualanDao();

    /** Simpan penjualan master-detail dan kurangi stok secara atomik. */
    public String simpan(Penjualan j) throws SQLException {
        if (j.getDetails().isEmpty()) {
            throw new SQLException("Keranjang masih kosong.");
        }
        Connection c = Koneksi.buka();
        try {
            c.setAutoCommit(false);

            String no = dao.nomorBaru(c);
            j.setNoPenjualan(no);
            dao.simpan(c, j);
            for (DetailPenjualan d : j.getDetails()) {
                dao.simpanDetail(c, no, d);
                dao.kurangiStok(c, d.getProduk(), d.getJumlah());
            }

            c.commit();
            return no;
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } catch (RuntimeException e) {
            c.rollback();
            throw new SQLException(e.getMessage(), e);
        } finally {
            try {
                c.setAutoCommit(true);
            } finally {
                c.close();
            }
        }
    }

    /** Hitung denda tanpa menyimpan; dipakai untuk pratinjau di form pelunasan. */
    public double hitungDenda(String noPenjualan, LocalDate tglBayar) throws SQLException {
        try (Connection c = Koneksi.buka()) {
            Penjualan j = dao.cari(c, noPenjualan);
            return j.getPelanggan().hitungDenda(j.getJatuhTempo(), tglBayar, j.getTotalBayar());
        }
    }

    /**
     * Lunasi tagihan. Denda dihitung polimorfis dari jenis pelanggan
     * (lihat Pelanggan.hitungDenda), lalu disimpan bersama status LUNAS.
     *
     * @return nilai denda yang dikenakan
     */
    public double lunasi(String noPenjualan, LocalDate tglBayar) throws SQLException {
        if (tglBayar == null) {
            throw new SQLException("Tanggal bayar harus diisi.");
        }
        Connection c = Koneksi.buka();
        try {
            c.setAutoCommit(false);

            Penjualan j = dao.cari(c, noPenjualan);
            double denda = j.getPelanggan().hitungDenda(
                    j.getJatuhTempo(), tglBayar, j.getTotalBayar());
            dao.lunasi(c, noPenjualan, tglBayar, denda);

            c.commit();
            return denda;
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } catch (RuntimeException e) {
            c.rollback();
            throw new SQLException(e.getMessage(), e);
        } finally {
            try {
                c.setAutoCommit(true);
            } finally {
                c.close();
            }
        }
    }
}
