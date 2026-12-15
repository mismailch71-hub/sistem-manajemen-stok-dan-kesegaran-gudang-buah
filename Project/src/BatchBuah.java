public abstract class BatchBuah implements KontrolStok, DapatDiolah {
    String idBatch;
    int idJenis;
    String namaBuah;
    String kategori;
    double stokKg;
    double hargaAwalPerKg;
    double hargaAktifPerKg;
    int usiaHari;
    int levelKesegaran;
    String kesegaranDanKegunaan;

    BatchBuah(String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        this.idBatch = idBatch;
        this.idJenis = idJenis;
        this.namaBuah = namaBuah;
        this.kategori = getKategori();
        this.stokKg = stokKg;
        this.hargaAwalPerKg = hargaAwalPerKg;
        this.usiaHari = usiaHari;
        this.levelKesegaran = batasiLevel(levelKesegaran);
        hitungHargaAktif();
        perbaruiKesegaranDanKegunaan();
    }

    abstract String getKategori();

    abstract int getHariPerLevel();

    abstract double getSusutHargaHarian();

    void prosesHarian() {
        usiaHari++;

        if (levelKesegaran > 1 && usiaHari % getHariPerLevel() == 0) {
            levelKesegaran--;
        }

        hitungHargaAktif();
        perbaruiKesegaranDanKegunaan();
    }

    void hitungHargaAktif() {
        double harga = hargaAwalPerKg - (hargaAwalPerKg * getSusutHargaHarian() * usiaHari);
        double batasBawah = hargaAwalPerKg * 0.10; // note: harga aktif minimal 10% dri harga awal
        if (harga < batasBawah) {
            harga = batasBawah;
        }
        hargaAktifPerKg = harga;
    }

    @Override
    public void tambahStok(double kg) {
        if (kg <= 0) {
            throw new IllegalArgumentException("Jumlah tambah stok harus lebih dari 0");
        }
        stokKg = stokKg + kg;
    }

    @Override
    public boolean keluarkanStok(double kg) {
        if (kg <= 0 || kg > stokKg) {
            return false;
        }
        stokKg = stokKg - kg;
        return true;
    }

    @Override
    public boolean isLayakDiolah() {
        return levelKesegaran == 2 || levelKesegaran == 3;
    }

    // INGET DISINI: blm jadi, nanti disini cek input dulu (kategori gk boleh ganti, stok gak minus, harga > 0, level 1-5)
    void editData(String namaBuah, String kategori, double stokKg, double hargaAwalPerKg, int levelKesegaran) {
        this.namaBuah = namaBuah;
        this.stokKg = stokKg;
        this.hargaAwalPerKg = hargaAwalPerKg;
        this.levelKesegaran = batasiLevel(levelKesegaran);
        hitungHargaAktif();
        perbaruiKesegaranDanKegunaan();
    }

    String getNamaKesegaran() {
        if (levelKesegaran == 5) return "Sangat Segar";
        if (levelKesegaran == 4) return "Segar";
        if (levelKesegaran == 3) return "Cukup Segar";
        if (levelKesegaran == 2) return "Layu";
        return "Busuk";
    }

    String getKegunaan() {
        if (levelKesegaran >= 4 && isLayakDiolah()) return "Jual Segar / Olah: " + getRekomendasiOlahan();
        if (levelKesegaran >= 4) return "Jual Segar";
        if (levelKesegaran == 3) return "Jual Promo / Olah: " + getRekomendasiOlahan();
        if (levelKesegaran == 2) return "Olah: " + getRekomendasiOlahan();
        return "Afkir (Kompos/Pakan)";
    }

    void perbaruiKesegaranDanKegunaan() {
        kesegaranDanKegunaan = "Lv " + levelKesegaran + " - " + getNamaKesegaran() + " | " + getKegunaan();
    }

    private int batasiLevel(int level) {
        if (level > 5) return 5;
        if (level < 1) return 1;
        return level;
    }

    // NOTE buat Paket C: pake ini di BatchBuahDAO pas baca dari DB biar subclassnya bener
    static BatchBuah buatBatch(String kategori, String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        if (kategori.equals("TAHAN_LAMA")) {
            return new BuahTahanLama(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
        } else if (kategori.equals("CEPAT_MATANG")) {
            return new BuahCepatMatang(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
        } else {
            return new BuahSedang(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
        }
    }
}
