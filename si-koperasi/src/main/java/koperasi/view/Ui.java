package koperasi.view;

import java.awt.*;
import java.awt.event.*;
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
            MERAH = new Color(0xB3261E), MERAH_MUDA = new Color(0xFDECEC);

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
                Color bg = getBackground();
                if (!isEnabled()) {
                    bg = campur(bg, LATAR, 0.45f);
                }
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        aturTombol(b, latar, huruf);
        b.setFont(font(Font.BOLD, 14));
        b.setBorder(jarak(11, 18, 11, 18));
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        pasangAnimasiTombol(b);
        return b;
    }

    /** Mengganti warna tombol (termasuk status dasar untuk animasi hover). */
    static void aturTombol(AbstractButton b, Color latar, Color huruf) {
        b.putClientProperty("ui.base", latar);
        b.putClientProperty("ui.fg", huruf);
        b.setBackground(latar);
        b.setForeground(huruf);
    }

    private static void pasangAnimasiTombol(AbstractButton b) {
        final float[] t = {0f};
        final float[] target = {0f};
        Timer timer = new Timer(15, null);
        timer.addActionListener(e -> {
            float step = 0.18f;
            if (Math.abs(target[0] - t[0]) < step) {
                t[0] = target[0];
                timer.stop();
            } else {
                t[0] += t[0] < target[0] ? step : -step;
            }
            Color base = (Color) b.getClientProperty("ui.base");
            if (base == null) base = b.getBackground();
            b.setBackground(campur(base, hoverDari(base), t[0]));
            b.repaint();
        });
        b.putClientProperty("ui.anim", timer);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) { target[0] = 1f; if (!timer.isRunning()) timer.start(); }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                target[0] = 0f; if (!timer.isRunning()) timer.start();
            }
            @Override
            public void mousePressed(MouseEvent e) {
                if (b.isEnabled()) {
                    Color base = (Color) b.getClientProperty("ui.base");
                    if (base == null) base = b.getBackground();
                    b.setBackground(tekanDari(base));
                }
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                target[0] = b.contains(e.getPoint()) && b.isEnabled() ? 1f : 0f;
                if (!timer.isRunning()) timer.start();
            }
        });
        b.addChangeListener(e -> {
            if (!b.isEnabled()) {
                target[0] = 0f; t[0] = 0f;
                Color base = (Color) b.getClientProperty("ui.base");
                if (base != null) b.setBackground(base);
                b.repaint();
            }
        });
    }

    private static Color hoverDari(Color c) {
        if (c.equals(HIJAU)) return new Color(0x0B5C4D);
        if (c.equals(Color.WHITE) || c.equals(LATAR)) return new Color(0xEDF4F2);
        if (c.equals(MUDA)) return new Color(0xD3E8E3);
        // warna gelap -> sedikit lebih terang, warna terang -> sedikit lebih gelap
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        return hsb[2] > 0.7f
                ? Color.getHSBColor(hsb[0], hsb[1], Math.max(0, hsb[2] - 0.06f))
                : Color.getHSBColor(hsb[0], hsb[1], Math.min(1, hsb[2] + 0.08f));
    }

    private static Color tekanDari(Color c) {
        if (c.equals(HIJAU)) return new Color(0x094D41);
        float[] hsb = Color.RGBtoHSB(c.getRed(), c.getGreen(), c.getBlue(), null);
        return hsb[2] > 0.7f
                ? Color.getHSBColor(hsb[0], hsb[1], Math.max(0, hsb[2] - 0.12f))
                : Color.getHSBColor(hsb[0], hsb[1], Math.max(0, hsb[2] - 0.08f));
    }

    private static Color campur(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        float inv = 1f - t;
        return new Color(
                Math.round(a.getRed() * inv + b.getRed() * t),
                Math.round(a.getGreen() * inv + b.getGreen() * t),
                Math.round(a.getBlue() * inv + b.getBlue() * t));
    }

    /** Text field dengan tulisan bantuan saat kosong. */
    static JTextField isian(String bantuan) {
        JTextField t = new JTextField(18) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g3 = (Graphics2D) g.create();
                    g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g3.setColor(new Color(0x8A949E));
                    Insets in = getInsets();
                    FontMetrics fm = g3.getFontMetrics();
                    g3.drawString(bantuan, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                    g3.dispose();
                }
            }
        };
        t.setFont(font(Font.PLAIN, 14));
        t.setOpaque(false);
        t.setBackground(Color.WHITE);
        aturBorderIsian(t, GARIS, 1);
        pasangFokus(t);
        return t;
    }

    static void aturBorderIsian(JTextField t, Color warna, int tebal) {
        t.putClientProperty("ui.borderColor", warna);
        t.putClientProperty("ui.borderW", tebal);
        int pad = 10 - tebal;
        t.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(warna, tebal, 10),
                BorderFactory.createEmptyBorder(9, Math.max(8, 12 - tebal), 9, Math.max(8, 12 - tebal))));
    }

    static void pasangFokus(JTextField t) {
        t.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                Color err = (Color) t.getClientProperty("ui.err");
                if (!Boolean.TRUE.equals(t.getClientProperty("ui.invalid"))) {
                    aturBorderIsian(t, HIJAU, 2);
                }
                t.repaint();
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (!Boolean.TRUE.equals(t.getClientProperty("ui.invalid"))) {
                    aturBorderIsian(t, GARIS, 1);
                }
                t.repaint();
            }
        });
    }

    /** Tandai field valid/tidak valid tanpa mengubah API pemanggil. */
    static void tandaiIsian(JTextField t, boolean salah) {
        t.putClientProperty("ui.invalid", salah);
        aturBorderIsian(t, salah ? MERAH : (t.isFocusOwner() ? HIJAU : GARIS), salah ? 2 : (t.isFocusOwner() ? 2 : 1));
    }

    /** Border bulat sederhana. */
    private static class RoundedBorder implements Border {
        private final Color warna;
        private final int tebal;
        private final int arc;
        RoundedBorder(Color warna, int tebal, int arc) { this.warna = warna; this.tebal = tebal; this.arc = arc; }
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

    /** Menumpuk komponen dari atas ke bawah, selebar panel. */
        static JPanel tumpuk(Color latar, Component... isi) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(latar);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        int i = 0;
        for (Component c : isi) {
            g.gridy = i++;
            // komponen yang bukan JComponent (mis. strut) jangan dipaksa melebar aneh
            if (!(c instanceof JComponent)) {
                GridBagConstraints g2 = (GridBagConstraints) g.clone();
                g2.fill = GridBagConstraints.HORIZONTAL;
                p.add(c, g2);
            } else {
                p.add(c, g);
            }
        }
        // pendorong agar konten nempel atas saat panel lebih tinggi
        g.gridy = i;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        p.add(Box.createVerticalGlue(), g);
        return p;
    }

    static JPanel baris(Color latar, JComponent... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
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
            final int idx = i;
            JToggleButton t = new JToggleButton(pilihan[i]) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    int arc = 10;
                    // gambar kotak menyatu: sudut luar saja yang bulat
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                    if (idx > 0) g2.fillRect(0, 0, arc, getHeight());
                    if (idx < pilihan.length - 1) g2.fillRect(getWidth() - arc, 0, arc, getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            t.setOpaque(false);
            t.setContentAreaFilled(false);
            t.addItemListener(e -> {
                boolean sel = t.isSelected();
                aturTombol(t, sel ? HIJAU : Color.WHITE, sel ? Color.WHITE : TEKS);
                t.repaint();
            });
            t.setFont(font(Font.BOLD, 14));
            t.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(GARIS, 1, true),
                    BorderFactory.createEmptyBorder(9, 18, 9, 18)));
            t.setFocusPainted(false);
            t.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            pasangAnimasiTombol(t);
            grup.add(t);
            hasil[i] = t;
        }
        // set default selected without breaking listener order
        hasil[0].setSelected(true);
        aturTombol(hasil[0], HIJAU, Color.WHITE);
        for (int i = 1; i < hasil.length; i++) aturTombol(hasil[i], Color.WHITE, TEKS);
        return hasil;
    }

    static JScrollPane tabel(JTable t) {
        t.setRowHeight(46);
        t.setFont(font(Font.PLAIN, 14));
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(0xE8EBEF));
        t.setSelectionBackground(MUDA);
        t.setSelectionForeground(TEKS);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFillsViewportHeight(true);
        JTableHeader header = t.getTableHeader();
        header.setFont(font(Font.BOLD, 13));
        header.setForeground(ABU);
        header.setBackground(new Color(0xFAFAFB));
        header.setPreferredSize(new Dimension(0, 44));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS));
        header.setReorderingAllowed(false);

        // hover baris halus
        final int[] hover = {-1};
        t.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = t.rowAtPoint(e.getPoint());
                if (r != hover[0]) { hover[0] = r; t.repaint(); }
            }
        });
        t.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) { hover[0] = -1; t.repaint(); }
        });

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean pilih,
                    boolean fokus, int r, int k) {
                super.getTableCellRendererComponent(tb, v, false, false, r, k);
                boolean isHover = r == hover[0] && !pilih;
                setBackground(pilih ? MUDA : isHover ? new Color(0xF7FAF9) : Color.WHITE);
                setForeground("ANGGOTA".equals(v) || "Anggota".equals(v) ? HIJAU : TEKS);
                setFont(font(pilih && k == 0 ? Font.BOLD : Font.PLAIN, 14));
                setBorder(pilih && k == 0
                        ? BorderFactory.createCompoundBorder(
                                BorderFactory.createMatteBorder(0, 4, 0, 0, HIJAU), jarak(0, 14, 0, 8))
                        : jarak(0, 18, 0, 8));
                String jenis = String.valueOf(v);
                if (jenis.equalsIgnoreCase("ANGGOTA") || jenis.equalsIgnoreCase("UMUM")) {
                    boolean anggota = jenis.equalsIgnoreCase("ANGGOTA");
                    JLabel pil = new JLabel(anggota ? "Anggota" : "Umum");
                    pil.setOpaque(true);
                    pil.setFont(font(Font.BOLD, 12));
                    pil.setForeground(anggota ? HIJAU : TEKS);
                    pil.setBackground(anggota ? (pilih ? Color.WHITE : MUDA) : LATAR);
                    pil.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(anggota ? new Color(0xB9D9D2) : GARIS, 1, true),
                            jarak(4, 12, 4, 12)));
                    JPanel sel = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 9));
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
        s.setPreferredSize(new Dimension(s.getPreferredSize().width, 260));
        s.getVerticalScrollBar().setUnitIncrement(16);
        return s;
    }

    /** Bungkus komponen dengan fade-in halus saat pertama ditampilkan. */
    static JComponent fadeIn(JComponent inner) {
        JPanel wrap = new JPanel(new BorderLayout()) {
            float alpha = 0f;
            {
                setOpaque(false);
                // render children normally but we'll use a timer to repaint; easiest is to paint an overlay fade
            }
            @Override
            public void paint(Graphics g) {
                // paint children to an image then composite with alpha for smooth fade
                if (alpha >= 0.999f) {
                    super.paint(g);
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, alpha)));
                super.paint(g2);
                g2.dispose();
            }
        };
        wrap.add(inner, BorderLayout.CENTER);
        // animate
        Timer timer = new Timer(15, null);
        final long start = System.currentTimeMillis();
        timer.addActionListener(e -> {
            float p = Math.min(1f, (System.currentTimeMillis() - start) / 220f);
            // ease out
            float eased = 1f - (1f - p) * (1f - p);
            try {
                java.lang.reflect.Field f = wrap.getClass().getDeclaredField("alpha");
                f.setAccessible(true);
                f.setFloat(wrap, eased);
            } catch (Exception ignored) {
                // fallback: just show
                try { ((Timer) e.getSource()).stop(); } catch (Exception ex) {}
                wrap.repaint();
                return;
            }
            wrap.repaint();
            if (p >= 1f) ((Timer) e.getSource()).stop();
        });
        // start when shown
        wrap.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && wrap.isShowing()) {
                timer.setInitialDelay(0);
                timer.start();
            }
        });
        return wrap;
    }

    /** Versi sederhana fade-in yang tidak bergantung reflection. */
    static JComponent transisi(JComponent inner) {
        return new FadePanel(inner);
    }

    private static class FadePanel extends JPanel {
        private float alpha = 0f;
        private final Timer timer;
        FadePanel(JComponent inner) {
            super(new BorderLayout());
            setOpaque(false);
            add(inner, BorderLayout.CENTER);
            final long start = System.currentTimeMillis();
            timer = new Timer(15, e -> {
                float p = Math.min(1f, (System.currentTimeMillis() - start) / 220f);
                alpha = 1f - (1f - p) * (1f - p);
                repaint();
                if (p >= 1f) ((Timer) e.getSource()).stop();
            });
            timer.setInitialDelay(30);
        }
        @Override
        public void addNotify() {
            super.addNotify();
            alpha = 0f;
            if (!timer.isRunning()) timer.start();
        }
        @Override
        public void paint(Graphics g) {
            if (alpha >= 0.999f) { super.paint(g); return; }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.01f, alpha)));
            super.paint(g2);
            g2.dispose();
        }
    }

    static JLabel statusDb(Color huruf) {
        JLabel l = label("Memeriksa koneksi database...", Font.PLAIN, 13, huruf);
        l.putClientProperty("ui.baseColor", huruf);
        // cek di background agar UI tidak membeku
        new SwingWorker<Boolean, Void>() {
            @Override protected Boolean doInBackground() {
                try (Connection c = Koneksi.buka()) { return c != null; }
                catch (SQLException e) { return false; }
            }
            @Override protected void done() {
                try {
                    boolean ok = get();
                    l.setText(ok ? "\u25CF  Database terhubung" : "\u25CF  Database tidak terhubung");
                    l.setForeground(ok ? huruf : new Color(0xF9D7D5));
                    if (ok && huruf.equals(HIJAU)) l.setForeground(new Color(0x2E7D6B));
                    if (!ok && huruf.equals(Color.WHITE)) l.setForeground(new Color(0xFFD9D6));
                    if (!ok && huruf.equals(HIJAU)) l.setForeground(MERAH);
                } catch (Exception e) {
                    l.setText("\u25CF  Database tidak terhubung");
                    l.setForeground(MERAH);
                }
            }
        }.execute();
        return l;
    }
}

