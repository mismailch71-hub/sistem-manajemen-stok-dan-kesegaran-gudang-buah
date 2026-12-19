import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {
    public String pesanError;

    public static class RowTransaksi {
        public String idTransaksi;
        public String idBatch;
        public String namaBuah;
        public int idStaf;
        public String namaStaf;
        public String jenisTransaksi;
        public String statusTampil;
        public double jumlahKg;
        public double hargaSatuan;
        public double totalNilai;
        public String keterangan;
        public Timestamp tanggalTransaksi;

        public RowTransaksi(String idTransaksi, String idBatch, String namaBuah, int idStaf,
                            String namaStaf, String jenisTransaksi, String statusTampil,
                            double jumlahKg, double hargaSatuan, double totalNilai,
                            String keterangan, Timestamp tanggalTransaksi) {
            this.idTransaksi = idTransaksi;
            this.idBatch = idBatch;
            this.namaBuah = namaBuah;
            this.idStaf = idStaf;
            this.namaStaf = namaStaf;
            this.jenisTransaksi = jenisTransaksi;
            this.statusTampil = statusTampil;
            this.jumlahKg = jumlahKg;
            this.hargaSatuan = hargaSatuan;
            this.totalNilai = totalNilai;
            this.keterangan = keterangan;
            this.tanggalTransaksi = tanggalTransaksi;
        }
    }

    // Membuat ID transaksi otomatis seperti TRX-0001, TRX-0002, dst.
    public String buatIdTransaksiOtomatis() {
        pesanError = null;
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(id_transaksi, 5) AS UNSIGNED)), 0) + 1 AS nomor " +
                     "FROM transaksi_gudang WHERE id_transaksi REGEXP '^TRX-[0-9]+$'";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return String.format("TRX-%04d", rs.getInt("nomor"));
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return "TRX-" + System.currentTimeMillis();
    }

    // Menyimpan objek TransaksiMasuk / TransaksiKeluar ke tabel transaksi_gudang
    public boolean simpanTransaksi(TransaksiGudang trx) {
        pesanError = null;
        String sql = "INSERT INTO transaksi_gudang " +
                     "(id_transaksi, id_batch, id_staf, jenis_transaksi, jumlah_kg, harga_satuan, total_nilai) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, trx.getIdTransaksi().trim());
            ps.setString(2, trx.getIdBatch().trim());
            ps.setInt(3, trx.getIdStaf());
            ps.setString(4, trx.getJenisTransaksi());
            ps.setDouble(5, trx.getJumlahKg());
            ps.setDouble(6, trx.getHargaSatuan());
            ps.setDouble(7, trx.hitungTotalNilai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    // Menyimpan transaksi, memperbarui stok batch_buah, dan mencatat stok_keluar jika KELUAR
    public boolean prosesTransaksiDanStok(TransaksiGudang trx, String statusDetail, String keteranganKeluar) {
        pesanError = null;
        String jenis = trx.getJenisTransaksi();
        double jumlahKg = trx.getJumlahKg();
        double hargaSatuan = trx.getHargaSatuan();
        double totalNilai = trx.hitungTotalNilai();

        if (jumlahKg <= 0) {
            pesanError = "Jumlah kg harus lebih dari 0.";
            return false;
        }

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Cek stok batch saat ini
                double stokSekarang;
                String cekSql = "SELECT stok_kg FROM batch_buah WHERE id_batch = ? FOR UPDATE";
                try (PreparedStatement cekPs = conn.prepareStatement(cekSql)) {
                    cekPs.setString(1, trx.getIdBatch().trim());
                    try (ResultSet rs = cekPs.executeQuery()) {
                        if (!rs.next()) {
                            pesanError = "Batch tidak ditemukan di database.";
                            conn.rollback();
                            return false;
                        }
                        stokSekarang = rs.getDouble("stok_kg");
                    }
                }

                // 2. Validasi jika stok keluar melebihi sisa stok
                if ("KELUAR".equals(jenis) && stokSekarang + 1e-9 < jumlahKg) {
                    pesanError = String.format("Stok tidak mencukupi. Tersedia: %.2f kg.", stokSekarang);
                    conn.rollback();
                    return false;
                }

                // 3. Simpan ke tabel transaksi_gudang (ENUM hanya MASUK / KELUAR)
                String insTrxSql = "INSERT INTO transaksi_gudang " +
                                   "(id_transaksi, id_batch, id_staf, jenis_transaksi, jumlah_kg, harga_satuan, total_nilai) " +
                                   "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement insPs = conn.prepareStatement(insTrxSql)) {
                    insPs.setString(1, trx.getIdTransaksi().trim());
                    insPs.setString(2, trx.getIdBatch().trim());
                    insPs.setInt(3, trx.getIdStaf());
                    insPs.setString(4, jenis);
                    insPs.setDouble(5, jumlahKg);
                    insPs.setDouble(6, hargaSatuan);
                    insPs.setDouble(7, totalNilai);
                    insPs.executeUpdate();
                }

                // 4. Update stok pada tabel batch_buah
                double stokBaru = "MASUK".equals(jenis)
                        ? (stokSekarang + jumlahKg)
                        : Math.max(0.0, stokSekarang - jumlahKg);
                String updSql = "UPDATE batch_buah SET stok_kg = ? WHERE id_batch = ?";
                try (PreparedStatement updPs = conn.prepareStatement(updSql)) {
                    updPs.setDouble(1, stokBaru);
                    updPs.setString(2, trx.getIdBatch().trim());
                    updPs.executeUpdate();
                }

                // 5. Simpan detail status (TERDISTRIBUSI / BUSUK / RUSAK) di tabel stok_keluar
                if ("KELUAR".equals(jenis)) {
                    String tagStatus = (statusDetail == null || statusDetail.trim().isEmpty())
                            ? "KELUAR" : statusDetail.trim().toUpperCase();
                    String ketFinal = "[" + tagStatus + "] " +
                            ((keteranganKeluar == null || keteranganKeluar.trim().isEmpty())
                                    ? "Stok Keluar" : keteranganKeluar.trim());

                    String insKeluarSql = "INSERT INTO stok_keluar " +
                                          "(id_transaksi, id_batch, id_staf, jumlah_keluar_kg, harga_per_kg, total_keluar, keterangan) " +
                                          "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement kelPs = conn.prepareStatement(insKeluarSql)) {
                        kelPs.setString(1, trx.getIdTransaksi().trim());
                        kelPs.setString(2, trx.getIdBatch().trim());
                        kelPs.setInt(3, trx.getIdStaf());
                        kelPs.setDouble(4, jumlahKg);
                        kelPs.setDouble(5, hargaSatuan);
                        kelPs.setDouble(6, totalNilai);
                        kelPs.setString(7, ketFinal);
                        kelPs.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                pesanError = ex.getMessage();
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    // Mengambil seluruh riwayat transaksi dari database
    public List<RowTransaksi> ambilSemuaRiwayat() {
        pesanError = null;
        List<RowTransaksi> daftar = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.id_batch, j.nama_buah, t.id_staf, " +
                     "s.nama_lengkap, t.jenis_transaksi, t.jumlah_kg, t.harga_satuan, " +
                     "t.total_nilai, t.tanggal_transaksi, sk.keterangan " +
                     "FROM transaksi_gudang t " +
                     "LEFT JOIN batch_buah b ON t.id_batch = b.id_batch " +
                     "LEFT JOIN jenis_buah j ON b.id_jenis = j.id_jenis " +
                     "LEFT JOIN staf_gudang s ON t.id_staf = s.id_staf " +
                     "LEFT JOIN stok_keluar sk ON t.id_transaksi = sk.id_transaksi " +
                     "ORDER BY t.tanggal_transaksi DESC, t.id_transaksi DESC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String jenisDb = rs.getString("jenis_transaksi");
                String ketDb = rs.getString("keterangan");
                String statusTampil = ambilStatusTampil(jenisDb, ketDb);
                String ketBersih = bersihkanKeterangan(jenisDb, ketDb);

                daftar.add(new RowTransaksi(
                        rs.getString("id_transaksi"),
                        rs.getString("id_batch"),
                        rs.getString("nama_buah") != null ? rs.getString("nama_buah") : "-",
                        rs.getInt("id_staf"),
                        rs.getString("nama_lengkap") != null ? rs.getString("nama_lengkap") : "-",
                        jenisDb,
                        statusTampil,
                        rs.getDouble("jumlah_kg"),
                        rs.getDouble("harga_satuan"),
                        rs.getDouble("total_nilai"),
                        ketBersih,
                        rs.getTimestamp("tanggal_transaksi")
                ));
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return daftar;
    }

    public boolean ubahTransaksi(String idTransaksi, double jumlahKg, double hargaSatuan) {
        pesanError = null;
        double totalNilai = jumlahKg * hargaSatuan;
        String sql = "UPDATE transaksi_gudang SET jumlah_kg = ?, harga_satuan = ?, total_nilai = ? " +
                     "WHERE id_transaksi = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, jumlahKg);
            ps.setDouble(2, hargaSatuan);
            ps.setDouble(3, totalNilai);
            ps.setString(4, idTransaksi.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public boolean hapusTransaksi(String idTransaksi) {
        pesanError = null;
        String sql = "DELETE FROM transaksi_gudang WHERE id_transaksi = ?";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTransaksi.trim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    // Membaca status detail dari awalan "[STATUS] ..." pada keterangan stok_keluar
    private String ambilStatusTampil(String jenisDb, String ketDb) {
        if ("MASUK".equals(jenisDb)) {
            return "MASUK";
        }
        if (ketDb != null) {
            if (ketDb.startsWith("[TERDISTRIBUSI]")) return "TERDISTRIBUSI";
            if (ketDb.startsWith("[BUSUK]")) return "BUSUK";
            if (ketDb.startsWith("[RUSAK]")) return "RUSAK";
        }
        return "KELUAR";
    }

    private String bersihkanKeterangan(String jenisDb, String ketDb) {
        if ("MASUK".equals(jenisDb)) {
            return "Stok Masuk Gudang";
        }
        if (ketDb == null || ketDb.trim().isEmpty()) {
            return "Stok Keluar";
        }
        int tutupKurung = ketDb.indexOf("] ");
        if (ketDb.startsWith("[") && tutupKurung > 0) {
            return ketDb.substring(tutupKurung + 2);
        }
        return ketDb;
    }
}
