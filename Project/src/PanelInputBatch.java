import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;

public class PanelInputBatch extends JPanel {

    private final List<BatchBuah> daftarBatch;
    private final BatchBuahDAO batchBuahDAO;
    private final Runnable saatBerubah;

    private JTextField txtIdBatch;
    private JComboBox<BatchBuahDAO.JenisBuahItem> cmbJenis;
    private JTextField txtNamaJenisBaru;
    private JComboBox<String> cmbKategoriBaru;
    private JTextField txtBeratKg;
    private JTextField txtHargaKg;
    private JComboBox<Integer> cmbLevel;

    private JButton btnSimpan;
    private JButton btnEdit;

    public PanelInputBatch(List<BatchBuah> daftarBatch, BatchBuahDAO batchBuahDAO, Runnable saatBerubah) {
        this.daftarBatch = daftarBatch;
        this.batchBuahDAO = batchBuahDAO;
        this.saatBerubah = saatBerubah;
        buatKomponen();
        buatTampilan();
        muatJenisBuah();
        perbaruiStatusKategori();
        perbaruiIdOtomatis();
    }

    private void buatKomponen() {
        txtIdBatch = new JTextField(15);
        txtIdBatch.setEditable(false);
        Theme.gayakanInput(txtIdBatch);
        txtIdBatch.setBackground(new Color(0xEE, 0xF1, 0xEF));

        cmbJenis = new JComboBox<>();
        Theme.gayakanCombo(cmbJenis);

        txtNamaJenisBaru = new JTextField(15);
        Theme.gayakanInput(txtNamaJenisBaru);

        cmbKategoriBaru = new JComboBox<>(new String[]{"TAHAN_LAMA", "SEDANG", "CEPAT_MATANG"});
        Theme.gayakanCombo(cmbKategoriBaru);

        txtBeratKg = new JTextField(15);
        Theme.gayakanInput(txtBeratKg);

        txtHargaKg = new JTextField(15);
        Theme.gayakanInput(txtHargaKg);

        cmbLevel = buatComboLevel();
        cmbLevel.setSelectedItem(5);
        Theme.gayakanCombo(cmbLevel);

        btnSimpan = Theme.buatTombolUtama("Simpan Batch");
        btnEdit = Theme.buatTombolSekunder("Edit Batch");

        // Cukup pakai ActionListener di dropdown Jenis Buah
        cmbJenis.addActionListener(e -> perbaruiStatusKategori());

        btnSimpan.addActionListener(e -> simpanBatch());
        btnEdit.addActionListener(e -> editBatch());
    }

    private JComboBox<Integer> buatComboLevel() {
        JComboBox<Integer> combo = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Integer) {
                    int lv = (Integer) value;
                    String label;
                    switch (lv) {
                        case 5: label = "5 - Sangat Segar (Jual Normal)"; break;
                        case 4: label = "4 - Segar (Jual Normal)"; break;
                        case 3: label = "3 - Cukup Segar (Prioritas Keluar)"; break;
                        case 2: label = "2 - Layu (Jual Diskon)"; break;
                        default: label = "1 - Busuk (Afkir)"; break;
                    }
                    setText(label);
                }
                return this;
            }
        });
        return combo;
    }

    private void perbaruiStatusKategori() {
        BatchBuahDAO.JenisBuahItem pilihan = (BatchBuahDAO.JenisBuahItem) cmbJenis.getSelectedItem();
        boolean pilihDariDropdown = (pilihan != null && pilihan.idJenis > 0);

        if (pilihDariDropdown) {
            cmbKategoriBaru.setSelectedItem(pilihan.kategori);
            cmbKategoriBaru.setEnabled(false);
            txtNamaJenisBaru.setText("");
            txtNamaJenisBaru.setEnabled(false);
        } else {
            cmbKategoriBaru.setEnabled(true);
            txtNamaJenisBaru.setEnabled(true);
        }
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 12));
        setBackground(Theme.BG_UTAMA);
        setBorder(new CompoundBorder(
                new LineBorder(Theme.BORDER_HALUS, 1),
                new EmptyBorder(20, 25, 20, 25)
        ));

        JLabel judul = new JLabel("INPUT DATA BATCH BUAH");
        judul.setFont(new Font("Arial", Font.BOLD, 20));
        judul.setForeground(Theme.HEADER_GELAP);

        JPanel panelJudul = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelJudul.setOpaque(false);
        panelJudul.add(judul);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setOpaque(false);
        panelForm.setBorder(new EmptyBorder(15, 10, 15, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int baris = 0;
        tambahBaris(panelForm, gbc, baris++, "ID Batch", txtIdBatch);
        tambahBaris(panelForm, gbc, baris++, "Jenis Buah", cmbJenis);
        tambahBaris(panelForm, gbc, baris++, "Nama Jenis Buah Baru", txtNamaJenisBaru);
        tambahBaris(panelForm, gbc, baris++, "Kategori", cmbKategoriBaru);
        tambahBaris(panelForm, gbc, baris++, "Berat Stok (Kg)", txtBeratKg);
        tambahBaris(panelForm, gbc, baris++, "Harga Awal per Kg (Rp)", txtHargaKg);
        tambahBaris(panelForm, gbc, baris++, "Level Kesegaran", cmbLevel);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelTombol.setOpaque(false);
        panelTombol.add(btnSimpan);
        panelTombol.add(btnEdit);

        add(panelJudul, BorderLayout.NORTH);
        add(panelForm, BorderLayout.CENTER);
        add(panelTombol, BorderLayout.SOUTH);
    }

    private void tambahBaris(JPanel panel, GridBagConstraints gbc, int baris, String teks, JComponent komponen) {
        JLabel label = new JLabel(teks);
        label.setFont(Theme.FONT_LABEL);
        label.setForeground(Theme.TEKS_UTAMA);

        gbc.gridx = 0;
        gbc.gridy = baris;
        gbc.weightx = 0.2;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.8;
        panel.add(komponen, gbc);
    }

    public void muatJenisBuah() {
        cmbJenis.removeAllItems();
        cmbJenis.addItem(new BatchBuahDAO.JenisBuahItem(-1, "-- Pilih Jenis Buah --", ""));

        List<BatchBuahDAO.JenisBuahItem> daftar = batchBuahDAO.ambilSemuaJenisBuah();
        if (batchBuahDAO.pesanError != null) {
            JOptionPane.showMessageDialog(this, "Gagal memuat jenis buah:\n" + batchBuahDAO.pesanError,
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
            return;
        }
        for (BatchBuahDAO.JenisBuahItem item : daftar) {
            cmbJenis.addItem(item);
        }
        perbaruiStatusKategori();
    }

    private void perbaruiIdOtomatis() {
        String idBaru = batchBuahDAO.buatIdBatchOtomatis();
        if (batchBuahDAO.pesanError != null || idBaru.isEmpty()) {
            txtIdBatch.setText("");
            btnSimpan.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Gagal membuat ID Batch:\n" + batchBuahDAO.pesanError,
                    "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
        } else {
            txtIdBatch.setText(idBaru);
            btnSimpan.setEnabled(true);
        }
    }

    private double ambilAngka(JTextField field, String namaInput) {
        try {
            double nilai = Double.parseDouble(field.getText().trim().replace(',', '.'));
            if (Double.isNaN(nilai) || Double.isInfinite(nilai) || nilai <= 0) {
                throw new NumberFormatException();
            }
            return nilai;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaInput + " harus berupa angka lebih dari 0.");
        }
    }

    private void simpanBatch() {
        BatchBuahDAO.JenisBuahItem pilihan = (BatchBuahDAO.JenisBuahItem) cmbJenis.getSelectedItem();
        boolean dropdownDipilih = (pilihan != null && pilihan.idJenis > 0);
        String namaJenisBaru = txtNamaJenisBaru.getText().trim();
        String kategoriBaru = (String) cmbKategoriBaru.getSelectedItem();

        if (!dropdownDipilih && namaJenisBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih Jenis Buah dari dropdown atau isi Nama Jenis Buah Baru.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (dropdownDipilih && !namaJenisBaru.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Jangan mengisi keduanya sekaligus.\n" +
                    "Pilih salah satu: gunakan dropdown atau isi Nama Jenis Buah Baru.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String idBatch = txtIdBatch.getText().trim();
            if (idBatch.isEmpty()) {
                throw new IllegalArgumentException("ID Batch belum berhasil dibuat. Silakan coba lagi.");
            }

            double berat = ambilAngka(txtBeratKg, "Berat stok");
            double harga = ambilAngka(txtHargaKg, "Harga awal per Kg");
            int level = (Integer) cmbLevel.getSelectedItem();

            int idJenisFinal;
            String namaBuahFinal;
            String kategoriFinal;

            if (!namaJenisBaru.isEmpty()) {
                // Kondisi 1: Input jenis buah baru
                if (!namaJenisBaru.matches("[\\p{L} ]+")) {
                    throw new IllegalArgumentException("Nama jenis buah hanya boleh berisi huruf dan spasi.");
                }

                // Cek apakah nama buah sudah terdaftar di dropdown agar tidak bentrok kategori
                for (int i = 0; i < cmbJenis.getItemCount(); i++) {
                    BatchBuahDAO.JenisBuahItem item = cmbJenis.getItemAt(i);
                    if (item.idJenis > 0 && item.namaBuah.equalsIgnoreCase(namaJenisBaru)) {
                        JOptionPane.showMessageDialog(this,
                                "Jenis buah '" + item.namaBuah + "' sudah terdaftar sebagai " + item.kategori +
                                ".\nSilakan pilih dari dropdown Jenis Buah.",
                                "Jenis Buah Sudah Ada", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }

                idJenisFinal = batchBuahDAO.tambahAtauAmbilIdJenis(namaJenisBaru, kategoriBaru);
                if (idJenisFinal <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Gagal menyimpan jenis buah baru:\n" + batchBuahDAO.pesanError,
                            "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                namaBuahFinal = namaJenisBaru;
                kategoriFinal = kategoriBaru;
            } else {
                // Kondisi 2: Menggunakan jenis buah dari dropdown
                idJenisFinal = pilihan.idJenis;
                namaBuahFinal = pilihan.namaBuah;
                kategoriFinal = pilihan.kategori;
            }

            BatchBuah batchBaru = BatchBuah.buatBatch(
                    kategoriFinal, idBatch, idJenisFinal, namaBuahFinal, berat, harga, 0, level);

            boolean berhasil = batchBuahDAO.simpanBatch(batchBaru);
            if (!berhasil) {
                JOptionPane.showMessageDialog(this,
                        "Gagal menyimpan batch:\n" + batchBuahDAO.pesanError,
                        "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                return;
            }

            synchronized (daftarBatch) {
                daftarBatch.add(batchBaru);
            }

            muatJenisBuah();

            JOptionPane.showMessageDialog(this, "Batch berhasil disimpan dengan ID " + idBatch);
            kosongkanForm();
            perbaruiIdOtomatis();

            if (saatBerubah != null) {
                saatBerubah.run();
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editBatch() {
        String idBatch = JOptionPane.showInputDialog(this,
                "Masukkan ID Batch yang ingin diedit:", "Edit Batch", JOptionPane.QUESTION_MESSAGE);
        if (idBatch == null || idBatch.trim().isEmpty()) {
            return;
        }
        idBatch = idBatch.trim();

        BatchBuah batchLama = null;
        synchronized (daftarBatch) {
            for (BatchBuah batch : daftarBatch) {
                if (batch.idBatch.equalsIgnoreCase(idBatch)) {
                    batchLama = batch;
                    break;
                }
            }
        }
        if (batchLama == null) {
            JOptionPane.showMessageDialog(this, "Batch dengan ID tersebut tidak ditemukan.");
            return;
        }

        // Identitas buah (idJenis, namaBuah, kategori) tidak diubah agar batch tidak tertukar
        JTextField fieldBerat = new JTextField(String.valueOf(batchLama.stokKg));
        JTextField fieldHarga = new JTextField(String.valueOf(batchLama.hargaAwalPerKg));
        JComboBox<Integer> fieldLevel = buatComboLevel();
        fieldLevel.setSelectedItem(batchLama.levelKesegaran);

        JPanel panelEdit = new JPanel(new GridLayout(0, 2, 8, 8));
        panelEdit.add(new JLabel("Jenis Buah:"));
        panelEdit.add(new JLabel(batchLama.namaBuah + " (" + batchLama.kategori + ")"));
        panelEdit.add(new JLabel("Berat Stok (Kg):"));
        panelEdit.add(fieldBerat);
        panelEdit.add(new JLabel("Harga Awal per Kg (Rp):"));
        panelEdit.add(fieldHarga);
        panelEdit.add(new JLabel("Level Kesegaran:"));
        panelEdit.add(fieldLevel);

        int hasilDialog = JOptionPane.showConfirmDialog(this, panelEdit,
                "Edit Data Batch " + idBatch, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (hasilDialog != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double berat = ambilAngka(fieldBerat, "Berat stok");
            double harga = ambilAngka(fieldHarga, "Harga awal per Kg");
            int level = (Integer) fieldLevel.getSelectedItem();

            BatchBuah batchBaru = BatchBuah.buatBatch(
                    batchLama.kategori, batchLama.idBatch, batchLama.idJenis,
                    batchLama.namaBuah, berat, harga, batchLama.usiaHari, level);

            if (!batchBuahDAO.editBatch(batchBaru)) {
                JOptionPane.showMessageDialog(this,
                        "Gagal mengedit batch:\n" + batchBuahDAO.pesanError,
                        "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
                return;
            }

            synchronized (daftarBatch) {
                for (int i = 0; i < daftarBatch.size(); i++) {
                    if (daftarBatch.get(i).idBatch.equalsIgnoreCase(idBatch)) {
                        daftarBatch.set(i, batchBaru);
                        break;
                    }
                }
            }

            JOptionPane.showMessageDialog(this, "Data batch berhasil diperbarui.");
            if (saatBerubah != null) {
                saatBerubah.run();
            }

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(),
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void kosongkanForm() {
        txtNamaJenisBaru.setText("");
        txtBeratKg.setText("");
        txtHargaKg.setText("");
        cmbLevel.setSelectedItem(5);
        if (cmbJenis.getItemCount() > 0) {
            cmbJenis.setSelectedIndex(0);
        }
        perbaruiStatusKategori();
    }
}