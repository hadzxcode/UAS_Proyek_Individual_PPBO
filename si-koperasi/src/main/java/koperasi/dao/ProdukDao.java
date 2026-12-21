package koperasi.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import koperasi.model.*;
import koperasi.util.Koneksi;

public class ProdukDao implements Dao<Produk> {

    @Override
    public void insert(Produk p) throws SQLException {
        jalankan("INSERT INTO produk (nama, harga, stok, jenis, kemasan, min_berat_kg, kode_produk) "
                + "VALUES (?,?,?,?,?,?,?)", p);
    }

    @Override
    public void update(Produk p) throws SQLException {
        jalankan("UPDATE produk SET nama=?, harga=?, stok=?, jenis=?, kemasan=?, min_berat_kg=? "
                + "WHERE kode_produk=?", p);
    }

    @Override
    public void delete(Produk p) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM produk WHERE kode_produk=?")) {
            ps.setString(1, p.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Produk> findAll() throws SQLException {
        return cari("");
    }

    /** Cari berdasarkan nama atau kode. */
    public List<Produk> cari(String kata) throws SQLException {
        return cari(kata, "");
    }

    /** Overloading: sama, ditambah filter jenis. Jenis kosong berarti semua. */
    public List<Produk> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT * FROM produk WHERE (nama LIKE ? OR kode_produk LIKE ?) "
                + "AND (? = '' OR jenis = ?) ORDER BY kode_produk";
        List<Produk> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            ps.setString(3, jenis);
            ps.setString(4, jenis);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    String kode = r.getString("kode_produk");
                    String nama = r.getString("nama");
                    double harga = r.getDouble("harga");
                    double stok = r.getDouble("stok");
                    if ("SATUAN".equals(r.getString("jenis"))) {
                        hasil.add(new Satuan(kode, nama, harga, stok, r.getString("kemasan")));
                    } else {
                        hasil.add(new Timbang(kode, nama, harga, stok, r.getDouble("min_berat_kg")));
                    }
                }
            }
        }
        return hasil;
    }

    public int jumlahTerjual(Produk p) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM detail_penjualan WHERE kode_produk=?")) {
            ps.setString(1, p.getKode());
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    private void jalankan(String sql, Produk p) throws SQLException {
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setDouble(2, p.getHarga());
            ps.setDouble(3, p.getStok());
            ps.setString(4, p.getJenis());
            if (p instanceof Satuan s) {
                ps.setString(5, s.getKemasan());
                ps.setNull(6, Types.DECIMAL);
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setDouble(6, ((Timbang) p).getMinBeratKg());
            }
            ps.setString(7, p.getKode());
            ps.executeUpdate();
        }
    }
}
