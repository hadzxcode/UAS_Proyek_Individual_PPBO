package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import koperasi.dao.ProdukDao;
import koperasi.model.*;

/** Halaman CRUD produk (Satuan dan Timbang). */
public class ProdukPanel extends JPanel {

    private final ProdukDao dao = new ProdukDao();
    private final List<Produk> data = new ArrayList<>();
    private Produk dipilih; // null berarti data baru

    private final JTextField txtCari = isian("Cari nama atau kode");
    private final JTextField txtKode = isian("P-000");
    private final JTextField txtNama = isian("Nama produk");
    private final JTextField txtHarga = isian("Contoh: 14000");
    private final JTextField txtStok = isian("Contoh: 50");
    private final JTextField txtKemasan = isian("pcs");
    private final JTextField txtMin = isian("0,1");
    private final JToggleButton[] filter = segmen("Semua", "Satuan", "Timbang");
    private final JToggleButton[] jenis = segmen("Satuan", "Timbang");
    private final JLabel jumlah = label(" ", Font.PLAIN, 15, ABU);
    private final JLabel judul = label("", Font.BOLD, 19, TEKS);
    private final JLabel pesan = label(" ", Font.PLAIN, 13, MERAH);
    private final JButton btnSimpan = tombol("", HIJAU, Color.WHITE);
    private final JButton btnHapus = tombol("Hapus", Color.WHITE, MERAH);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Jenis", "Harga", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int r, int k) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public ProdukPanel() {
        super(new BorderLayout(36, 20));
        setBackground(LATAR);
        setBorder(jarak(32, 36, 32, 36));

        JButton tambah = tombol("+  Tambah produk", HIJAU, Color.WHITE);
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(tumpuk(LATAR, label("Produk", Font.BOLD, 30, TEKS), jumlah), BorderLayout.WEST);
        kepala.add(baris(LATAR, tambah), BorderLayout.EAST);

        JPanel alat = new JPanel(new BorderLayout(18, 0));
        alat.setOpaque(false);
        alat.add(txtCari);
        alat.add(baris(LATAR, filter), BorderLayout.EAST);
        JPanel tengah = new JPanel(new BorderLayout(0, 18));
        tengah.setOpaque(false);
        tengah.add(alat, BorderLayout.NORTH);
        tengah.add(tabel(tabel));

        JButton batal = tombol("Batal", Color.WHITE, TEKS);
        JPanel pilihJenis = new JPanel(new GridLayout(1, 2));
        pilihJenis.add(jenis[0]);
        pilihJenis.add(jenis[1]);
        JPanel form = tumpuk(Color.WHITE, judul,
                judulIsian("Kode"), txtKode,
                judulIsian("Nama"), txtNama,
                judulIsian("Jenis"), pilihJenis,
                judulIsian("Harga (per pcs atau per kg, tanpa titik)"), txtHarga,
                judulIsian("Stok (pcs atau kg)"), txtStok,
                judulIsian("Kemasan (produk satuan)"), txtKemasan,
                judulIsian("Berat minimum kg (produk timbang)"), txtMin,
                pesan);
        JScrollPane gulirForm = new JScrollPane(form);
        gulirForm.setBorder(null);
        gulirForm.getViewport().setBackground(Color.WHITE);
        gulirForm.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulirForm.getVerticalScrollBar().setUnitIncrement(16);
        gulirForm.setMinimumSize(new Dimension(0, 120));
        JPanel kartu = new JPanel(new BorderLayout());
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(kotak(GARIS, 1, 24, 24));
        kartu.setPreferredSize(new Dimension(360, 0));
        kartu.add(gulirForm);
        kartu.add(baris(Color.WHITE, btnSimpan, batal, btnHapus), BorderLayout.SOUTH);

        add(kepala, BorderLayout.NORTH);
        add(tengah);
        add(kartu, BorderLayout.EAST);

        tambah.addActionListener(e -> kosongkan());
        batal.addActionListener(e -> kosongkan());
        btnSimpan.addActionListener(e -> simpan());
        btnHapus.addActionListener(e -> hapus());
        for (JToggleButton f : filter) {
            f.addActionListener(e -> muat());
        }
        for (JToggleButton j : jenis) {
            j.addItemListener(e -> aturIsian());
        }
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { muat(); }
            public void removeUpdate(DocumentEvent e) { muat(); }
            public void changedUpdate(DocumentEvent e) { muat(); }
        });
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r >= 0) {
                isiForm(data.get(r));
            }
        });

        kosongkan();
        muat();
    }

    private static JLabel judulIsian(String teks) {
        JLabel l = label(teks, Font.BOLD, 13, TEKS);
        l.setBorder(jarak(4, 0, 2, 0));
        return l;
    }

    private void aturIsian() {
        txtKemasan.setEnabled(jenis[0].isSelected());
        txtMin.setEnabled(jenis[1].isSelected());
    }

    private void muat() {
        String saring = filter[1].isSelected() ? "SATUAN" : filter[2].isSelected() ? "TIMBANG" : "";
        try {
            int total = dao.findAll().size();
            List<Produk> hasil = dao.cari(txtCari.getText().trim(), saring);
            data.clear();
            model.setRowCount(0);
            for (Produk p : hasil) {
                data.add(p);
                model.addRow(new Object[]{p.getKode(), p.getNama(),
                        p.getJenis().equals("SATUAN") ? "Satuan" : "Timbang",
                        String.format("Rp %,.0f", p.getHarga()).replace(',', '.'), angka(p.getStok())});
            }
            jumlah.setText(total + " produk terdaftar, menampilkan " + data.size());
        } catch (SQLException e) {
            tampilPesan("Gagal memuat data: " + e.getMessage());
        }
    }

    private static String angka(double nilai) {
        return nilai == Math.floor(nilai) ? String.valueOf((long) nilai) : String.valueOf(nilai);
    }

    /** Menerima angka seperti 5 atau 0,25. Titik ribuan (14.000) ditolak. */
    private static double baca(JTextField t, String label) {
        String s = t.getText().trim();
        if (!s.matches("\\d{1,8}([.,]\\d{1,2})?")) {
            throw new IllegalArgumentException(label + " harus angka tanpa titik ribuan.");
        }
        return Double.parseDouble(s.replace(',', '.'));
    }

    private void tampilPesan(String teks) {
        pesan.setText("<html><div style='width:220px'>⚠ " + teks + "</div></html>");
    }

    private void isiForm(Produk p) {
        kosongkanIsian();
        dipilih = p;
        judul.setText("Ubah produk");
        btnSimpan.setText("Simpan perubahan");
        btnHapus.setVisible(true);
        txtKode.setText(p.getKode());
        txtKode.setEditable(false); // kode adalah primary key
        txtNama.setText(p.getNama());
        txtHarga.setText(angka(p.getHarga()));
        txtStok.setText(angka(p.getStok()));
        jenis[p instanceof Timbang ? 1 : 0].setSelected(true);
        if (p instanceof Satuan s) {
            txtKemasan.setText(s.getKemasan());
        } else if (p instanceof Timbang t) {
            txtMin.setText(angka(t.getMinBeratKg()));
        }
    }

    private void kosongkan() {
        tabel.clearSelection();
        kosongkanIsian();
    }

    private void kosongkanIsian() {
        dipilih = null;
        pesan.setText(" ");
        judul.setText("Produk baru");
        btnSimpan.setText("Simpan produk");
        btnHapus.setVisible(false);
        for (JTextField t : new JTextField[]{txtKode, txtNama, txtHarga, txtStok}) {
            t.setText("");
        }
        txtKode.setEditable(true);
        txtKemasan.setText("pcs");
        txtMin.setText("0,1");
        jenis[0].setSelected(true);
        aturIsian();
    }

    private void simpan() {
        pesan.setText(" ");
        try {
            String kode = txtKode.getText();
            String nama = txtNama.getText();
            double harga = baca(txtHarga, "Harga");
            double stok = baca(txtStok, "Stok");
            Produk p;
            if (jenis[0].isSelected()) {
                if (stok != Math.floor(stok)) {
                    throw new IllegalArgumentException("Stok produk satuan harus bilangan bulat.");
                }
                p = new Satuan(kode, nama, harga, stok, txtKemasan.getText());
            } else {
                p = new Timbang(kode, nama, harga, stok, baca(txtMin, "Berat minimum"));
            }
            if (dipilih == null) {
                dao.insert(p);
            } else {
                dao.update(p);
            }
            kosongkan();
            muat();
        } catch (IllegalArgumentException e) {
            tampilPesan(e.getMessage());
        } catch (SQLIntegrityConstraintViolationException e) {
            tampilPesan("Kode produk sudah dipakai.");
        } catch (SQLException e) {
            tampilPesan("Gagal menyimpan: " + e.getMessage());
        }
    }

    private void hapus() {
        pesan.setText(" ");
        try {
            int terjual = dao.jumlahTerjual(dipilih);
            if (terjual > 0) {
                tampilPesan(dipilih.getNama() + " tidak bisa dihapus karena sudah tercatat di "
                        + terjual + " detail penjualan.");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Hapus " + dipilih.getNama() + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.delete(dipilih);
                kosongkan();
                muat();
            }
        } catch (SQLException e) {
            tampilPesan("Gagal menghapus: " + e.getMessage());
        }
    }
}
