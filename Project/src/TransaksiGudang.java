public abstract class TransaksiGudang {
    protected String idTransaksi;
    protected String idBatch;
    protected int idStaf;
    protected String jenisTransaksi;
    protected double jumlahKg;
    protected double hargaSatuan;

    public TransaksiGudang(String idTransaksi, String idBatch, int idStaf,
                           String jenisTransaksi, double jumlahKg, double hargaSatuan) {
        this.idTransaksi = idTransaksi;
        this.idBatch = idBatch;
        this.idStaf = idStaf;
        this.jenisTransaksi = jenisTransaksi;
        this.jumlahKg = jumlahKg;
        this.hargaSatuan = hargaSatuan;
    }

    public abstract double hitungTotalNilai();

    public abstract String getLabelStatus();

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public String getIdBatch() {
        return idBatch;
    }

    public int getIdStaf() {
        return idStaf;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public double getJumlahKg() {
        return jumlahKg;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }
}
