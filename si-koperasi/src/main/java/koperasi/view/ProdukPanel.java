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
    private final JButton tambah = tombol("+  Tambah produk", HIJAU, Color.WHITE);

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Kode", "Nama", "Jenis", "Harga", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int r, int k) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public ProdukPanel() {
        super(new BorderLayout(24, 20));
        setBackground(LATAR);
        setBorder(jarak(28, 28, 28, 28));

        JPanel kiriKepala = tumpuk(LATAR,
                label("Produk", Font.BOLD, 30, TEKS),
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

        pesan.setBorder(jarak(8, 2, 0, 0));

        JPanel form = tumpuk(Color.WHITE,
                judul,
                Box.createVerticalStrut(6),
                judulIsian("Kode"), txtKode,
                judulIsian("Nama"), txtNama,
                judulIsian("Jenis"), pilihJenis,
                judulIsian("Harga (per pcs atau per kg, tanpa titik)"), txtHarga,
                judulIsian("Stok (pcs atau kg)"), txtStok,
                judulIsian("Kemasan (produk satuan)"), txtKemasan,
                judulIsian("Berat minimum kg (produk timbang)"), txtMin,
                pesan,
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
            j.addItemListener(e -> aturIsian());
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

        kosongkan();
        muat();
    }

    private static JLabel judulIsian(String teks) {
        JLabel l = label(teks, Font.BOLD, 13, TEKS);
        l.setBorder(jarak(10, 0, 4, 0));
        return l;
    }

    private void aturIsian() {
        boolean satuan = jenis[0].isSelected();
        txtKemasan.setEnabled(satuan);
        txtMin.setEnabled(!satuan);
        txtKemasan.setBackground(satuan ? Color.WHITE : new Color(0xF7F8FA));
        txtMin.setBackground(!satuan ? Color.WHITE : new Color(0xF7F8FA));
        tandaiIsian(txtKemasan, false);
        tandaiIsian(txtMin, false);
        txtKemasan.repaint();
        txtMin.repaint();
    }

    private void muat() {
        final String saring = filter[1].isSelected() ? "SATUAN" : filter[2].isSelected() ? "TIMBANG" : "";
        final String cari = txtCari.getText().trim();
        final String selectedKode = dipilih == null ? null : dipilih.getKode();
        new SwingWorker<Object[], Void>() {
            private String err;
            @Override protected Object[] doInBackground() {
                try {
                    int total = dao.findAll().size();
                    List<Produk> hasil = dao.cari(cari, saring);
                    return new Object[]{total, hasil};
                } catch (SQLException e) {
                    err = e.getMessage();
                    return null;
                }
            }
            @Override protected void done() {
                try {
                    if (err != null) { tampilPesan("Gagal memuat data: " + err); return; }
                    Object[] res = get();
                    if (res == null) return;
                    int total = (Integer) res[0];
                    @SuppressWarnings("unchecked") List<Produk> hasil = (List<Produk>) res[1];
                    data.clear();
                    model.setRowCount(0);
                    int pilihBaris = -1;
                    for (Produk p : hasil) {
                        data.add(p);
                        model.addRow(new Object[]{p.getKode(), p.getNama(),
                                p.getJenis().equals("SATUAN") ? "Satuan" : "Timbang",
                                String.format("Rp %,.0f", p.getHarga()).replace(',', '.'), angka(p.getStok())});
                        if (selectedKode != null && selectedKode.equals(p.getKode())) pilihBaris = data.size() - 1;
                    }
                    jumlah.setText(total + " produk terdaftar, menampilkan " + data.size());
                    if (pilihBaris >= 0) tabel.setRowSelectionInterval(pilihBaris, pilihBaris);
                } catch (Exception e) { /* abaikan */ }
            }
        }.execute();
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
        pesan.setForeground(MERAH);
        pesan.setText("<html><div style='width:260px'>&#9888; " + escape(teks) + "</div></html>");
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void isiForm(Produk p) {
        kosongkanIsian();
        dipilih = p;
        judul.setText("Ubah produk");
        btnSimpan.setText("Simpan perubahan");
        btnHapus.setVisible(true);
        txtKode.setText(p.getKode());
        txtKode.setEditable(false); // kode adalah primary key
        txtKode.setBackground(new Color(0xF7F8FA));
        txtNama.setText(p.getNama());
        txtHarga.setText(angka(p.getHarga()));
        txtStok.setText(angka(p.getStok()));
        jenis[p instanceof Timbang ? 1 : 0].setSelected(true);
        if (p instanceof Satuan s) {
            txtKemasan.setText(s.getKemasan());
        } else if (p instanceof Timbang t) {
            txtMin.setText(angka(t.getMinBeratKg()));
        }
        aturIsian();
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
            tandaiIsian(t, false);
        }
        txtKode.setEditable(true);
        txtKode.setBackground(Color.WHITE);
        txtKemasan.setText("pcs");
        txtMin.setText("0,1");
        jenis[0].setSelected(true);
        aturIsian();
    }

    private void simpan() {
        pesan.setText(" ");
        final Produk p;
        final boolean buatBaru = dipilih == null;
        try {
            String kode = txtKode.getText();
            String nama = txtNama.getText();
            double harga = baca(txtHarga, "Harga");
            double stok = baca(txtStok, "Stok");
            if (jenis[0].isSelected()) {
                if (stok != Math.floor(stok)) {
                    throw new IllegalArgumentException("Stok produk satuan harus bilangan bulat.");
                }
                p = new Satuan(kode, nama, harga, stok, txtKemasan.getText());
            } else {
                p = new Timbang(kode, nama, harga, stok, baca(txtMin, "Berat minimum"));
            }
        } catch (IllegalArgumentException e) {
            tampilPesan(e.getMessage());
            return;
        }

        btnSimpan.setEnabled(false);
        btnSimpan.setText("Menyimpan...");
        new SwingWorker<Void, Void>() {
            private String err;
            private boolean duplikatKode;
            @Override protected Void doInBackground() {
                try {
                    if (buatBaru) dao.insert(p); else dao.update(p);
                } catch (SQLIntegrityConstraintViolationException e) {
                    duplikatKode = true;
                } catch (SQLException e) {
                    err = e.getMessage();
                }
                return null;
            }
            @Override protected void done() {
                btnSimpan.setEnabled(true);
                btnSimpan.setText(buatBaru ? "Simpan produk" : "Simpan perubahan");
                if (duplikatKode) { tampilPesan("Kode produk sudah dipakai."); return; }
                if (err != null) { tampilPesan("Gagal menyimpan: " + err); return; }
                kosongkan();
                muat();
            }
        }.execute();
    }

    private void hapus() {
        if (dipilih == null) return;
        pesan.setText(" ");
        final Produk target = dipilih;
        btnHapus.setEnabled(false);
        new SwingWorker<Integer, Void>() {
            private String err;
            @Override protected Integer doInBackground() {
                try { return dao.jumlahTerjual(target); }
                catch (SQLException e) { err = e.getMessage(); return -1; }
            }
            @Override protected void done() {
                btnHapus.setEnabled(true);
                if (err != null) { tampilPesan("Gagal memeriksa data: " + err); return; }
                int terjual = 0;
                try { terjual = get(); } catch (Exception e) { return; }
                if (terjual > 0) {
                    tampilPesan(target.getNama() + " tidak bisa dihapus karena sudah tercatat di "
                            + terjual + " detail penjualan.");
                    return;
                }
                int konfirmasi = JOptionPane.showConfirmDialog(ProdukPanel.this,
                        "Hapus " + target.getNama() + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (konfirmasi != JOptionPane.YES_OPTION) return;
                new SwingWorker<Void, Void>() {
                    private String err2;
                    @Override protected Void doInBackground() {
                        try { dao.delete(target); } catch (SQLException e) { err2 = e.getMessage(); }
                        return null;
                    }
                    @Override protected void done() {
                        if (err2 != null) { tampilPesan("Gagal menghapus: " + err2); return; }
                        kosongkan();
                        muat();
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
