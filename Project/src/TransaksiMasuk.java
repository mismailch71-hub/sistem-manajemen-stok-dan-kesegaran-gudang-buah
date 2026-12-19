public class TransaksiMasuk extends TransaksiGudang {

    public TransaksiMasuk(String idTransaksi, String idBatch, int idStaf,
                          double jumlahKg, double hargaSatuan) {
        super(idTransaksi, idBatch, idStaf, "MASUK", jumlahKg, hargaSatuan);
    }

    @Override
    public double hitungTotalNilai() {
        return jumlahKg * hargaSatuan;
    }

    @Override
    public String getLabelStatus() {
        return "MASUK";
    }
}
