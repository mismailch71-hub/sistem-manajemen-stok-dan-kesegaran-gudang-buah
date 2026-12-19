import java.awt.*;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PanelTransaksiStok extends JPanel {

    // Warna tema sesuai screenshot UI Gudang Buah
    private static final Color HIJAU_UTAMA = new Color(0x1E, 0x46, 0x31);
    private static final Color BG_PANEL    = new Color(0xF4, 0xF8, 0xF5);
    private static final Color BG_MINT     = new Color(0xE4, 0xF0, 0xE8);
    private static final Color WARNA_BORDER = new Color(0xC9, 0xD8, 0xCE);
    private static final Color WARNA_TEKS   = new Color(0x1F, 0x2D, 0x24);

    private final List<BatchBuah> daftarBatch;
    private final StafGudang stafAktif;
    private final Runnable saatBerubah;

    private final BatchBuahDAO batchBuahDAO = new BatchBuahDAO();
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private JTextField txtIdTransaksi;
    private JComboBox<BatchBuah> cmbBatch;
    private JComboBox<String> cmbStatus;
    private JTextField txtJumlahKg;
    private JTextField txtHargaPerKg;
    private JLabel lblTotalNilai;
    private JTextField txtTujuanSumber;
    private JTextField txtKeterangan;
    private JLabel lblTujuanSumber;
    private JButton btnProses;
    private JButton btnRefresh;

    public PanelTransaksiStok(List<BatchBuah> daftarBatch, StafGudang stafAktif, Runnable saatBerubah) {
        this.daftarBatch = daftarBatch;
        this.stafAktif = stafAktif;
        this.saatBerubah = saatBerubah;

        buatKomponen();
        buatTampilan();
        muatUlangBatch();
    }

    private void buatKomponen() {
        txtIdTransaksi = new JTextField(15);
        txtIdTransaksi.setEditable(false);
        txtIdTransaksi.setBackground(new Color(0xEE, 0xF1, 0xEF));
        gayaBorderField(txtIdTransaksi);

        cmbBatch = new JComboBox<>();
        cmbBatch.setBackground(Color.WHITE);
        cmbBatch.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof BatchBuah) {
                    BatchBuah b = (BatchBuah) value;
                    setText(String.format("%s - %s (%.2f kg)", b.idBatch, b.namaBuah, b.stokKg));
                }
                return this;
            }
        });

        cmbStatus = new JComboBox<>(new String[]{"MASUK", "TERDISTRIBUSI", "BUSUK", "RUSAK"});
        cmbStatus.setBackground(Color.WHITE);

        txtJumlahKg = buatFieldInput();
        txtHargaPerKg = buatFieldInput();
        txtTujuanSumber = buatFieldInput();
        txtKeterangan = buatFieldInput();

        lblTujuanSumber = new JLabel("Sumber / Supplier");
        lblTotalNilai = new JLabel("Rp 0");
        lblTotalNilai.setFont(new Font("Arial", Font.BOLD, 13));
        lblTotalNilai.setForeground(HIJAU_UTAMA);
        lblTotalNilai.setOpaque(true);
        lblTotalNilai.setBackground(BG_MINT);
        lblTotalNilai.setBorder(new CompoundBorder(
                new LineBorder(WARNA_BORDER, 1),
                new EmptyBorder(6, 10, 6, 10)
        ));

        btnProses = new JButton("Catat Pergerakan");
        btnRefresh = new JButton("Refresh Batch");

        cmbBatch.addActionListener(e -> perbaruiHargaOtomatis());
        cmbStatus.addActionListener(e -> perbaruiLabelTujuan());

        DocumentListener listenerHitung = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitungEstimasiTotal(); }
            public void removeUpdate(DocumentEvent e) { hitungEstimasiTotal(); }
            public void changedUpdate(DocumentEvent e) { hitungEstimasiTotal(); }
        };
        txtJumlahKg.getDocument().addDocumentListener(listenerHitung);
        txtHargaPerKg.getDocument().addDocumentListener(listenerHitung);

        btnProses.addActionListener(e -> prosesTransaksi());
        btnRefresh.addActionListener(e -> muatUlangBatch());
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 12));
        setBackground(BG_PANEL);
        setBorder(new CompoundBorder(
                new LineBorder(WARNA_BORDER, 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        // Judul panel mengikuti gaya screenshot
        JLabel judul = new JLabel("TRANSAKSI & PERGERAKAN STOK");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(Color.BLACK);
        JPanel panelJudul = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelJudul.setOpaque(false);
        panelJudul.add(judul);
        add(panelJudul, BorderLayout.NORTH);

        // Form 2 kolom (label kiri, input lebar di kanan)
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(12, 0, 12, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int baris = 0;
        tambahBaris(form, gbc, baris++, new JLabel("ID Transaksi"), txtIdTransaksi);
        tambahBaris(form, gbc, baris++, new JLabel("Pilih Batch Buah"), cmbBatch);
        tambahBaris(form, gbc, baris++, new JLabel("Status Pergerakan"), cmbStatus);
        tambahBaris(form, gbc, baris++, new JLabel("Jumlah (Kg)"), txtJumlahKg);
        tambahBaris(form, gbc, baris++, new JLabel("Harga per Kg (Rp)"), txtHargaPerKg);
        tambahBaris(form, gbc, baris++, new JLabel("Estimasi Total Nilai"), lblTotalNilai);
        tambahBaris(form, gbc, baris++, lblTujuanSumber, txtTujuanSumber);
        tambahBaris(form, gbc, baris++, new JLabel("Keterangan"), txtKeterangan);

        JPanel bungkusForm = new JPanel(new BorderLayout());
        bungkusForm.setOpaque(false);
        bungkusForm.add(form, BorderLayout.NORTH);
        add(bungkusForm, BorderLayout.CENTER);

        // Tombol di tengah bawah seperti screenshot Input Batch
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        panelTombol.setOpaque(false);
        panelTombol.add(btnProses);
        panelTombol.add(btnRefresh);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private JTextField buatFieldInput() {
        JTextField field = new JTextField(15);
        field.setBackground(Color.WHITE);
        field.setForeground(WARNA_TEKS);
        gayaBorderField(field);
        return field;
    }

    private void gayaBorderField(JTextField field) {
        field.setBorder(new CompoundBorder(
                new LineBorder(WARNA_BORDER, 1),
                new EmptyBorder(5, 8, 5, 8)
        ));
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, JLabel label, JComponent input) {
        label.setForeground(WARNA_TEKS);
        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.15;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.85;
        panel.add(input, gbc);
    }

    // Mengambil ulang daftar batch dari MySQL dan menyinkronkan ke list bersama
    public void muatUlangBatch() {
        String idTerpilih = null;
        if (cmbBatch.getSelectedItem() instanceof BatchBuah) {
            idTerpilih = ((BatchBuah) cmbBatch.getSelectedItem()).idBatch;
        }

        List<BatchBuah> dariDb = batchBuahDAO.ambilSemuaBatch();
        if (batchBuahDAO.pesanError == null && daftarBatch != null) {
            synchronized (daftarBatch) {
                daftarBatch.clear();
                daftarBatch.addAll(dariDb);
            }
        }

        cmbBatch.removeAllItems();
        if (daftarBatch != null) {
            synchronized (daftarBatch) {
                for (BatchBuah b : daftarBatch) {
                    cmbBatch.addItem(b);
                }
            }
        }

        if (idTerpilih != null) {
            for (int i = 0; i < cmbBatch.getItemCount(); i++) {
                if (cmbBatch.getItemAt(i).idBatch.equals(idTerpilih)) {
                    cmbBatch.setSelectedIndex(i);
                    break;
                }
            }
        }

        txtIdTransaksi.setText(transaksiDAO.buatIdTransaksiOtomatis());
        perbaruiHargaOtomatis();
    }

    private void perbaruiHargaOtomatis() {
        if (cmbBatch.getSelectedItem() instanceof BatchBuah) {
            BatchBuah b = (BatchBuah) cmbBatch.getSelectedItem();
            txtHargaPerKg.setText(String.format(Locale.US, "%.0f", b.hargaAktifPerKg));
        }
        hitungEstimasiTotal();
    }

    private void perbaruiLabelTujuan() {
        String status = (String) cmbStatus.getSelectedItem();
        if ("MASUK".equals(status)) {
            lblTujuanSumber.setText("Sumber / Supplier");
        } else if ("TERDISTRIBUSI".equals(status)) {
            lblTujuanSumber.setText("Tujuan Distribusi");
        } else {
            lblTujuanSumber.setText("Penyebab / Lokasi");
        }
    }

    private void hitungEstimasiTotal() {
        try {
            double jumlah = Double.parseDouble(txtJumlahKg.getText().trim().replace(',', '.'));
            double harga = Double.parseDouble(txtHargaPerKg.getText().trim().replace(',', '.'));
            if (jumlah < 0 || harga < 0) {
                lblTotalNilai.setText("Rp 0");
                return;
            }
            lblTotalNilai.setText(String.format("Rp %.0f", jumlah * harga));
        } catch (NumberFormatException e) {
            lblTotalNilai.setText("Rp 0");
        }
    }

    private void prosesTransaksi() {
        if (!(cmbBatch.getSelectedItem() instanceof BatchBuah)) {
            JOptionPane.showMessageDialog(this, "Pilih batch buah terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        BatchBuah batch = (BatchBuah) cmbBatch.getSelectedItem();

        double jumlahKg;
        double hargaPerKg;
        try {
            jumlahKg = Double.parseDouble(txtJumlahKg.getText().trim().replace(',', '.'));
            hargaPerKg = Double.parseDouble(txtHargaPerKg.getText().trim().replace(',', '.'));
            if (jumlahKg <= 0 || hargaPerKg < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah (Kg) harus > 0 dan harga tidak boleh negatif.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idTrx = txtIdTransaksi.getText().trim();
        String status = (String) cmbStatus.getSelectedItem();
        String tujuan = txtTujuanSumber.getText().trim();
        String ket = txtKeterangan.getText().trim();
        String ketGabungan = gabungKeterangan(status, tujuan, ket);
        int idStaf = (stafAktif != null) ? stafAktif.idStaf : 1;

        // Buat objek sesuai hierarki OOP TransaksiGudang
        TransaksiGudang trx;
        if ("MASUK".equals(status)) {
            trx = new TransaksiMasuk(idTrx, batch.idBatch, idStaf, jumlahKg, hargaPerKg);
        } else {
            trx = new TransaksiKeluar(idTrx, batch.idBatch, idStaf, jumlahKg, hargaPerKg, ketGabungan);
        }

        // Simpan transaksi + update stok_kg + simpan stok_keluar dalam satu transaksi JDBC
        boolean berhasil = transaksiDAO.prosesTransaksiDanStok(trx, status, ketGabungan);
        if (!berhasil) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan transaksi:\n" + transaksiDAO.pesanError,
                    "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Perbarui stok di memory agar langsung sinkron di PanelMonitoringStok
        synchronized (daftarBatch) {
            if ("MASUK".equals(status)) {
                batch.tambahStok(jumlahKg);
            } else {
                batch.keluarkanStok(jumlahKg);
            }
        }

        JOptionPane.showMessageDialog(this,
                String.format("Transaksi %s berhasil disimpan!\nID: %s\nBatch: %s (%s)\nTotal: Rp %.0f",
                        status, idTrx, batch.idBatch, batch.namaBuah, trx.hitungTotalNilai()));

        txtJumlahKg.setText("");
        txtTujuanSumber.setText("");
        txtKeterangan.setText("");

        if (saatBerubah != null) {
            saatBerubah.run();
        } else {
            muatUlangBatch();
        }
    }

    private String gabungKeterangan(String status, String tujuan, String ket) {
        if (!tujuan.isEmpty() && !ket.isEmpty()) return tujuan + " - " + ket;
        if (!tujuan.isEmpty()) return tujuan;
        if (!ket.isEmpty()) return ket;
        if ("MASUK".equals(status)) return "Stok Masuk Gudang";
        if ("TERDISTRIBUSI".equals(status)) return "Distribusi Cabang";
        if ("BUSUK".equals(status)) return "Buah Busuk";
        return "Barang Rusak";
    }
}
