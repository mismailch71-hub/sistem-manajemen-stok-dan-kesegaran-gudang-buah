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
        public double jumlahKg;
        public double hargaSatuan;
        public double totalNilai;
        public Timestamp tanggalTransaksi;

        public RowTransaksi(String idTransaksi, String idBatch, String namaBuah, int idStaf,
                            String namaStaf, String jenisTransaksi, double jumlahKg,
                            double hargaSatuan, double totalNilai, Timestamp tanggalTransaksi) {
            this.idTransaksi = idTransaksi;
            this.idBatch = idBatch;
            this.namaBuah = namaBuah;
            this.idStaf = idStaf;
            this.namaStaf = namaStaf;
            this.jenisTransaksi = jenisTransaksi;
            this.jumlahKg = jumlahKg;
            this.hargaSatuan = hargaSatuan;
            this.totalNilai = totalNilai;
            this.tanggalTransaksi = tanggalTransaksi;
        }
    }

    public boolean simpanTransaksi(String idTransaksi, String idBatch, int idStaf,
                                   String jenisTransaksi, double jumlahKg, double hargaSatuan) {
        pesanError = null;
        String jenis = jenisTransaksi == null ? "" : jenisTransaksi.trim().toUpperCase();
        if (!"MASUK".equals(jenis) && !"KELUAR".equals(jenis)) {
            pesanError = "Jenis transaksi harus MASUK atau KELUAR.";
            return false;
        }

        double totalNilai = jumlahKg * hargaSatuan;
        String sql = "INSERT INTO transaksi_gudang " +
                     "(id_transaksi, id_batch, id_staf, jenis_transaksi, jumlah_kg, harga_satuan, total_nilai) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTransaksi.trim());
            ps.setString(2, idBatch.trim());
            ps.setInt(3, idStaf);
            ps.setString(4, jenis);
            ps.setDouble(5, jumlahKg);
            ps.setDouble(6, hargaSatuan);
            ps.setDouble(7, totalNilai);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            pesanError = e.getMessage();
            return false;
        }
    }

    public boolean prosesTransaksiDanStok(String idTransaksi, String idBatch, int idStaf,
                                          String jenisTransaksi, double jumlahKg,
                                          double hargaSatuan, String keteranganKeluar) {
        pesanError = null;
        String jenis = jenisTransaksi == null ? "" : jenisTransaksi.trim().toUpperCase();
        if (!"MASUK".equals(jenis) && !"KELUAR".equals(jenis)) {
            pesanError = "Jenis transaksi harus MASUK atau KELUAR.";
            return false;
        }
        if (jumlahKg <= 0) {
            pesanError = "Jumlah kg harus lebih dari 0.";
            return false;
        }

        double totalNilai = jumlahKg * hargaSatuan;

        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);
            try {
                double stokSekarang = 0;
                String cekSql = "SELECT stok_kg FROM batch_buah WHERE id_batch = ? FOR UPDATE";
                try (PreparedStatement cekPs = conn.prepareStatement(cekSql)) {
                    cekPs.setString(1, idBatch.trim());
                    try (ResultSet rs = cekPs.executeQuery()) {
                        if (!rs.next()) {
                            pesanError = "Batch tidak ditemukan di database.";
                            conn.rollback();
                            return false;
                        }
                        stokSekarang = rs.getDouble("stok_kg");
                    }
                }

                if ("KELUAR".equals(jenis) && stokSekarang < jumlahKg) {
                    pesanError = "Stok tidak mencukupi. Tersedia: " + stokSekarang + " kg.";
                    conn.rollback();
                    return false;
                }

                String insTrxSql = "INSERT INTO transaksi_gudang " +
                                   "(id_transaksi, id_batch, id_staf, jenis_transaksi, jumlah_kg, harga_satuan, total_nilai) " +
                                   "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement insPs = conn.prepareStatement(insTrxSql)) {
                    insPs.setString(1, idTransaksi.trim());
                    insPs.setString(2, idBatch.trim());
                    insPs.setInt(3, idStaf);
                    insPs.setString(4, jenis);
                    insPs.setDouble(5, jumlahKg);
                    insPs.setDouble(6, hargaSatuan);
                    insPs.setDouble(7, totalNilai);
                    insPs.executeUpdate();
                }

                double stokBaru = "MASUK".equals(jenis) ? (stokSekarang + jumlahKg) : (stokSekarang - jumlahKg);
                String updBatchSql = "UPDATE batch_buah SET stok_kg = ? WHERE id_batch = ?";
                try (PreparedStatement updPs = conn.prepareStatement(updBatchSql)) {
                    updPs.setDouble(1, stokBaru);
                    updPs.setString(2, idBatch.trim());
                    updPs.executeUpdate();
                }

                if ("KELUAR".equals(jenis)) {
                    String insKeluarSql = "INSERT INTO stok_keluar " +
                                          "(id_transaksi, id_batch, id_staf, jumlah_keluar_kg, harga_per_kg, total_keluar, keterangan) " +
                                          "VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement kelPs = conn.prepareStatement(insKeluarSql)) {
                        kelPs.setString(1, idTransaksi.trim());
                        kelPs.setString(2, idBatch.trim());
                        kelPs.setInt(3, idStaf);
                        kelPs.setDouble(4, jumlahKg);
                        kelPs.setDouble(5, hargaSatuan);
                        kelPs.setDouble(6, totalNilai);
                        kelPs.setString(7, (keteranganKeluar == null || keteranganKeluar.isBlank())
                                ? "Penjualan Reguler" : keteranganKeluar.trim());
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

    public List<RowTransaksi> ambilSemuaRiwayat() {
        pesanError = null;
        List<RowTransaksi> daftar = new ArrayList<>();
        String sql = "SELECT t.id_transaksi, t.id_batch, j.nama_buah, t.id_staf, " +
                     "s.nama_lengkap, t.jenis_transaksi, t.jumlah_kg, t.harga_satuan, " +
                     "t.total_nilai, t.tanggal_transaksi " +
                     "FROM transaksi_gudang t " +
                     "LEFT JOIN batch_buah b ON t.id_batch = b.id_batch " +
                     "LEFT JOIN jenis_buah j ON b.id_jenis = j.id_jenis " +
                     "LEFT JOIN staf_gudang s ON t.id_staf = s.id_staf " +
                     "ORDER BY t.tanggal_transaksi DESC, t.id_transaksi DESC";

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new RowTransaksi(
                        rs.getString("id_transaksi"),
                        rs.getString("id_batch"),
                        rs.getString("nama_buah"),
                        rs.getInt("id_staf"),
                        rs.getString("nama_lengkap"),
                        rs.getString("jenis_transaksi"),
                        rs.getDouble("jumlah_kg"),
                        rs.getDouble("harga_satuan"),
                        rs.getDouble("total_nilai"),
                        rs.getTimestamp("tanggal_transaksi")
                ));
            }
        } catch (SQLException e) {
            pesanError = e.getMessage();
        }
        return daftar;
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
}