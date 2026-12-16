import java.awt.*;
import java.sql.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class PanelTransaksiStok extends JPanel {

    private final List<BatchBuah> daftarBatch;
    private final StafGudang stafAktif;
    private final Runnable saatBerubah;

    private JComboBox<BatchBuah> cmbBatch;
    private JComboBox<String> cmbTipe;
    private JTextField txtJumlahKg;
    private JTextField txtPihakAtauAlasan;
    private JTextField txtKeterangan;
    private JButton btnProses;
    private JButton btnMuatUlang;

    public PanelTransaksiStok(List<BatchBuah> daftarBatch, StafGudang stafAktif, Runnable saatBerubah) {
        this.daftarBatch = daftarBatch;
        this.stafAktif = stafAktif;
        this.saatBerubah = saatBerubah;

        buatKomponen();
        buatTampilan();
        muatUlangBatch();
    }

    private void buatKomponen() {
        cmbBatch = new JComboBox<>();
        cmbBatch.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof BatchBuah b) {
                    setText(String.format("%s - %s (%.2f kg)", b.idBatch, b.namaBuah, b.stokKg));
                }
                return this;
            }
        });

        cmbTipe = new JComboBox<>(new String[]{"MASUK", "KELUAR"});
        txtJumlahKg = new JTextField(15);
        txtPihakAtauAlasan = new JTextField(15);
        txtKeterangan = new JTextField(15);

        btnProses = new JButton("Proses Transaksi");
        btnMuatUlang = new JButton("Refresh Batch");

        btnProses.addActionListener(e -> prosesTransaksi());
        btnMuatUlang.addActionListener(e -> muatUlangBatch());
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel judul = new JLabel("TRANSAKSI STOK MASUK & KELUAR");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        tambahBaris(form, gbc, row++, "Pilih Batch Buah", cmbBatch);
        tambahBaris(form, gbc, row++, "Jenis Transaksi", cmbTipe);
        tambahBaris(form, gbc, row++, "Jumlah (Kg)", txtJumlahKg);
        tambahBaris(form, gbc, row++, "Supplier / Alasan Keluar", txtPihakAtauAlasan);
        tambahBaris(form, gbc, row++, "Keterangan", txtKeterangan);

        add(form, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bawah.add(btnProses);
        bawah.add(btnMuatUlang);
        add(bawah, BorderLayout.SOUTH);
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(comp, gbc);
    }

    public void muatUlangBatch() {
        BatchBuah terpilihSebelumnya = (BatchBuah) cmbBatch.getSelectedItem();
        cmbBatch.removeAllItems();

        synchronized (daftarBatch) {
            for (BatchBuah b : daftarBatch) {
                cmbBatch.addItem(b);
            }
        }

        if (terpilihSebelumnya != null) {
            for (int i = 0; i < cmbBatch.getItemCount(); i++) {
                if (cmbBatch.getItemAt(i).idBatch.equals(terpilihSebelumnya.idBatch)) {
                    cmbBatch.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void prosesTransaksi() {
        BatchBuah batch = (BatchBuah) cmbBatch.getSelectedItem();
        if (batch == null) {
            JOptionPane.showMessageDialog(this, "Pilih batch buah terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double jumlahKg;
        try {
            jumlahKg = Double.parseDouble(txtJumlahKg.getText().trim());
            if (Double.isNaN(jumlahKg) || Double.isInfinite(jumlahKg) || jumlahKg <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah (Kg) harus berupa angka lebih dari 0.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            txtJumlahKg.requestFocus();
            return;
        }

        String tipe = (String) cmbTipe.getSelectedItem();
        String infoTambahan = txtPihakAtauAlasan.getText().trim();
        String keterangan = txtKeterangan.getText().trim();
        int idStaf = (stafAktif != null) ? stafAktif.idStaf : 1;

        double stokBaru;
        if ("KELUAR".equals(tipe)) {
            if (jumlahKg > batch.stokKg + 1e-9) {
                JOptionPane.showMessageDialog(this,
                        String.format("Stok tidak mencukupi. Sisa stok: %.2f kg", batch.stokKg),
                        "Stok Kurang", JOptionPane.WARNING_MESSAGE);
                return;
            }
            stokBaru = Math.max(0.0, batch.stokKg - jumlahKg);
        } else {
            stokBaru = batch.stokKg + jumlahKg;
        }

        double subtotal = jumlahKg * batch.hargaAktifPerKg;

        // Sesuaikan nama kolom/tabel dengan skrip SQL & DAO tim Anda
        String sqlUpdateStok = "UPDATE batch_buah SET stok_kg = ? WHERE id_batch = ?";
        String sqlInsertTransaksi = "INSERT INTO transaksi (tipe_transaksi, total_item, total_nilai, keterangan, id_staf_pic) VALUES (?, ?, ?, ?, ?)";
        String sqlInsertDetail = "INSERT INTO detail_transaksi (id_transaksi, id_batch, jumlah_kg, subtotal) VALUES (?, ?, ?, ?)";
        String sqlInsertKeluar = "INSERT INTO stok_keluar (id_batch, jumlah_kg, alasan_keluar, id_staf_eksekusi) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok);
                 PreparedStatement psTrx = conn.prepareStatement(sqlInsertTransaksi, Statement.RETURN_GENERATED_KEYS)) {

                psStok.setDouble(1, stokBaru);
                psStok.setString(2, batch.idBatch);
                psStok.executeUpdate();

                String ketGabungan = keterangan.isEmpty() ? infoTambahan : infoTambahan + " - " + keterangan;
                psTrx.setString(1, tipe);
                psTrx.setInt(2, 1);
                psTrx.setDouble(3, subtotal);
                psTrx.setString(4, ketGabungan);
                psTrx.setInt(5, idStaf);
                psTrx.executeUpdate();

                try (ResultSet keys = psTrx.getGeneratedKeys()) {
                    if (keys.next()) {
                        long idTrx = keys.getLong(1);
                        try (PreparedStatement psDet = conn.prepareStatement(sqlInsertDetail)) {
                            psDet.setLong(1, idTrx);
                            psDet.setString(2, batch.idBatch);
                            psDet.setDouble(3, jumlahKg);
                            psDet.setDouble(4, subtotal);
                            psDet.executeUpdate();
                        }
                    }
                }

                if ("KELUAR".equals(tipe)) {
                    try (PreparedStatement psKeluar = conn.prepareStatement(sqlInsertKeluar)) {
                        psKeluar.setString(1, batch.idBatch);
                        psKeluar.setDouble(2, jumlahKg);
                        psKeluar.setString(3, infoTambahan.isEmpty() ? "KELUAR" : infoTambahan);
                        psKeluar.setInt(4, idStaf);
                        psKeluar.executeUpdate();
                    }
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }

            synchronized (daftarBatch) {
                batch.stokKg = stokBaru;
            }

            JOptionPane.showMessageDialog(this, "Transaksi " + tipe + " berhasil dicatat.");
            txtJumlahKg.setText("");
            txtPihakAtauAlasan.setText("");
            txtKeterangan.setText("");
            muatUlangBatch();

            if (saatBerubah != null) {
                saatBerubah.run();
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses transaksi:\n" + ex.getMessage(),
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
