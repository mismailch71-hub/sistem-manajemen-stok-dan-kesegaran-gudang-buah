import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public final class Theme {

    // Palet warna bertema gudang buah
    public static final Color BG_UTAMA = new Color(0xF1, 0xF5, 0xF2);
    public static final Color HEADER_GELAP = new Color(0x1B, 0x43, 0x32);
    public static final Color HEADER_SUB = new Color(0x2D, 0x6A, 0x4F);
    public static final Color KARTU_PUTIH = Color.WHITE;
    public static final Color BORDER_HALUS = new Color(0xD8, 0xE2, 0xDC);

    public static final Color AKSEN_UTAMA = new Color(0x2D, 0x6A, 0x4F);
    public static final Color AKSEN_HOVER = new Color(0x40, 0x91, 0x6C);
    public static final Color BAHAYA = new Color(0xC9, 0x2A, 0x2A);
    public static final Color TEKS_UTAMA = new Color(0x1F, 0x29, 0x37);
    public static final Color TEKS_REDUP = new Color(0x4B, 0x55, 0x63);
    public static final Color TEKS_SOFT_HIJAU = new Color(0xD8, 0xF3, 0xDC);

    // Tipografi
    public static final Font FONT_JUDUL = new Font("SansSerif", Font.BOLD, 19);
    public static final Font FONT_SUBJUDUL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_INPUT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_TOMBOL = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_FOOTER = new Font("SansSerif", Font.PLAIN, 11);

    private Theme() {
    }

    public static void terapkanGlobal() {
        UIManager.put("Panel.background", BG_UTAMA);
        UIManager.put("TabbedPane.contentAreaColor", KARTU_PUTIH);
        UIManager.put("TabbedPane.selected", KARTU_PUTIH);
        UIManager.put("TabbedPane.background", BG_UTAMA);
        UIManager.put("TabbedPane.borderHightlightColor", BORDER_HALUS);
        UIManager.put("TabbedPane.darkShadow", BORDER_HALUS);
        UIManager.put("TabbedPane.focus", AKSEN_UTAMA);
    }

    public static Border borderKartu() {
        return new CompoundBorder(
                new LineBorder(BORDER_HALUS, 1, true),
                new EmptyBorder(14, 16, 14, 16)
        );
    }

    public static JPanel buatKartu() {
        JPanel panel = new JPanel();
        panel.setBackground(KARTU_PUTIH);
        panel.setBorder(borderKartu());
        return panel;
    }

    public static JButton buatTombolUtama(String teks) {
        return buatTombol(teks, AKSEN_UTAMA, Color.WHITE);
    }

    public static JButton buatTombolSekunder(String teks) {
        JButton btn = new JButton(teks);
        btn.setFont(FONT_TOMBOL);
        btn.setForeground(TEKS_UTAMA);
        btn.setBackground(KARTU_PUTIH);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new CompoundBorder(
                new LineBorder(BORDER_HALUS, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));
        return btn;
    }

    public static JButton buatTombolBahaya(String teks) {
        return buatTombol(teks, BAHAYA, Color.WHITE);
    }

    public static JButton buatTombol(String teks, Color bg, Color fg) {
        JButton btn = new JButton(teks);
        btn.setFont(FONT_TOMBOL);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static void gayakanInput(JTextField field) {
        field.setFont(FONT_INPUT);
        field.setForeground(TEKS_UTAMA);
        field.setBackground(KARTU_PUTIH);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_HALUS, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
    }

    public static void gayakanCombo(JComboBox<?> combo) {
        combo.setFont(FONT_INPUT);
        combo.setForeground(TEKS_UTAMA);
        combo.setBackground(KARTU_PUTIH);
    }

    public static void gayakanTabel(JTable tabel) {
        tabel.setFont(FONT_INPUT);
        tabel.setForeground(TEKS_UTAMA);
        tabel.setBackground(KARTU_PUTIH);
        tabel.setRowHeight(28);
        tabel.setGridColor(BORDER_HALUS);
        tabel.setSelectionBackground(TEKS_SOFT_HIJAU);
        tabel.setSelectionForeground(HEADER_GELAP);
        tabel.setShowVerticalLines(false);

        if (tabel.getTableHeader() != null) {
            tabel.getTableHeader().setFont(FONT_LABEL);
            tabel.getTableHeader().setBackground(BG_UTAMA);
            tabel.getTableHeader().setForeground(HEADER_GELAP);
        }
    }
}
