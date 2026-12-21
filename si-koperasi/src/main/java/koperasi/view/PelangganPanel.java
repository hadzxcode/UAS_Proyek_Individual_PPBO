package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import koperasi.dao.PelangganDao;
import koperasi.model.*;

/** Halaman CRUD pelanggan (Umum dan Anggota Koperasi). */
public class PelangganPanel extends JPanel {

    private final PelangganDao dao = new PelangganDao();
    private final List<Pelanggan> data = new ArrayList<>();
    private Pelanggan dipilih; // null berarti data baru

    private final JTextField txtCari = isian("Cari nama atau no. anggota");
    private final JTextField txtNama = isian("Nama lengkap");
    private final JTextField txtHp = isian("08xxxxxxxxxx");
    private final JTextField txtNo = isian("KP-0000");
    private final JToggleButton[] filter = segmen("Semua", "Umum", "Anggota");
    private final JToggleButton[] jenis = segmen("Umum", "Anggota");
    private final JLabel jumlah = label(" ", Font.PLAIN, 15, ABU);
    private final JLabel judul = label("", Font.BOLD, 19, TEKS);
    private final JLabel errNama = galat(), errHp = galat(), errNo = galat(), errUmum = galat();
    private final JButton btnSimpan = tombol("", HIJAU, Color.WHITE);
    private final JButton btnHapus = tombol("Hapus", Color.WHITE, MERAH);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Nama", "No. HP", "Jenis", "No. anggota"}, 0) {
        @Override
        public boolean isCellEditable(int r, int k) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public PelangganPanel() {
        super(new BorderLayout(36, 20));
        setBackground(LATAR);
        setBorder(jarak(32, 36, 32, 36));

        JButton tambah = tombol("+  Tambah pelanggan", HIJAU, Color.WHITE);
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(tumpuk(LATAR, label("Pelanggan", Font.BOLD, 30, TEKS), jumlah), BorderLayout.WEST);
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
                judulWajib("Nama", "wajib diisi"), txtNama, errNama,
                judulIsian("No. HP"), txtHp, label("Hanya angka, 10 sampai 13 digit.", Font.PLAIN, 12, ABU), errHp,
                judulIsian("Jenis"), pilihJenis,
                judulWajib("No. anggota", "wajib untuk anggota"), txtNo, errNo, errUmum);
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
            j.addItemListener(e -> txtNo.setEnabled(jenis[1].isSelected()));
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

        muat();
        kosongkan();
    }

    private static JLabel judulIsian(String teks) {
        JLabel l = label(teks, Font.BOLD, 14, TEKS);
        l.setBorder(jarak(14, 0, 6, 0));
        return l;
    }

    /** Judul isian dengan keterangan di sisi kanan. */
    private static JPanel judulWajib(String judul, String keterangan) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(judulIsian(judul), BorderLayout.WEST);
        JLabel k = label(keterangan, Font.PLAIN, 12, ABU);
        k.setBorder(jarak(14, 0, 6, 0));
        p.add(k, BorderLayout.EAST);
        return p;
    }

    private static JLabel galat() {
        JLabel l = label("", Font.PLAIN, 13, MERAH);
        l.setVisible(false);
        return l;
    }

    private void muat() {
        try {
            List<Pelanggan> semua = dao.findAll();
            data.clear();
            model.setRowCount(0);
            for (Pelanggan p : dao.cari(txtCari.getText().trim())) {
                boolean anggota = p instanceof AnggotaKoperasi;
                if (filter[1].isSelected() && anggota || filter[2].isSelected() && !anggota) {
                    continue;
                }
                data.add(p);
                String no = p instanceof AnggotaKoperasi a ? a.getNoAnggota() : "-";
                model.addRow(new Object[]{p.getNama(), p.getNoHp(), anggota ? "Anggota" : "Umum", no});
            }
            jumlah.setText(semua.size() + " pelanggan terdaftar, menampilkan " + data.size());
        } catch (SQLException e) {
            tampilGalat(errUmum, null, "Gagal memuat data: " + e.getMessage());
        }
    }

    private void bersihkanGalat() {
        for (JLabel l : new JLabel[]{errNama, errHp, errNo, errUmum}) {
            l.setVisible(false);
        }
        for (JTextField t : new JTextField[]{txtNama, txtHp, txtNo}) {
            t.setBorder(kotak(GARIS, 1, 9, 12));
        }
    }

    private void tampilGalat(JLabel l, JTextField t, String teks) {
        l.setText("<html><div style='width:220px'>⚠ " + teks + "</div></html>");
        l.setVisible(true);
        if (t != null) {
            t.setBorder(kotak(MERAH, 2, 8, 11));
        }
    }

    private void isiForm(Pelanggan p) {
        bersihkanGalat();
        dipilih = p;
        judul.setText("Ubah pelanggan");
        btnSimpan.setText("Simpan perubahan");
        btnHapus.setVisible(true);
        txtNama.setText(p.getNama());
        txtHp.setText(p.getNoHp());
        jenis[p instanceof AnggotaKoperasi ? 1 : 0].setSelected(true);
        txtNo.setText(p instanceof AnggotaKoperasi a ? a.getNoAnggota() : "");
    }

    private void kosongkan() {
        bersihkanGalat();
        tabel.clearSelection();
        dipilih = null;
        judul.setText("Pelanggan baru");
        btnSimpan.setText("Simpan pelanggan");
        btnHapus.setVisible(false);
        txtNama.setText("");
        txtHp.setText("");
        txtNo.setText("");
        jenis[0].setSelected(true);
        txtNo.setEnabled(false);
    }

    private void simpan() {
        bersihkanGalat();
        int id = dipilih == null ? 0 : dipilih.getIdPelanggan();
        LocalDate tgl = dipilih instanceof AnggotaKoperasi a ? a.getTglDaftar() : LocalDate.now();
        try {
            Pelanggan p = jenis[1].isSelected()
                    ? new AnggotaKoperasi(id, txtNama.getText(), txtHp.getText(), txtNo.getText(), tgl)
                    : new Umum(id, txtNama.getText(), txtHp.getText());
            if (dipilih == null) {
                dao.insert(p);
            } else {
                dao.update(p);
            }
            muat();
            kosongkan();
        } catch (IllegalArgumentException e) {
            String m = e.getMessage();
            if (m.startsWith("Nama")) {
                tampilGalat(errNama, txtNama, m);
            } else if (m.startsWith("No. HP")) {
                tampilGalat(errHp, txtHp, m);
            } else {
                tampilGalat(errNo, txtNo, m);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            tampilGalat(errNo, txtNo, "No. anggota sudah dipakai.");
        } catch (SQLException e) {
            tampilGalat(errUmum, null, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void hapus() {
        bersihkanGalat();
        String nama = dipilih.getNama();
        try {
            int terjual = dao.jumlahPenjualan(dipilih);
            if (terjual > 0) {
                tampilGalat(errUmum, null, nama + " tidak bisa dihapus karena sudah tercatat di "
                        + terjual + " penjualan.");
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Hapus " + nama + "?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dao.delete(dipilih);
                muat();
                kosongkan();
            }
        } catch (SQLException e) {
            tampilGalat(errUmum, null, "Gagal menghapus: " + e.getMessage());
        }
    }
}
