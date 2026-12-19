public class TransaksiKeluar extends TransaksiGudang {
    private final String keterangan;

    public TransaksiKeluar(String idTransaksi, String idBatch, int idStaf,
                           double jumlahKg, double hargaSatuan, String keterangan) {
        super(idTransaksi, idBatch, idStaf, "KELUAR", jumlahKg, hargaSatuan);
        this.keterangan = (keterangan == null || keterangan.trim().isEmpty())
                ? "Stok Keluar"
                : keterangan.trim();
    }

    @Override
    public double hitungTotalNilai() {
        return jumlahKg * hargaSatuan;
    }

    @Override
    public String getLabelStatus() {
        return "KELUAR";
    }

    public String getKeterangan() {
        return keterangan;
    }
}
