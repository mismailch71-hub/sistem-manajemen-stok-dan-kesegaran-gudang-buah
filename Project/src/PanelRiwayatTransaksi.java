import java.awt.*;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class PanelRiwayatTransaksi extends JPanel {

    private final StafGudang stafAktif;
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private final JComboBox<String> cmbFilter = new JComboBox<>(
            new String[]{"SEMUA", "MASUK", "TERDISTRIBUSI", "BUSUK", "RUSAK"}
    );
    private final JButton btnRefresh = Theme.buatTombolSekunder("Muat Ulang");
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
                new LineBorder(Theme.BORDER_HALUS, 1, true),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JPanel panelAtas = new JPanel(new BorderLayout(10, 0));
        panelAtas.setOpaque(false);

        JPanel panelJudul = new JPanel();
        panelJudul.setLayout(new BoxLayout(panelJudul, BoxLayout.Y_AXIS));
        panelJudul.setOpaque(false);

        JLabel judul = new JLabel("RIWAYAT TRANSAKSI GUDANG");
        judul.setFont(Theme.FONT_JUDUL);
        judul.setForeground(Theme.TEKS_UTAMA);

        String infoPetugas = (stafAktif != null)
                ? "Petugas aktif: " + stafAktif.namaLengkap + " (@" + stafAktif.username + ")"
                : "Petugas aktif: -";
        JLabel lblPetugas = new JLabel(infoPetugas);
        lblPetugas.setFont(Theme.FONT_FOOTER);
        lblPetugas.setForeground(Theme.TEKS_REDUP);

        panelJudul.add(judul);
        panelJudul.add(lblPetugas);
        panelAtas.add(panelJudul, BorderLayout.WEST);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelFilter.setOpaque(false);
        JLabel lblFilter = new JLabel("Filter:");
        lblFilter.setFont(Theme.FONT_LABEL);
        lblFilter.setForeground(Theme.TEKS_UTAMA);
        Theme.gayakanCombo(cmbFilter);

        panelFilter.add(lblFilter);
        panelFilter.add(cmbFilter);
        panelFilter.add(btnRefresh);
        panelAtas.add(panelFilter, BorderLayout.EAST);

        add(panelAtas, BorderLayout.NORTH);

        aturTabel();
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(new LineBorder(Theme.BORDER_HALUS, 1, true));
        scroll.getViewport().setBackground(Theme.KARTU_PUTIH);
        add(scroll, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout());
        panelBawah.setBackground(Theme.KARTU_PUTIH);
        panelBawah.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1, true),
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
        tabel.setRowHeight(26);
        tabel.setFillsViewportHeight(true);

        JTableHeader header = tabel.getTableHeader();
        if (header != null) {
            header.setBackground(Theme.HEADER_GELAP);
            header.setForeground(Theme.KARTU_PUTIH);
            header.setFont(Theme.FONT_LABEL);
            header.setPreferredSize(new Dimension(0, 32));
            header.setReorderingAllowed(false);
        }

        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Theme.KARTU_PUTIH : Theme.BG_UTAMA);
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
                    String.format(Locale.US, "%.2f", r.jumlahKg),
                    String.format(Locale.US, "Rp %.0f", r.hargaSatuan),
                    String.format(Locale.US, "Rp %.0f", r.totalNilai),
                    r.keterangan,
                    r.namaStaf,
                    r.tanggalTransaksi != null ? r.tanggalTransaksi.toString() : "-"
            });
            totalCatatan++;
            totalNilai += r.totalNilai;
        }

        lblRingkasan.setText(String.format(Locale.US, "Total catatan: %d | Total nilai: Rp %.0f", totalCatatan, totalNilai));
    }
}
