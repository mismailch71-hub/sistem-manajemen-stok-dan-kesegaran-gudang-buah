import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PanelRiwayatTransaksi extends JPanel {

    private final StafGudang stafAktif;
    private final JComboBox<String> cmbFilterTipe = new JComboBox<>(new String[]{"SEMUA", "MASUK", "KELUAR"});
    private final JButton btnRefresh = new JButton("Muat Ulang");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID Transaksi", "Tipe", "Tanggal", "Total Nilai (Rp)", "Keterangan", "ID Staf"},
            0
    ) {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };

    private final JTable tabelRiwayat = new JTable(model);

    public PanelRiwayatTransaksi(StafGudang stafAktif) {
        this.stafAktif = stafAktif;

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel judul = new JLabel("RIWAYAT TRANSAKSI GUDANG");
        judul.setFont(new Font("Arial", Font.BOLD, 20));

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(judul, BorderLayout.WEST);

        JPanel panelFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelFilter.add(new JLabel("Filter:"));
        panelFilter.add(cmbFilterTipe);
        panelFilter.add(btnRefresh);
        panelAtas.add(panelFilter, BorderLayout.EAST);

        add(panelAtas, BorderLayout.NORTH);
        add(new JScrollPane(tabelRiwayat), BorderLayout.CENTER);

        cmbFilterTipe.addActionListener(e -> muatRiwayat());
        btnRefresh.addActionListener(e -> muatRiwayat());

        muatRiwayat();
    }

    public void muatRiwayat() {
        model.setRowCount(0);
        String filter = (String) cmbFilterTipe.getSelectedItem();

        boolean pakaiFilter = filter != null && !"SEMUA".equals(filter);
        String sql = pakaiFilter
                ? "SELECT id_transaksi, tipe_transaksi, tanggal_transaksi, total_nilai, keterangan, id_staf_pic FROM transaksi WHERE tipe_transaksi = ? ORDER BY tanggal_transaksi DESC"
                : "SELECT id_transaksi, tipe_transaksi, tanggal_transaksi, total_nilai, keterangan, id_staf_pic FROM transaksi ORDER BY tanggal_transaksi DESC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (pakaiFilter) {
                ps.setString(1, filter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getInt("id_transaksi"),
                            rs.getString("tipe_transaksi"),
                            rs.getTimestamp("tanggal_transaksi"),
                            String.format("Rp %.0f", rs.getDouble("total_nilai")),
                            rs.getString("keterangan"),
                            rs.getInt("id_staf_pic")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat riwayat transaksi:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
