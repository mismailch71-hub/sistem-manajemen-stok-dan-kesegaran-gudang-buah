public abstract class BatchBuah implements KontrolStok {
    static final double SUSUT_DASAR = 0.04;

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
        hargaAktifPerKg = hitungHarga();
        perbaruiKesegaranDanKegunaan();
    }

    abstract String getKategori();

    abstract void prosesHarian();

    abstract double hitungHarga();

    void majukanHari(int hariPerLevel) {
        usiaHari++;
        if (levelKesegaran > 1 && usiaHari % hariPerLevel == 0) {
            levelKesegaran--;
        }
        hargaAktifPerKg = hitungHarga();
        perbaruiKesegaranDanKegunaan();
    }

    double hargaSetelahSusut(double faktor) {
        double harga = hargaAwalPerKg - (hargaAwalPerKg * SUSUT_DASAR * faktor * usiaHari);
        double batasBawah = hargaAwalPerKg * 0.10; // note: harga aktif minimal 10% dri harga awal
        if (harga < batasBawah) {
            harga = batasBawah;
        }
        return harga;
    }

    @Override
    public void tambahStok(double kg) {
        if (kg <= 0) {
            throw new IllegalArgumentException("Jumlah tambah stok harus lebih dari 0");
        }
        stokKg = stokKg + kg;
    }

    @Override
    public void keluarkanStok(double kg) {
        if (kg <= 0) {
            throw new IllegalArgumentException("Jumlah keluar harus lebih dari 0");
        }
        if (kg > stokKg + 1e-9) {
            throw new IllegalArgumentException("Stok tidak cukup, sisa " + stokKg + " kg");
        }
        stokKg = Math.max(0, stokKg - kg);
    }

    void editData(String namaBuah, String kategori, double stokKg, double hargaAwalPerKg, int levelKesegaran) {
        // NOTE: kategori nempel ke subclass, kalo mau ganti kategori hrs bikin object baru lwt buatBatch()
        if (!kategori.equals(getKategori())) {
            throw new IllegalArgumentException("Kategori tidak bisa diganti, buat batch baru");
        }
        if (stokKg < 0) {
            throw new IllegalArgumentException("Stok tidak boleh minus");
        }
        if (hargaAwalPerKg <= 0) {
            throw new IllegalArgumentException("Harga awal harus lebih dari 0");
        }
        if (levelKesegaran < 1 || levelKesegaran > 5) {
            throw new IllegalArgumentException("Level kesegaran harus 1 sampai 5");
        }
        this.namaBuah = namaBuah;
        this.stokKg = stokKg;
        this.hargaAwalPerKg = hargaAwalPerKg;
        this.levelKesegaran = levelKesegaran;
        hargaAktifPerKg = hitungHarga();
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
        if (levelKesegaran >= 4) return "Jual Normal";
        if (levelKesegaran == 3) return "Prioritas Keluar";
        if (levelKesegaran == 2) return "Jual Diskon";
        return "Afkir";
    }

    void perbaruiKesegaranDanKegunaan() {
        kesegaranDanKegunaan = "Lv " + levelKesegaran + " - " + getNamaKesegaran() + " | " + getKegunaan();
    }

    String getInfoKesegaranDanKegunaan() {
        return kesegaranDanKegunaan;
    }

    private int batasiLevel(int level) {
        if (level > 5) return 5;
        if (level < 1) return 1;
        return level;
    }

    // NOTE buat Paket C: pake ini di BatchBuahDAO pas baca dari DB biar subclassnya bener
    static BatchBuah buatBatch(String kategori, String idBatch, int idJenis, String namaBuah, double stokKg, double hargaAwalPerKg, int usiaHari, int levelKesegaran) {
        if ("TAHAN_LAMA".equals(kategori)) {
            return new BuahTahanLama(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
        } else if ("CEPAT_MATANG".equals(kategori)) {
            return new BuahCepatMatang(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
        } else {
            return new BuahSedang(idBatch, idJenis, namaBuah, stokKg, hargaAwalPerKg, usiaHari, levelKesegaran);
        }
    }
}
