public class BuahSedang extends BatchBuah {
    BuahSedang(String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        super(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
    }

    @Override
    String getKategori() {
        return "SEDANG";
    }

    @Override
    int getHariPerLevel() {
        return 2;
    }

    @Override
    double getSusutHargaHarian() {
        return 0.05;
    }

    @Override
    public String getRekomendasiOlahan() {
        return "Jus, Manisan, Sirup";
    }
}
