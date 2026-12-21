import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class PanelRiwayatTransaksi extends JPanel {

    private final StafGudang stafAktif;
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private final JComboBox<String> cmbFilter = new JComboBox<>(
            new String[]{"SEMUA", "MASUK", "TERDISTRIBUSI", "BUSUK", "RUSAK"}
    );
    private final JButton btnRefresh = Theme.buatTombolUtama("Muat Ulang");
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
        setBackground(Theme.BG_UTAMA);
        setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.setOpaque(false);

        JLabel judul = new JLabel("RIWAYAT TRANSAKSI GUDANG");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(Theme.HEADER_GELAP);
        panelAtas.add(judul, BorderLayout.WEST);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelFilter.setOpaque(false);
        JLabel lblFilter = new JLabel("Filter:");
        lblFilter.setFont(Theme.FONT_LABEL);
        lblFilter.setForeground(Theme.TEKS_UTAMA);
        panelFilter.add(lblFilter);
        Theme.gayakanCombo(cmbFilter);
        panelFilter.add(cmbFilter);
        panelFilter.add(btnRefresh);
        panelAtas.add(panelFilter, BorderLayout.EAST);

        add(panelAtas, BorderLayout.NORTH);

        aturTabel();
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(new LineBorder(Theme.BORDER_HALUS, 1));
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(Color.WHITE);
        panelBawah.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        lblRingkasan.setFont(Theme.FONT_LABEL);
        lblRingkasan.setForeground(Theme.AKSEN_UTAMA);
        panelBawah.add(lblRingkasan, BorderLayout.WEST);
        add(panelBawah, BorderLayout.SOUTH);

        cmbFilter.addActionListener(e -> muatRiwayat());
        btnRefresh.addActionListener(e -> muatRiwayat());
    }

    private void aturTabel() {
        Theme.gayakanTabel(tabel);
        tabel.setFillsViewportHeight(true);
        tabel.getTableHeader().setReorderingAllowed(false);

        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : Theme.BG_UTAMA);
                    lbl.setForeground(Theme.TEKS_UTAMA);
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