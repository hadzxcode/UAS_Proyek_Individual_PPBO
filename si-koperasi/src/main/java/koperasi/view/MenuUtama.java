package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import koperasi.dao.PenjualanDao;
import koperasi.model.Petugas;

public class MenuUtama extends JFrame {

    private final JPanel isi = new JPanel(new BorderLayout());
    private final JScrollPane gulir = new JScrollPane(isi);
    private final Petugas petugas;
    private final JButton beranda = menu("Beranda");
    private final JButton pelanggan = menu("Pelanggan                 F3");
    private final JButton produk = menu("Produk                      F4");
    private final JButton penjualan = menu("Penjualan baru        F2");
    private final JButton pelunasan = menu("Pelunasan");

    public MenuUtama(Petugas petugas) {
        super("SI-Koperasi");
        this.petugas = petugas;

        JButton keluar = menu("Keluar");
        keluar.putClientProperty("ui.danger", true);
        JPanel atas = tumpuk(Color.WHITE,
                label("SI-Koperasi", Font.BOLD, 22, HIJAU),
                Box.createVerticalStrut(4),
                label("Koperasi Mahasiswa", Font.PLAIN, 13, ABU),
                Box.createVerticalStrut(18),
                beranda,
                Box.createVerticalStrut(6),
                garisMenu(),
                Box.createVerticalStrut(6),
                penjualan,
                pelunasan,
                pelanggan,
                produk,
                nanti("Laporan                    F5"));
        JPanel bawah = tumpuk(Color.WHITE,
                garisMenu(),
                Box.createVerticalStrut(10),
                label(petugas.getNama(), Font.BOLD, 15, TEKS),
                Box.createVerticalStrut(2),
                label("Petugas kasir", Font.PLAIN, 13, ABU),
                Box.createVerticalStrut(10),
                statusDb(HIJAU),
                Box.createVerticalStrut(12),
                keluar);

        JPanel samping = new JPanel(new BorderLayout());
        samping.setBackground(Color.WHITE);
        samping.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, GARIS),
                jarak(24, 18, 18, 18)));
        samping.setMinimumSize(new Dimension(220, 0));
        samping.setPreferredSize(new Dimension(250, 0));
        samping.add(atas, BorderLayout.NORTH);
        samping.add(bawah, BorderLayout.SOUTH);

        isi.setBackground(LATAR);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(LATAR);
        gulir.getVerticalScrollBar().setUnitIncrement(18);
        gulir.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, samping, gulir);
        split.setDividerSize(0);
        split.setBorder(null);
        split.setResizeWeight(0);
        split.setContinuousLayout(true);
        add(split);

        beranda.addActionListener(e -> tampil(beranda, beranda()));
        pelanggan.addActionListener(e -> tampil(pelanggan, new PelangganPanel()));
        produk.addActionListener(e -> tampil(produk, new ProdukPanel()));
        penjualan.addActionListener(e -> tampil(penjualan, new TransaksiPanel(petugas, null)));
        pelunasan.addActionListener(e -> tampil(pelunasan, new PelunasanPanel()));
        keluar.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Keluar dari aplikasi?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                dispose();
            }
        });
        pasangAksi("F3", () -> pelanggan.doClick());
        pasangAksi("F2", () -> penjualan.doClick());
        pasangAksi("F4", () -> produk.doClick());
        beranda.doClick();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(980, 620));
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1280, layar.width), Math.min(800, layar.height));
        setLocationRelativeTo(null);
    }

    private void pasangAksi(String tombol, Runnable aksi) {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tombol), tombol);
        getRootPane().getActionMap().put(tombol, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { aksi.run(); }
        });
    }

    private JButton menu(String teks) {
        JButton b = tombol(teks, Color.WHITE, TEKS);
        b.setHorizontalAlignment(JButton.LEFT);
        b.setBorder(jarak(10, 14, 10, 14));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        return b;
    }

    private static JComponent garisMenu() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(0xE6E9ED));
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return s;
    }

    /** Menu yang dibuat pada hari berikutnya. */
    private JButton nanti(String teks) {
        JButton b = menu(teks);
        b.setEnabled(false);
        b.setToolTipText("Belum tersedia pada versi ini");
        b.setForeground(new Color(0x9AA3AD));
        return b;
    }

    private void tampil(JButton aktif, JComponent halaman) {
        for (JButton b : new JButton[]{beranda, penjualan, pelunasan, pelanggan, produk}) {
            boolean on = b == aktif;
            aturTombol(b, on ? MUDA : Color.WHITE, on ? HIJAU : TEKS);
            b.setFont(font(on ? Font.BOLD : Font.PLAIN, 14));
        }
        isi.removeAll();
        isi.add(transisi(halaman));
        isi.revalidate();
        isi.repaint();
        SwingUtilities.invokeLater(() -> gulir.getVerticalScrollBar().setValue(0));
    }

    private JComponent beranda() {
        int jam = LocalTime.now().getHour();
        String waktu = jam < 11 ? "pagi" : jam < 15 ? "siang" : jam < 18 ? "sore" : "malam";
        String tanggal = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")));

        JButton mulai = tombol("Mulai penjualan baru", Color.WHITE, HIJAU);
        mulai.addActionListener(e -> penjualan.doClick());
        JPanel ajakan = tumpuk(HIJAU,
                label("Ada pembeli di kasir?", Font.BOLD, 24, Color.WHITE),
                Box.createVerticalStrut(10),
                label("<html><div style='width:380px; line-height:1.5;'>Pilih pelanggan, tambahkan produk, lalu simpan. "
                        + "Stok dan diskon dihitung otomatis.</div></html>", Font.PLAIN, 15, new Color(0xE6F2EF)),
                Box.createVerticalStrut(18),
                baris(HIJAU, mulai));
        ajakan.setBorder(jarak(32, 32, 32, 32));

        JButton kelola = menu("<html><div style='padding:2px 0'><b>Kelola pelanggan</b> <span style='color:#7A848F'>F3</span><br>"
                + "<span style='color:#5F6B78;font-weight:normal'>Umum dan Anggota Koperasi</span></div></html>");
        kelola.addActionListener(e -> pelanggan.doClick());
        JButton kelolaProduk = menu("<html><div style='padding:2px 0'><b>Kelola produk</b> <span style='color:#7A848F'>F4</span><br>"
                + "<span style='color:#5F6B78;font-weight:normal'>Satuan dan timbang, beserta stok</span></div></html>");
        kelolaProduk.addActionListener(e -> produk.doClick());
        JButton laporan = nanti("<html><div style='padding:2px 0'><b>Laporan</b> <span style='color:#9AA3AD'>F5</span><br>"
                + "<span style='color:#9AA3AD;font-weight:normal'>Struk dan rekap per periode</span></div></html>");
        JPanel pintas = tumpuk(Color.WHITE, kelola, garisMenu(), kelolaProduk, garisMenu(), laporan);
        pintas.setBorder(BorderFactory.createCompoundBorder(
                new RoundedLineBorder(GARIS, 1, 12),
                jarak(8, 8, 8, 8)));

        JPanel kartu = new JPanel(new GridBagLayout());
        kartu.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 1; gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH; gc.insets = new Insets(0, 0, 0, 24);
        ajakan.setBorder(BorderFactory.createCompoundBorder(new RoundedLineBorder(new Color(0x0C5E50), 1, 14), jarak(32, 32, 32, 32)));
        kartu.add(ajakan, gc);
        gc.gridx = 1; gc.weightx = 0.55; gc.insets = new Insets(0, 0, 0, 0);
        kartu.add(pintas, gc);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"No. penjualan", "Pelanggan", "Jenis", "Waktu", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int k) { return false; }
        };
        JTable tbl = new JTable(model);
        JScrollPane scrollTabel = tabel(tbl);
        JPanel tabelWrap = new JPanel(new BorderLayout());
        tabelWrap.setOpaque(false);
        tabelWrap.add(scrollTabel);

        // muat data terakhir di background
        new SwingWorker<java.util.List<Object[]>, Void>() {
            private String err;
            @Override protected java.util.List<Object[]> doInBackground() {
                try { return new PenjualanDao().terakhir(); }
                catch (SQLException e) { err = e.getMessage(); return java.util.Collections.emptyList(); }
            }
            @Override protected void done() {
                try {
                    if (err != null) {
                        JOptionPane.showMessageDialog(MenuUtama.this, "Gagal memuat penjualan: " + err,
                                "Kesalahan", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    for (Object[] row : get()) model.addRow(row);
                } catch (Exception e) { /* abaikan */ }
            }
        }.execute();

        JPanel kepala = tumpuk(LATAR,
                label("Selamat " + waktu + ", " + sapaan(petugas.getNama()), Font.BOLD, 30, TEKS),
                Box.createVerticalStrut(6),
                label(tanggal, Font.PLAIN, 15, ABU),
                Box.createVerticalStrut(24),
                kartu,
                Box.createVerticalStrut(28),
                label("Penjualan terakhir", Font.BOLD, 19, TEKS),
                Box.createVerticalStrut(12));

        JPanel halaman = new JPanel(new BorderLayout(0, 0));
        halaman.setBackground(LATAR);
        halaman.setBorder(jarak(28, 32, 28, 32));
        halaman.add(kepala, BorderLayout.NORTH);
        halaman.add(tabelWrap, BorderLayout.CENTER);
        return halaman;
    }

    private static String sapaan(String nama) {
        if (nama == null || nama.trim().isEmpty()) return "Petugas";
        String[] parts = nama.trim().split("\\s+");
        return parts[0];
    }

    // border bulat sederhana (duplikat kecil agar tidak tergantung akses private Ui)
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
