import java.awt.*;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class PanelTransaksiStok extends JPanel {

    private final List<BatchBuah> daftarBatch;
    private final StafGudang stafAktif;
    private final Runnable saatBerubah;

    private final BatchBuah batchBuahDAO = new BatchBuahDAO();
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
        txtIdTransaksi.setBackground(Theme.BG_UTAMA);
        Theme.gayakanInput(txtIdTransaksi);

        cmbBatch = new JComboBox<>();
        Theme.gayakanCombo(cmbBatch);
        cmbBatch.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof BatchBuah b) {
                    setText(String.format(Locale.US, "%s - %s (%.2f kg)", b.idBatch, b.namaBuah, b.stokKg));
                }
                return this;
            }
        });

        cmbStatus = new JComboBox<>(new String[]{"MASUK", "TERDISTRIBUSI", "BUSUK", "RUSAK"});
        Theme.gayakanCombo(cmbStatus);

        txtJumlahKg = buatFieldInput();
        txtHargaPerKg = buatFieldInput();
        txtTujuanSumber = buatFieldInput();
        txtKeterangan = buatFieldInput();

        lblTujuanSumber = new JLabel("Sumber / Supplier");
        lblTotalNilai = new JLabel("Rp 0");
        lblTotalNilai.setFont(Theme.FONT_LABEL);
        lblTotalNilai.setForeground(Theme.AKSEN_UTAMA);
        lblTotalNilai.setOpaque(true);
        lblTotalNilai.setBackground(Theme.TEKS_SOFT_HIJAU);
        lblTotalNilai.setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        btnProses = Theme.buatTombolUtama("Catat Pergerakan");
        btnRefresh = Theme.buatTombolSekunder("Refresh Batch");

        cmbBatch.addActionListener(e -> perbaruiHargaOtomatis());
        cmbStatus.addActionListener(e -> perbaruiLabelTujuan());

        DocumentListener listenerHitung = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { hitungEstimasiTotal(); }
            @Override public void removeUpdate(DocumentEvent e) { hitungEstimasiTotal(); }
            @Override public void changedUpdate(DocumentEvent e) { hitungEstimasiTotal(); }
        };
        txtJumlahKg.getDocument().addDocumentListener(listenerHitung);
        txtHargaPerKg.getDocument().addDocumentListener(listenerHitung);

        btnProses.addActionListener(e -> prosesTransaksi());
        btnRefresh.addActionListener(e -> muatUlangBatch());
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 12));
        setBackground(Theme.BG_UTAMA);
        setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1, true),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel judul = new JLabel("TRANSAKSI & PERGERAKAN STOK");
        judul.setFont(Theme.FONT_JUDUL);
        judul.setForeground(Theme.TEKS_UTAMA);

        JPanel panelJudul = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelJudul.setOpaque(false);
        panelJudul.add(judul);
        add(panelJudul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.KARTU_PUTIH);
        form.setBorder(Theme.borderKartu());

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

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        panelTombol.setOpaque(false);
        panelTombol.add(btnProses);
        panelTombol.add(btnRefresh);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private JTextField buatFieldInput() {
        JTextField field = new JTextField(15);
        Theme.gayakanInput(field);
        return field;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, JLabel label, JComponent input) {
        label.setFont(Theme.FONT_LABEL);
        label.setForeground(Theme.TEKS_UTAMA);

        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.2;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        panel.add(input, gbc);
    }

    public void muatUlangBatch() {
        String idTerpilih = (cmbBatch.getSelectedItem() instanceof BatchBuah b) ? b.idBatch : null;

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
        if (cmbBatch.getSelectedItem() instanceof BatchBuah b) {
            txtHargaPerKg.setText(String.format(Locale.US, "%.0f", b.hargaAktifPerKg));
        } else {
            txtHargaPerKg.setText("0");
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

    private Double parseAngkaPositif(String teks, boolean bolehNol) {
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            double val = Double.parseDouble(teks.trim().replace(',', '.'));
            if (!Double.isFinite(val)) {
                return null;
            }
            if (bolehNol ? val < 0 : val <= 0) {
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void hitungEstimasiTotal() {
        Double jumlah = parseAngkaPositif(txtJumlahKg.getText(), true);
        Double harga = parseAngkaPositif(txtHargaPerKg.getText(), true);
        if (jumlah == null || harga == null) {
            lblTotalNilai.setText("Rp 0");
            return;
        }
        lblTotalNilai.setText(String.format(Locale.US, "Rp %.0f", jumlah * harga));
    }

    private void prosesTransaksi() {
        if (!(cmbBatch.getSelectedItem() instanceof BatchBuah batch)) {
            JOptionPane.showMessageDialog(this, "Pilih batch buah terlebih dahulu.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Double jumlahKg = parseAngkaPositif(txtJumlahKg.getText(), false);
        Double hargaPerKg = parseAngkaPositif(txtHargaPerKg.getText(), true);
        if (jumlahKg == null || hargaPerKg == null) {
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

        TransaksiGudang trx = "MASUK".equals(status)
                ? new TransaksiMasuk(idTrx, batch.idBatch, idStaf, jumlahKg, hargaPerKg)
                : new TransaksiKeluar(idTrx, batch.idBatch, idStaf, jumlahKg, hargaPerKg, ketGabungan);

        btnProses.setEnabled(false);
        boolean berhasil = transaksiDAO.prosesTransaksiDanStok(trx, status, ketGabungan);
        btnProses.setEnabled(true);

        if (!berhasil) {
            String pesan = (transaksiDAO.pesanError != null) ? transaksiDAO.pesanError : "Gagal menyimpan transaksi.";
            JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (daftarBatch != null) {
            synchronized (daftarBatch) {
                if ("MASUK".equals(status)) {
                    batch.tambahStok(jumlahKg);
                } else {
                    batch.keluarkanStok(jumlahKg);
                }
            }
        }

        JOptionPane.showMessageDialog(this,
                String.format(Locale.US,
                        "Transaksi %s berhasil disimpan!%nID: %s%nBatch: %s (%s)%nTotal: Rp %.0f",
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
        return switch (status) {
            case "MASUK" -> "Stok Masuk Gudang";
            case "TERDISTRIBUSI" -> "Distribusi Cabang";
            case "BUSUK" -> "Buah Busuk";
            default -> "Barang Rusak";
        };
    }
}
