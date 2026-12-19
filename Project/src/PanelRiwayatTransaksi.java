import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class PanelRiwayatTransaksi extends JPanel {

    // Warna tema sesuai screenshot UI Gudang Buah
    private static final Color HIJAU_UTAMA  = new Color(0x1E, 0x46, 0x31);
    private static final Color BG_PANEL     = new Color(0xF4, 0xF8, 0xF5);
    private static final Color WARNA_ZEBRA  = new Color(0xED, 0xF4, 0xEF);
    private static final Color WARNA_BORDER = new Color(0xC9, 0xD8, 0xCE);
    private static final Color WARNA_TEKS   = new Color(0x1F, 0x2D, 0x24);

    private final StafGudang stafAktif;
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private final JComboBox<String> cmbFilter = new JComboBox<>(
            new String[]{"SEMUA", "MASUK", "TERDISTRIBUSI", "BUSUK", "RUSAK"}
    );
    private final JButton btnRefresh = new JButton("Muat Ulang");
    private final JLabel lblRingkasan = new JLabel("Total catatan: 0 | Total nilai: Rp 0");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                    "ID Transaksi", "ID Batch", "Nama Buah", "Status",
                    "Jumlah (Kg)", "Harga/Kg", "Total Nilai (Rp)", "Keterangan", "Staf", "Waktu"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);

    public PanelRiwayatTransaksi(StafGudang stafAktif) {
        this.stafAktif = stafAktif;
        buatTampilan();
        muatRiwayat();
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 12));
        setBackground(BG_PANEL);
        setBorder(new CompoundBorder(
                new LineBorder(WARNA_BORDER, 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        // Bagian atas: Judul & Filter
        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.setOpaque(false);

        JLabel judul = new JLabel("RIWAYAT TRANSAKSI GUDANG");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(Color.BLACK);
        panelAtas.add(judul, BorderLayout.WEST);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelFilter.setOpaque(false);
        panelFilter.add(new JLabel("Filter:"));
        cmbFilter.setBackground(Color.WHITE);
        panelFilter.add(cmbFilter);
        panelFilter.add(btnRefresh);
        panelAtas.add(panelFilter, BorderLayout.EAST);

        add(panelAtas, BorderLayout.NORTH);

        // Tabel riwayat dengan tema hijau
        aturTabel();
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(new LineBorder(WARNA_BORDER, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        // Bar ringkasan di bawah
        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(Color.WHITE);
        panelBawah.setBorder(new CompoundBorder(
                new LineBorder(WARNA_BORDER, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        lblRingkasan.setFont(new Font("Arial", Font.BOLD, 12));
        lblRingkasan.setForeground(HIJAU_UTAMA);
        panelBawah.add(lblRingkasan, BorderLayout.WEST);
        add(panelBawah, BorderLayout.SOUTH);

        cmbFilter.addActionListener(e -> muatRiwayat());
        btnRefresh.addActionListener(e -> muatRiwayat());
    }

    private void aturTabel() {
        tabel.setRowHeight(26);
        tabel.setGridColor(WARNA_BORDER);
        tabel.setForeground(WARNA_TEKS);
        tabel.setFillsViewportHeight(true);

        JTableHeader header = tabel.getTableHeader();
        header.setBackground(HIJAU_UTAMA);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 32));
        header.setReorderingAllowed(false);

        // Zebra striping sederhana
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : WARNA_ZEBRA);
                    lbl.setForeground(WARNA_TEKS);
                }
                lbl.setBorder(new EmptyBorder(0, 6, 0, 6));
                if (col == 4 || col == 5 || col == 6) {
                    lbl.setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (col == 0 || col == 1 || col == 3) {
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                } else {
                    lbl.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return lbl;
            }
        });
    }

    // Membaca ulang riwayat transaksi langsung dari MySQL melalui TransaksiDAO
    public void muatRiwayat() {
        model.setRowCount(0);
        String filter = (String) cmbFilter.getSelectedItem();
        boolean pakaiFilter = filter != null && !"SEMUA".equals(filter);

        List<TransaksiDAO.RowTransaksi> daftar = transaksiDAO.ambilSemuaRiwayat();
        if (transaksiDAO.pesanError != null) {
            lblRingkasan.setText("Gagal memuat riwayat: " + transaksiDAO.pesanError);
            return;
        }

        int totalCatatan = 0;
        double totalNilai = 0;

        for (TransaksiDAO.RowTransaksi r : daftar) {
            if (pakaiFilter && !filter.equals(r.statusTampil)) {
                continue;
            }
            model.addRow(new Object[]{
                    r.idTransaksi,
                    r.idBatch,
                    r.namaBuah,
                    r.statusTampil,
                    String.format("%.2f", r.jumlahKg),
                    String.format("Rp %.0f", r.hargaSatuan),
                    String.format("Rp %.0f", r.totalNilai),
                    r.keterangan,
                    r.namaStaf,
                    r.tanggalTransaksi != null ? r.tanggalTransaksi.toString() : "-"
            });
            totalCatatan++;
            totalNilai += r.totalNilai;
        }

        lblRingkasan.setText(String.format("Total catatan: %d | Total nilai: Rp %.0f", totalCatatan, totalNilai));
    }
}
