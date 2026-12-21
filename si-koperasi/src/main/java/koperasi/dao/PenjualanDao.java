package koperasi.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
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
}
