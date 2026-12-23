package koperasi.view;

import static koperasi.view.Ui.*;

import java.awt.*;
import java.awt.print.PrinterException;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import koperasi.dao.LaporanDao;
import koperasi.util.Format;

/** Laporan L1 (struk) dan L2 (rekap). Simpan PDF lewat dialog cetak, pilih printer PDF. */
public class LaporanPanel extends JPanel {

    private final LaporanDao dao = new LaporanDao();
    private final JTextField nomor = isian("PJ-yyyyMMdd-001");
    private final JTextArea struk = new JTextArea(20, 42);
    private final JTextField awal = isian("yyyy-MM-dd");
    private final JTextField akhir = isian("yyyy-MM-dd");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Pelanggan", "Jenis", "Transaksi", "Item", "Total", "Denda"}, 0) {
        @Override public boolean isCellEditable(int r, int k) { return false; }
    };
    private final JTable tabel = new JTable(model); // tabel polos agar hasil cetak rapi
    private final JLabel ringkasan = label(" ", Font.BOLD, 14, TEKS);
    private String periode; // periode data yang sedang tampil

    public LaporanPanel() {
        super(new BorderLayout(0, 14));
        setBackground(LATAR);
        setBorder(jarak(24, 28, 24, 28));

        struk.setEditable(false);
        struk.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        nomor.setColumns(18);
        awal.setColumns(10);
        akhir.setColumns(10);
        awal.setText(LocalDate.now().withDayOfMonth(1).toString());
        akhir.setText(LocalDate.now().toString());
        tabel.setRowHeight(28);

        JButton tampilStruk = tombol("Tampilkan", HIJAU, Color.WHITE);
        JButton cetakStruk = tombol("Cetak / PDF", Color.WHITE, TEKS);
        JButton tampilRekap = tombol("Tampilkan", HIJAU, Color.WHITE);
        JButton cetakRekap = tombol("Cetak / PDF", Color.WHITE, TEKS);
        tampilStruk.addActionListener(e -> tampilStruk());
        nomor.addActionListener(e -> tampilStruk());
        cetakStruk.addActionListener(e -> cetakStruk());
        tampilRekap.addActionListener(e -> tampilRekap());
        cetakRekap.addActionListener(e -> cetakRekap());

        JPanel l1 = new JPanel(new BorderLayout(0, 8));
        l1.add(deret(new JLabel("No. penjualan"), nomor, tampilStruk, cetakStruk), BorderLayout.NORTH);
        l1.add(new JScrollPane(struk), BorderLayout.CENTER);

        JPanel l2 = new JPanel(new BorderLayout(0, 8));
        l2.add(deret(new JLabel("Dari"), awal, new JLabel("sampai"), akhir, tampilRekap, cetakRekap),
                BorderLayout.NORTH);
        l2.add(new JScrollPane(tabel), BorderLayout.CENTER);
        l2.add(ringkasan, BorderLayout.SOUTH);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Struk penjualan (L1)", l1);
        tab.addTab("Rekap per periode (L2)", l2);
        add(label("Laporan", Font.BOLD, 28, TEKS), BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);
    }

    private static JPanel deret(JComponent... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        for (JComponent k : isi) p.add(k);
        return p;
    }

    private void tampilStruk() {
        struk.setText("");
        String no = nomor.getText().trim();
        if (no.isEmpty()) {
            galat("Isi nomor penjualan terlebih dahulu.");
            return;
        }
        try {
            struk.setText(dao.struk(no));
            struk.setCaretPosition(0);
        } catch (SQLException e) {
            galat("Gagal memuat struk: " + e.getMessage());
        }
    }

    private void tampilRekap() {
        model.setRowCount(0);
        ringkasan.setText(" ");
        try {
            LocalDate dari = LocalDate.parse(awal.getText().trim());
            LocalDate sampai = LocalDate.parse(akhir.getText().trim());
            if (sampai.isBefore(dari)) {
                galat("Tanggal akhir tidak boleh sebelum tanggal awal.");
                return;
            }
            int transaksi = 0;
            double total = 0;
            for (Object[] r : dao.rekap(dari, sampai)) {
                transaksi += (int) r[2];
                total += (double) r[4];
                r[4] = Format.rupiah((double) r[4]);
                r[5] = Format.rupiah((double) r[5]);
                model.addRow(r);
            }
            periode = dari + " s.d. " + sampai;
            ringkasan.setText(transaksi == 0 ? "Tidak ada penjualan pada periode ini."
                    : transaksi + " transaksi, total " + Format.rupiah(total));
        } catch (DateTimeParseException e) {
            galat("Format tanggal harus yyyy-MM-dd.");
        } catch (SQLException e) {
            galat("Gagal memuat rekap: " + e.getMessage());
        }
    }

    private void cetakStruk() {
        if (struk.getText().isEmpty()) {
            galat("Tampilkan struk terlebih dahulu.");
            return;
        }
        try {
            struk.print();
        } catch (PrinterException e) {
            galat("Gagal mencetak: " + e.getMessage());
        }
    }

    private void cetakRekap() {
        if (model.getRowCount() == 0) {
            galat("Tampilkan rekap yang berisi data terlebih dahulu.");
            return;
        }
        try {
            tabel.print(JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat("Rekap Penjualan " + periode),
                    new MessageFormat(ringkasan.getText() + "  -  hal. {0}"));
        } catch (PrinterException e) {
            galat("Gagal mencetak: " + e.getMessage());
        }
    }

    private void galat(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }
}
