package koperasi.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import koperasi.model.*;
import koperasi.util.Koneksi;

public class PelangganDao implements Dao<Pelanggan> {

    @Override
    public void insert(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, jenis, no_anggota, tgl_daftar) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama=?, no_hp=?, jenis=?, no_anggota=?, tgl_daftar=? WHERE id_pelanggan=?";
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, p);
            ps.setInt(6, p.getIdPelanggan());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan=?")) {
            ps.setInt(1, p.getIdPelanggan());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> findAll() throws SQLException {
        return cari("");
    }

    /** Cari berdasarkan nama atau nomor anggota. */
    public List<Pelanggan> cari(String kata) throws SQLException {
        String sql = "SELECT * FROM pelanggan WHERE nama LIKE ? OR no_anggota LIKE ? ORDER BY nama";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    int id = r.getInt("id_pelanggan");
                    String nama = r.getString("nama");
                    String hp = r.getString("no_hp");
                    if ("ANGGOTA".equals(r.getString("jenis"))) {
                        hasil.add(new AnggotaKoperasi(id, nama, hp, r.getString("no_anggota"),
                                r.getDate("tgl_daftar").toLocalDate()));
                    } else {
                        hasil.add(new Umum(id, nama, hp));
                    }
                }
            }
        }
        return hasil;
    }

    public int jumlahPenjualan(Pelanggan p) throws SQLException {
        try (Connection c = Koneksi.buka();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM penjualan WHERE id_pelanggan=?")) {
            ps.setInt(1, p.getIdPelanggan());
            try (ResultSet r = ps.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    private void isi(PreparedStatement ps, Pelanggan p) throws SQLException {
        ps.setString(1, p.getNama());
        ps.setString(2, p.getNoHp());
        ps.setString(3, p.getJenis());
        if (p instanceof AnggotaKoperasi a) {
            ps.setString(4, a.getNoAnggota());
            ps.setDate(5, Date.valueOf(a.getTglDaftar()));
        } else {
            ps.setNull(4, Types.VARCHAR);
            ps.setNull(5, Types.DATE);
        }
    }
}
