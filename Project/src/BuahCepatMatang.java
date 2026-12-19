public class BuahCepatMatang extends BatchBuah {
    static final double FAKTOR = 1.4;

    BuahCepatMatang(String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        super(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
    }

    @Override
    String getKategori() {
        return "CEPAT_MATANG";
    }

    @Override
    void prosesHarian() {
        majukanHari(1);
    }

    @Override
    double hitungHarga() {
        double harga = hargaSetelahSusut(FAKTOR);
        if (levelKesegaran <= 2) {
            harga = harga * 0.8; // udah mulai busuk, potong 20% lg
        }
        return harga;
    }
}
