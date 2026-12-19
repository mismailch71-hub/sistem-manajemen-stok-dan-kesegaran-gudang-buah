public class BuahTahanLama extends BatchBuah {
    static final double FAKTOR = 0.8;

    BuahTahanLama(String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        super(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
    }

    @Override
    String getKategori() {
        return "TAHAN_LAMA";
    }

    @Override
    void prosesHarian() {
        majukanHari(4);
    }

    @Override
    double hitungHarga() {
        return hargaSetelahSusut(FAKTOR);
    }
}
