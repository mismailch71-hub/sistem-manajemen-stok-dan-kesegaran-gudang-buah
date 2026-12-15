public class BuahCepatMatang extends BatchBuah {
    BuahCepatMatang(String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        super(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
    }

    @Override
    String getKategori() {
        return "CEPAT_MATANG";
    }

    @Override
    int getHariPerLevel() {
        return 1;
    }

    @Override
    double getSusutHargaHarian() {
        return 0.12;
    }

    @Override
    public boolean isLayakDiolah() {
        return levelKesegaran >= 2 && levelKesegaran <= 4;
    }

    @Override
    public String getRekomendasiOlahan() {
        return "Keripik, Bolu, Smoothie";
    }
}
