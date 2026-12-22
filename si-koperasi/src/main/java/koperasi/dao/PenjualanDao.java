package koperasi.dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import koperasi.model.*;
import koperasi.util.Koneksi;

public class PenjualanDao {

    /** Lima penjualan terbaru untuk halaman Beranda. */
    public List<Object[]> terakhir() throws SQLException {
        String sql = "SELECT j.no_penjualan, p.nama, p.jenis, DATE_FORMAT(j.tanggal, '%H.%i'), j.total_bayar "
                + "FROM penjualan j JOIN pelanggan p ON p.id_pelanggan = j.id_pelanggan "
                + "ORDER BY j.tanggal DESC LIMIT 5";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                hasil.add(new Object[]{r.getString(1), r.getString(2), r.getString(3), r.getString(4),
                        String.format("Rp %,.0f", r.getDouble(5)).replace(',', '.')});
            }
        }
        return hasil;
    }

    // Semua method di bawah memakai Connection milik service, supaya ikut satu transaksi.

    /** Nomor berikutnya untuk hari ini, misalnya PJ-20261222-001. */
    public String nomorBaru(Connection c) throws SQLException {
        String awal = "PJ-" + LocalDate.now().toString().replace("-", "") + "-";
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM penjualan WHERE no_penjualan LIKE ?")) {
            ps.setString(1, awal + "%");
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                return awal + String.format("%03d", r.getInt(1) + 1);
            }
        }
    }

    public void simpan(Connection c, Penjualan j) throws SQLException {
        String sql = "INSERT INTO penjualan (no_penjualan, tanggal, id_pelanggan, id_petugas, subtotal, diskon, "
                + "total_bayar, status, jatuh_tempo, tgl_bayar, denda) VALUES (?,?,?,?,?,?,?,?,?,?,0)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, j.getNoPenjualan());
            ps.setTimestamp(2, Timestamp.valueOf(j.getTanggal()));
            ps.setInt(3, j.getPelanggan().getIdPelanggan());
            ps.setInt(4, j.getPetugas().getIdPetugas());
            ps.setDouble(5, j.getSubtotal());
            ps.setDouble(6, j.getDiskon());
            ps.setDouble(7, j.getTotalBayar());
            ps.setString(8, j.getStatus());
            ps.setObject(9, j.getJatuhTempo() == null ? null : Date.valueOf(j.getJatuhTempo()));
            ps.setObject(10, j.getTanggalBayar() == null ? null : Date.valueOf(j.getTanggalBayar()));
            ps.executeUpdate();
        }
    }

    public void simpanDetail(Connection c, String no, DetailPenjualan d) throws SQLException {
        String sql = "INSERT INTO detail_penjualan (no_penjualan, kode_produk, jumlah, harga_satuan, subtotal) "
                + "VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            ps.setString(2, d.getProduk().getKode());
            ps.setDouble(3, d.getJumlah());
            ps.setDouble(4, d.getHargaSatuan());
            ps.setDouble(5, d.getSubtotal());
            ps.executeUpdate();
        }
    }

    /** Stok dikurangi hanya bila cukup; kalau tidak, service akan rollback. */
    public void kurangiStok(Connection c, Produk p, double jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE produk SET stok = stok - ? WHERE kode_produk = ? AND stok >= ?")) {
            ps.setDouble(1, jumlah);
            ps.setString(2, p.getKode());
            ps.setDouble(3, jumlah);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Stok " + p.getNama() + " tidak cukup.");
            }
        }
    }

    /** Membaca satu penjualan (tanpa detail) untuk pelunasan. */
    public Penjualan cari(Connection c, String no) throws SQLException {
        String sql = "SELECT j.*, p.nama, p.no_hp, p.jenis, p.no_anggota, p.tgl_daftar "
                + "FROM penjualan j JOIN pelanggan p ON p.id_pelanggan = j.id_pelanggan WHERE j.no_penjualan = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) {
                    throw new SQLException("Penjualan " + no + " tidak ditemukan.");
                }
                int id = r.getInt("id_pelanggan");
                Pelanggan pel = "ANGGOTA".equals(r.getString("jenis"))
                        ? new AnggotaKoperasi(id, r.getString("nama"), r.getString("no_hp"),
                                r.getString("no_anggota"), r.getDate("tgl_daftar").toLocalDate())
                        : new Umum(id, r.getString("nama"), r.getString("no_hp"));
                Penjualan j = new Penjualan();
                j.setNoPenjualan(no);
                j.setPelanggan(pel);
                j.setStatus(r.getString("status"));
                if (r.getDate("jatuh_tempo") != null) {
                    j.setJatuhTempo(r.getDate("jatuh_tempo").toLocalDate());
                }
                j.setTotalTersimpan(r.getDouble("total_bayar"));
                return j;
            }
        }
    }

    public void lunasi(Connection c, String no, LocalDate tglBayar, double denda) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE penjualan SET status='LUNAS', tgl_bayar=?, denda=? "
                + "WHERE no_penjualan=? AND status='BELUM_BAYAR'")) {
            ps.setDate(1, Date.valueOf(tglBayar));
            ps.setDouble(2, denda);
            ps.setString(3, no);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Tagihan " + no + " sudah lunas atau tidak ada.");
            }
        }
    }

    /** Tagihan belum lunas untuk form pelunasan. */
    public List<Object[]> belumBayar() throws SQLException {
        String sql = "SELECT j.no_penjualan, p.nama, p.jenis, j.jatuh_tempo, j.total_bayar, j.status "
                + "FROM penjualan j JOIN pelanggan p ON p.id_pelanggan = j.id_pelanggan "
                + "WHERE j.status = 'BELUM_BAYAR' ORDER BY j.jatuh_tempo";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            while (r.next()) {
                hasil.add(new Object[]{r.getString(1), r.getString(2), r.getString(3), r.getString(4),
                        String.format(java.util.Locale.US, "Rp %,.0f", r.getDouble(5)).replace(',', '.'),
                        r.getString(6)});
            }
        }
        return hasil;
    }
}
