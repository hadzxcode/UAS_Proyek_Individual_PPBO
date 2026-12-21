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

    public MenuUtama(Petugas petugas) {
        super("SI-Koperasi");
        this.petugas = petugas;

        JButton keluar = menu("Keluar");
        JPanel atas = tumpuk(Color.WHITE,
                label("SI-Koperasi", Font.BOLD, 22, HIJAU),
                label("<html>Koperasi Mahasiswa<br><br></html>", Font.PLAIN, 13, ABU),
                beranda, new JSeparator(),
                nanti("Penjualan baru        F2"), pelanggan,
                produk, nanti("Laporan                    F5"));
        JPanel bawah = tumpuk(Color.WHITE, new JSeparator(),
                label(petugas.getNama(), Font.BOLD, 15, TEKS),
                label("Petugas kasir", Font.PLAIN, 13, ABU), statusDb(HIJAU), keluar);
        JPanel samping = new JPanel(new BorderLayout());
        samping.setBackground(Color.WHITE);
        samping.setBorder(jarak(24, 18, 14, 18));
        samping.setPreferredSize(new Dimension(235, 0));
        samping.add(atas, BorderLayout.NORTH);
        samping.add(bawah, BorderLayout.SOUTH);

        gulir.setBorder(null);
        gulir.getViewport().setBackground(LATAR);
        gulir.getVerticalScrollBar().setUnitIncrement(16);

        add(samping, BorderLayout.WEST);
        add(gulir);
        beranda.addActionListener(e -> tampil(beranda, beranda()));
        pelanggan.addActionListener(e -> tampil(pelanggan, new PelangganPanel()));
        produk.addActionListener(e -> tampil(produk, new ProdukPanel()));
        keluar.addActionListener(e -> {
            new LoginForm().setVisible(true);
            dispose();
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F3"), "f3");
        getRootPane().getActionMap().put("f3", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pelanggan.doClick();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F4"), "f4");
        getRootPane().getActionMap().put("f4", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                produk.doClick();
            }
        });
        beranda.doClick();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1280, layar.width), Math.min(800, layar.height));
        setLocationRelativeTo(null);
    }

    private JButton menu(String teks) {
        JButton b = tombol(teks, Color.WHITE, TEKS);
        b.setHorizontalAlignment(JButton.LEFT);
        return b;
    }

    /** Menu yang dibuat pada hari berikutnya. */
    private JButton nanti(String teks) {
        JButton b = menu(teks);
        b.setEnabled(false);
        return b;
    }

    private void tampil(JButton aktif, JComponent halaman) {
        for (JButton b : new JButton[]{beranda, pelanggan, produk}) {
            b.setBackground(b == aktif ? MUDA : Color.WHITE);
            b.setForeground(b == aktif ? HIJAU : TEKS);
        }
        isi.removeAll();
        isi.add(halaman);
        isi.revalidate();
        isi.repaint();
        gulir.getViewport().setViewPosition(new Point(0, 0));
    }

    private JComponent beranda() {
        int jam = LocalTime.now().getHour();
        String waktu = jam < 11 ? "pagi" : jam < 15 ? "siang" : jam < 18 ? "sore" : "malam";
        String tanggal = LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID")));

        JButton mulai = tombol("Mulai penjualan baru", Color.WHITE, HIJAU);
        mulai.setEnabled(false);
        JPanel ajakan = tumpuk(HIJAU,
                label("Ada pembeli di kasir?", Font.BOLD, 24, Color.WHITE),
                label("<html><div style='width:360px'><br>Pilih pelanggan, tambahkan produk, lalu simpan. "
                        + "Stok dan diskon dihitung otomatis.<br><br></div></html>", Font.PLAIN, 15, Color.WHITE),
                baris(HIJAU, mulai));
        ajakan.setBorder(jarak(36, 36, 36, 36));

        JButton kelola = menu("<html>Kelola pelanggan &nbsp; F3<br><font color='#5F6B78'>Umum dan Anggota Koperasi</font></html>");
        kelola.addActionListener(e -> pelanggan.doClick());
        JButton kelolaProduk = menu("<html>Kelola produk &nbsp; F4<br><font color='#5F6B78'>Satuan dan timbang, beserta stok</font></html>");
        kelolaProduk.addActionListener(e -> produk.doClick());
        JPanel pintas = tumpuk(Color.WHITE, kelola,
                kelolaProduk,
                nanti("<html>Laporan &nbsp; F5<br>Struk dan rekap per periode</html>"));
        pintas.setBorder(kotak(GARIS, 1, 8, 8));

        JPanel kartu = new JPanel(new BorderLayout(36, 0));
        kartu.setOpaque(false);
        kartu.add(ajakan);
        kartu.add(pintas, BorderLayout.EAST);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"No. penjualan", "Pelanggan", "Jenis", "Waktu", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int r, int k) {
                return false;
            }
        };
        try {
            new PenjualanDao().terakhir().forEach(model::addRow);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat penjualan: " + e.getMessage());
        }

        JPanel kepala = tumpuk(LATAR,
                label("Selamat " + waktu + ", " + petugas.getNama().split(" ")[0], Font.BOLD, 30, TEKS),
                label("<html>" + tanggal + "<br><br></html>", Font.PLAIN, 15, ABU),
                kartu,
                label("<html><br>Penjualan terakhir<br><br></html>", Font.BOLD, 19, TEKS));
        JPanel halaman = new JPanel(new BorderLayout());
        halaman.setBackground(LATAR);
        halaman.setBorder(jarak(32, 36, 32, 36));
        halaman.add(kepala, BorderLayout.NORTH);
        halaman.add(tabel(new JTable(model)));
        return halaman;
    }
}
