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
    private final JButton tambah = tombol("+  Tambah pelanggan", HIJAU, Color.WHITE);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Nama", "No. HP", "Jenis", "No. anggota"}, 0) {
        @Override
        public boolean isCellEditable(int r, int k) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public PelangganPanel() {
        super(new BorderLayout(24, 20));
        setBackground(LATAR);
        setBorder(jarak(28, 28, 28, 28));

        JPanel kiriKepala = tumpuk(LATAR,
                label("Pelanggan", Font.BOLD, 30, TEKS),
                Box.createVerticalStrut(4),
                jumlah);
        JPanel kepala = new JPanel(new BorderLayout(12, 0));
        kepala.setOpaque(false);
        kepala.add(kiriKepala, BorderLayout.WEST);
        JPanel aksiKepala = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        aksiKepala.setOpaque(false);
        aksiKepala.add(tambah);
        kepala.add(aksiKepala, BorderLayout.EAST);

        JPanel filterWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterWrap.setOpaque(false);
        for (JToggleButton f : filter) filterWrap.add(f);

        JPanel alat = new JPanel(new GridBagLayout());
        alat.setOpaque(false);
        GridBagConstraints ag = new GridBagConstraints();
        ag.gridx = 0; ag.gridy = 0; ag.weightx = 1; ag.fill = GridBagConstraints.HORIZONTAL;
        ag.insets = new Insets(0, 0, 0, 14);
        alat.add(txtCari, ag);
        ag.gridx = 1; ag.weightx = 0; ag.fill = GridBagConstraints.NONE; ag.insets = new Insets(0, 0, 0, 0);
        alat.add(filterWrap, ag);

        JPanel tengah = new JPanel(new BorderLayout(0, 14));
        tengah.setOpaque(false);
        tengah.setMinimumSize(new Dimension(320, 200));
        tengah.add(alat, BorderLayout.NORTH);
        tengah.add(tabel(tabel), BorderLayout.CENTER);

        JButton batal = tombol("Batal", Color.WHITE, TEKS);
        JPanel pilihJenis = new JPanel(new GridLayout(1, 2, 0, 0));
        pilihJenis.setOpaque(false);
        pilihJenis.add(jenis[0]);
        pilihJenis.add(jenis[1]);

        JPanel form = tumpuk(Color.WHITE,
                judul,
                Box.createVerticalStrut(6),
                judulWajib("Nama", "wajib diisi"), txtNama, errNama,
                judulIsian("No. HP"), txtHp,
                label("Hanya angka, 10 sampai 13 digit.", Font.PLAIN, 12, ABU),
                errHp,
                judulIsian("Jenis"), pilihJenis,
                judulWajib("No. anggota", "wajib untuk anggota"), txtNo, errNo,
                Box.createVerticalStrut(4), errUmum,
                Box.createVerticalStrut(8));

        JScrollPane gulirForm = new JScrollPane(form);
        gulirForm.setBorder(null);
        gulirForm.getViewport().setBackground(Color.WHITE);
        gulirForm.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        gulirForm.getVerticalScrollBar().setUnitIncrement(16);

        JPanel aksiForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        aksiForm.setBackground(Color.WHITE);
        aksiForm.add(btnSimpan);
        aksiForm.add(batal);
        aksiForm.add(btnHapus);
        JPanel aksiWrap = new JPanel(new BorderLayout());
        aksiWrap.setBackground(Color.WHITE);
        aksiWrap.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xECEFF2)),
                jarak(16, 0, 0, 0)));
        aksiWrap.add(aksiForm, BorderLayout.WEST);

        JPanel kartu = new JPanel(new BorderLayout(0, 0));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(GARIS, 1, 12),
                jarak(20, 20, 20, 20)));
        kartu.setMinimumSize(new Dimension(300, 200));
        kartu.setPreferredSize(new Dimension(360, 0));
        kartu.add(gulirForm, BorderLayout.CENTER);
        kartu.add(aksiWrap, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tengah, kartu);
        split.setResizeWeight(0.72);
        split.setDividerSize(10);
        split.setBorder(null);
        split.setContinuousLayout(true);
        split.setOpaque(false);

        add(kepala, BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);

        tambah.addActionListener(e -> kosongkan());
        batal.addActionListener(e -> kosongkan());
        btnSimpan.addActionListener(e -> simpan());
        btnHapus.addActionListener(e -> hapus());
        for (JToggleButton f : filter) {
            f.addActionListener(e -> muat());
        }
        for (JToggleButton j : jenis) {
            j.addItemListener(e -> {
                txtNo.setEnabled(jenis[1].isSelected());
                tandaiIsian(txtNo, false);
                if (!jenis[1].isSelected()) { errNo.setVisible(false); }
            });
        }
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { muat(); }
            public void removeUpdate(DocumentEvent e) { muat(); }
            public void changedUpdate(DocumentEvent e) { muat(); }
        });
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = tabel.getSelectedRow();
            if (r >= 0 && r < data.size()) {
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
        JLabel kiri = judulIsian(judul);
        p.add(kiri, BorderLayout.WEST);
        JLabel k = label(keterangan, Font.PLAIN, 12, ABU);
        k.setBorder(jarak(14, 0, 6, 0));
        p.add(k, BorderLayout.EAST);
        return p;
    }

    private static JLabel galat() {
        JLabel l = label("", Font.PLAIN, 13, MERAH);
        l.setVisible(false);
        l.setBorder(jarak(4, 2, 0, 0));
        return l;
    }

    private void muat() {
        // ambil nilai filter di EDT, query di background
        final String cari = txtCari.getText().trim();
        final boolean fUmum = filter[1].isSelected();
        final boolean fAnggota = filter[2].isSelected();
        final int selectedId = dipilih == null ? -1 : dipilih.getIdPelanggan();
        new SwingWorker<Object[], Void>() {
            private String err;
            @Override protected Object[] doInBackground() {
                try {
                    List<Pelanggan> semua = dao.findAll();
                    List<Pelanggan> hasil = dao.cari(cari);
                    return new Object[]{semua, hasil};
                } catch (SQLException e) {
                    err = e.getMessage();
                    return null;
                }
            }
            @Override protected void done() {
                try {
                    if (err != null) { tampilGalat(errUmum, null, "Gagal memuat data: " + err); return; }
                    Object[] res = get();
                    if (res == null) return;
                    @SuppressWarnings("unchecked") List<Pelanggan> semua = (List<Pelanggan>) res[0];
                    @SuppressWarnings("unchecked") List<Pelanggan> hasil = (List<Pelanggan>) res[1];
                    data.clear();
                    model.setRowCount(0);
                    int pilihBaris = -1;
                    for (Pelanggan p : hasil) {
                        boolean anggota = p instanceof AnggotaKoperasi;
                        if (fUmum && anggota || fAnggota && !anggota) continue;
                        data.add(p);
                        String no = p instanceof AnggotaKoperasi a ? a.getNoAnggota() : "-";
                        model.addRow(new Object[]{p.getNama(), p.getNoHp(), anggota ? "Anggota" : "Umum", no});
                        if (p.getIdPelanggan() == selectedId) pilihBaris = data.size() - 1;
                    }
                    jumlah.setText(semua.size() + " pelanggan terdaftar, menampilkan " + data.size());
                    if (pilihBaris >= 0) {
                        final int r = pilihBaris;
                        tabel.setRowSelectionInterval(r, r);
                    }
                } catch (Exception e) { /* abaikan */ }
            }
        }.execute();
    }

    private void bersihkanGalat() {
        for (JLabel l : new JLabel[]{errNama, errHp, errNo, errUmum}) {
            l.setVisible(false);
            l.setText("");
        }
        for (JTextField t : new JTextField[]{txtNama, txtHp, txtNo}) {
            tandaiIsian(t, false);
        }
    }

    private void tampilGalat(JLabel l, JTextField t, String teks) {
        l.setText("<html><div style='width:260px'>&#9888; " + escape(teks) + "</div></html>");
        l.setVisible(true);
        if (t != null) {
            tandaiIsian(t, true);
        }
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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
        txtNo.setEnabled(p instanceof AnggotaKoperasi);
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
        final boolean buatBaru = dipilih == null;
        final Pelanggan p;
        try {
            p = jenis[1].isSelected()
                    ? new AnggotaKoperasi(id, txtNama.getText(), txtHp.getText(), txtNo.getText(), tgl)
                    : new Umum(id, txtNama.getText(), txtHp.getText());
        } catch (IllegalArgumentException e) {
            String m = e.getMessage();
            if (m != null && m.startsWith("Nama")) {
                tampilGalat(errNama, txtNama, m);
            } else if (m != null && m.startsWith("No. HP")) {
                tampilGalat(errHp, txtHp, m);
            } else {
                tampilGalat(errNo, txtNo, m == null ? "Data tidak valid." : m);
            }
            return;
        }

        btnSimpan.setEnabled(false);
        btnSimpan.setText("Menyimpan...");
        new SwingWorker<Void, Void>() {
            private String errMsg;
            private JTextField errField;
            private JLabel errLabel = errUmum;
            private boolean duplikatNo;
            @Override protected Void doInBackground() {
                try {
                    if (buatBaru) dao.insert(p); else dao.update(p);
                } catch (SQLIntegrityConstraintViolationException e) {
                    duplikatNo = true;
                    errMsg = "No. anggota sudah dipakai.";
                    errLabel = errNo; errField = txtNo;
                } catch (SQLException e) {
                    errMsg = "Gagal menyimpan: " + e.getMessage();
                }
                return null;
            }
            @Override protected void done() {
                btnSimpan.setEnabled(true);
                btnSimpan.setText(buatBaru ? "Simpan pelanggan" : "Simpan perubahan");
                if (errMsg != null) { tampilGalat(errLabel, errField, errMsg); return; }
                muat();
                kosongkan();
            }
        }.execute();
    }

    private void hapus() {
        if (dipilih == null) return;
        bersihkanGalat();
        final Pelanggan target = dipilih;
        final String nama = target.getNama();
        btnHapus.setEnabled(false);
        new SwingWorker<Integer, Void>() {
            private String err;
            @Override protected Integer doInBackground() {
                try { return dao.jumlahPenjualan(target); }
                catch (SQLException e) { err = e.getMessage(); return -1; }
            }
            @Override protected void done() {
                btnHapus.setEnabled(true);
                if (err != null) { tampilGalat(errUmum, null, "Gagal memeriksa data: " + err); return; }
                int terjual = 0;
                try { terjual = get(); } catch (Exception e) { return; }
                if (terjual > 0) {
                    tampilGalat(errUmum, null, nama + " tidak bisa dihapus karena sudah tercatat di "
                            + terjual + " penjualan.");
                    return;
                }
                int konfirmasi = JOptionPane.showConfirmDialog(PelangganPanel.this,
                        "Hapus " + nama + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (konfirmasi != JOptionPane.YES_OPTION) return;
                new SwingWorker<Void, Void>() {
                    private String err2;
                    @Override protected Void doInBackground() {
                        try { dao.delete(target); } catch (SQLException e) { err2 = e.getMessage(); }
                        return null;
                    }
                    @Override protected void done() {
                        if (err2 != null) { tampilGalat(errUmum, null, "Gagal menghapus: " + err2); return; }
                        muat();
                        kosongkan();
                    }
                }.execute();
            }
        }.execute();
    }

    // border bulat sederhana agar konsisten
    private static class RoundedLineBorder implements javax.swing.border.Border {
        private final Color warna; private final int tebal; private final int arc;
        RoundedLineBorder(Color warna, int tebal, int arc) { this.warna = warna; this.tebal = tebal; this.arc = arc; }
        public Insets getBorderInsets(Component c) { return new Insets(tebal, tebal, tebal, tebal); }
        public boolean isBorderOpaque() { return false; }
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(tebal));
            int off = tebal / 2;
            g2.drawRoundRect(x + off, y + off, width - tebal, height - tebal, arc, arc);
            g2.dispose();
        }
    }
}
