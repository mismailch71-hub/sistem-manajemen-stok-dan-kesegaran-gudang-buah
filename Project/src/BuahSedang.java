public class BuahSedang extends BatchBuah {
    static final double FAKTOR = 1.0;

    BuahSedang(String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        super(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
    }

    @Override
    String getKategori() {
        return "SEDANG";
    }

    @Override
    void prosesHarian() {
        majukanHari(2);
    }

    @Override
    double hitungHarga() {
        return hargaSetelahSusut(FAKTOR);
    }
}
