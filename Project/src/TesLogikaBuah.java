import java.util.ArrayList;
import java.util.List;

public class TesLogikaBuah {
    public static void main(String[] args) throws InterruptedException {
        List<BatchBuah> daftar = new ArrayList<>();

        daftar.add(BatchBuah.buatBatch("TAHAN_LAMA", "BTH-0001", 1, "Apel Fuji", 120, 35000, 0, 5));
        daftar.add(BatchBuah.buatBatch("SEDANG", "BTH-0002", 3, "Mangga Harumanis", 150, 25000, 0, 5));
        daftar.add(BatchBuah.buatBatch("CEPAT_MATANG", "BTH-0003", 5, "Pisang Cavendis", 250, 15000, 0, 5));

        System.out.println("=== 1. Polymorphism: tiap kategori beda laju ===");
        for (BatchBuah b : daftar) {
            System.out.println(b.namaBuah + " (" + b.getClass().getSimpleName() + "): turun 1 level tiap " + b.getHariPerLevel() + " hari, susut " + (int) (b.getSusutHargaHarian() * 100) + "% per hari");
        }

        System.out.println("\n=== 2. Simulasi 8 hari (prosesHarian dipanggil lewat BatchBuah) ===");
        for (int hari = 0; hari <= 8; hari++) {
            System.out.println("Hari ke-" + hari);
            for (BatchBuah b : daftar) {
                System.out.printf("  %-17s Rp %,7.0f  %s%n", b.namaBuah, b.hargaAktifPerKg, b.kesegaranDanKegunaan);
            }
            for (BatchBuah b : daftar) {
                b.prosesHarian();
            }
        }

        System.out.println("\n=== 3. Interface KontrolStok ===");
        BatchBuah apel = daftar.get(0);
        apel.tambahStok(30);
        System.out.println("Apel + 30 kg            -> stok " + apel.stokKg);
        System.out.println("Keluarkan 50 kg         -> " + apel.keluarkanStok(50) + ", stok " + apel.stokKg);
        System.out.println("Keluarkan 999 kg        -> " + apel.keluarkanStok(999) + ", stok " + apel.stokKg);

        System.out.println("\n=== 4. Interface DapatDiolah ===");
        for (BatchBuah b : daftar) {
            System.out.println(b.namaBuah + " Lv " + b.levelKesegaran + " layak diolah? " + b.isLayakDiolah() + (b.isLayakDiolah() ? " -> " + b.getRekomendasiOlahan() : ""));
        }

        System.out.println("\n=== 5. Thread simulasi (1 hari = 0,5 detik, tanpa GUI) ===");
        List<BatchBuah> baru = new ArrayList<>();
        baru.add(BatchBuah.buatBatch("CEPAT_MATANG", "BTH-0004", 6, "Stroberi Segar", 40, 60000, 0, 5));
        SimulasiKesegaranThread simulasi = new SimulasiKesegaranThread(baru, null);
        simulasi.setJedaMs(500);
        Thread t = new Thread(simulasi);
        t.start();

        for (int i = 0; i < 6; i++) {
            Thread.sleep(500);
            if (i == 3) {
                simulasi.setDijeda(true);
                System.out.println("  [pause]");
            }
            synchronized (baru) {
                BatchBuah s = baru.get(0);
                System.out.println("  hari simulasi " + simulasi.getHariSimulasi() + ": " + s.kesegaranDanKegunaan);
            }
        }
        simulasi.hentikan();
        t.interrupt();
        System.out.println("Thread dihentikan.");
    }
}
