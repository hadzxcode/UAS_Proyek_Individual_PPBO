package koperasi.view;

import java.awt.*;
import java.sql.Connection;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.*;
import koperasi.util.Koneksi;

/** Warna dan komponen bergaya yang dipakai semua layar. */
final class Ui {

    static final Color HIJAU = new Color(0x0E6B5A), MUDA = new Color(0xE2F0ED), LATAR = new Color(0xF3F4F6),
            GARIS = new Color(0xD5DAE0), TEKS = new Color(0x15202B), ABU = new Color(0x5F6B78),
            MERAH = new Color(0xB3261E);

    static Font font(int gaya, int ukuran) {
        return new Font("Segoe UI", gaya, ukuran);
    }

    static JLabel label(String teks, int gaya, int ukuran, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(font(gaya, ukuran));
        l.setForeground(warna);
        return l;
    }

    static Border kotak(Color warna, int tebal, int dalamY, int dalamX) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(warna, tebal, true),
                BorderFactory.createEmptyBorder(dalamY, dalamX, dalamY, dalamX));
    }

    static Border jarak(int atas, int kiri, int bawah, int kanan) {
        return BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan);
    }

    static JButton tombol(String teks, Color latar, Color huruf) {
        JButton b = new JButton(teks) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setBackground(latar);
        b.setForeground(huruf);
        b.setFont(font(Font.BOLD, 14));
        b.setBorder(jarak(11, 18, 11, 18));
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Text field dengan tulisan bantuan saat kosong. */
    static JTextField isian(String bantuan) {
        JTextField t = new JTextField(18) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    g.setColor(ABU);
                    g.drawString(bantuan, getInsets().left,
                            (getHeight() + g.getFontMetrics().getAscent()) / 2 - 2);
                }
            }
        };
        t.setFont(font(Font.PLAIN, 14));
        t.setBorder(kotak(GARIS, 1, 9, 12));
        return t;
    }

    /** Menumpuk komponen dari atas ke bawah, selebar panel. */
    static JPanel tumpuk(Color latar, JComponent... isi) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(latar);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        for (JComponent c : isi) {
            p.add(c, g);
        }
        return p;
    }

    static JPanel baris(Color latar, JComponent... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setBackground(latar);
        for (JComponent c : isi) {
            p.add(c);
        }
        return p;
    }

    /** Tombol pilihan menyatu; yang dipilih berwarna hijau. */
    static JToggleButton[] segmen(String... pilihan) {
        JToggleButton[] hasil = new JToggleButton[pilihan.length];
        ButtonGroup grup = new ButtonGroup();
        for (int i = 0; i < pilihan.length; i++) {
            JToggleButton t = new JToggleButton(pilihan[i]);
            t.setUI(new javax.swing.plaf.basic.BasicToggleButtonUI() {
                @Override
                protected void paintButtonPressed(Graphics g, AbstractButton b) {
                    g.setColor(HIJAU);
                    g.fillRect(0, 0, b.getWidth(), b.getHeight());
                }
            });
            t.addItemListener(e -> t.setForeground(t.isSelected() ? Color.WHITE : TEKS));
            t.setFont(font(Font.BOLD, 14));
            t.setBackground(Color.WHITE);
            t.setForeground(TEKS);
            t.setBorder(kotak(GARIS, 1, 9, 18));
            t.setFocusPainted(false);
            grup.add(t);
            hasil[i] = t;
        }
        hasil[0].setSelected(true);
        return hasil;
    }

    static JScrollPane tabel(JTable t) {
        t.setRowHeight(46);
        t.setFont(font(Font.PLAIN, 14));
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xE8EBEF));
        t.getTableHeader().setFont(font(Font.BOLD, 13));
        t.getTableHeader().setForeground(ABU);
        t.getTableHeader().setPreferredSize(new Dimension(0, 44));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean pilih,
                    boolean fokus, int r, int k) {
                super.getTableCellRendererComponent(tb, v, false, false, r, k);
                setBackground(pilih ? MUDA : Color.WHITE);
                setForeground("ANGGOTA".equals(v) || "Anggota".equals(v) ? HIJAU : TEKS);
                setFont(font(pilih && k == 0 ? Font.BOLD : Font.PLAIN, 14));
                setBorder(pilih && k == 0
                        ? BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 4, 0, 0, HIJAU), jarak(0, 14, 0, 0))
                        : jarak(0, 18, 0, 0));
                String jenis = String.valueOf(v);
                if (jenis.equalsIgnoreCase("ANGGOTA") || jenis.equalsIgnoreCase("UMUM")) {
                    boolean anggota = jenis.equalsIgnoreCase("ANGGOTA");
                    JButton pil = tombol(anggota ? "Anggota" : "Umum",
                            anggota ? (pilih ? Color.WHITE : MUDA) : LATAR, anggota ? HIJAU : TEKS);
                    pil.setFont(font(Font.BOLD, 12));
                    pil.setBorder(jarak(4, 12, 4, 12));
                    JPanel sel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
                    sel.setBackground(getBackground());
                    sel.add(pil);
                    return sel;
                }
                return this;
            }
        });
        JScrollPane s = new JScrollPane(t);
        s.setBorder(BorderFactory.createLineBorder(GARIS, 1, true));
        s.getViewport().setBackground(Color.WHITE);
        // Jangan biarkan banyak baris mendesak halaman keluar dari layar.
        s.setPreferredSize(new Dimension(s.getPreferredSize().width, 240));
        return s;
    }

    static JLabel statusDb(Color huruf) {
        try (Connection c = Koneksi.buka()) {
            return label("● Database terhubung", Font.PLAIN, 13, huruf);
        } catch (SQLException e) {
            return label("● Database tidak terhubung", Font.PLAIN, 13, huruf);
        }
    }
}
