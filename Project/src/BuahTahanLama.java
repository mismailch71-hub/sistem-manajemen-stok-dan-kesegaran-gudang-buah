public class BuahTahanLama extends BatchBuah {
    BuahTahanLama(String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        super(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
    }

    @Override
    String getKategori() {
        return "TAHAN_LAMA";
    }

    @Override
    int getHariPerLevel() {
        return 4;
    }

    @Override
    double getSusutHargaHarian() {
        return 0.02;
    }

    @Override
    public String getRekomendasiOlahan() {
        return "Jus, Selai, Pai";
    }
}
