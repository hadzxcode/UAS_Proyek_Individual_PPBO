package koperasi.dao;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import koperasi.util.Format;
import koperasi.util.Koneksi;

/** Query laporan L1 (struk) dan L2 (rekap per periode). */
public class LaporanDao {

    /** L1: teks struk satu transaksi. */
    public String struk(String no) throws SQLException {
        String sql = "SELECT j.*, p.nama AS pelanggan, p.jenis, t.nama AS kasir, pr.nama AS produk, "
                + "d.jumlah, d.harga_satuan, d.subtotal AS sub_item "
                + "FROM penjualan j "
                + "JOIN pelanggan p ON p.id_pelanggan = j.id_pelanggan "
                + "JOIN petugas t ON t.id_petugas = j.id_petugas "
                + "JOIN detail_penjualan d ON d.no_penjualan = j.no_penjualan "
                + "JOIN produk pr ON pr.kode_produk = d.kode_produk "
                + "WHERE j.no_penjualan = ? ORDER BY d.id_detail";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet r = ps.executeQuery()) {
                if (!r.next()) {
                    throw new SQLException("Penjualan " + no + " tidak ditemukan.");
                }
                String garis = "-".repeat(40) + "\n";
                StringBuilder s = new StringBuilder("          SI-KOPERASI\n     Koperasi Mahasiswa\n" + garis)
                        .append("No       : ").append(no)
                        .append("\nTanggal  : ").append(r.getString("tanggal"))
                        .append("\nKasir    : ").append(r.getString("kasir"))
                        .append("\nPelanggan: ").append(r.getString("pelanggan"))
                        .append(" (").append(r.getString("jenis")).append(")\n").append(garis);
                // Ringkasan diambil dari baris pertama, sebelum kursor bergeser.
                StringBuilder akhir = new StringBuilder(garis)
                        .append(baris("Subtotal", r.getDouble("subtotal")))
                        .append(baris("Diskon", r.getDouble("diskon")))
                        .append(baris("Total bayar", r.getDouble("total_bayar")))
                        .append("Status   : ").append(r.getString("status")).append('\n');
                if ("BELUM_BAYAR".equals(r.getString("status"))) {
                    akhir.append("Jatuh tempo: ").append(r.getString("jatuh_tempo")).append('\n');
                } else if (r.getDouble("denda") > 0) {
                    akhir.append(baris("Denda", r.getDouble("denda")));
                }
                do {
                    s.append(r.getString("produk")).append('\n')
                            .append(baris("  " + r.getBigDecimal("jumlah").stripTrailingZeros().toPlainString()
                                    + " x " + Format.rupiah(r.getDouble("harga_satuan")), r.getDouble("sub_item")));
                } while (r.next());
                return s.append(akhir).toString();
            }
        }
    }

    private static String baris(String label, double nilai) {
        return String.format("%-24s%16s%n", label, Format.rupiah(nilai));
    }

    /** L2: rekap per pelanggan. Detail diringkas dulu agar total_bayar tidak terhitung ganda. */
    public List<Object[]> rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT p.nama, p.jenis, COUNT(*), SUM(d.item), SUM(j.total_bayar), SUM(j.denda) "
                + "FROM penjualan j "
                + "JOIN pelanggan p ON p.id_pelanggan = j.id_pelanggan "
                + "JOIN (SELECT no_penjualan, COUNT(*) AS item FROM detail_penjualan GROUP BY no_penjualan) d "
                + "ON d.no_penjualan = j.no_penjualan "
                + "WHERE j.tanggal >= ? AND j.tanggal < ? "
                + "GROUP BY p.id_pelanggan, p.nama, p.jenis ORDER BY SUM(j.total_bayar) DESC";
        List<Object[]> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir.plusDays(1))); // tanggal akhir ikut dihitung penuh
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    hasil.add(new Object[]{r.getString(1), r.getString(2), r.getInt(3), r.getInt(4),
                            r.getDouble(5), r.getDouble(6)});
                }
            }
        }
        return hasil;
    }
}
