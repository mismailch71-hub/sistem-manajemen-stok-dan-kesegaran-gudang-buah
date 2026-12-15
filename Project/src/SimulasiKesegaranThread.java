import java.util.List;
import javax.swing.SwingUtilities;

public class SimulasiKesegaranThread implements Runnable {
    private final List<BatchBuah> daftarBatch;
    private final Runnable saatUpdate;

    private volatile boolean berjalan = true;
    private volatile boolean dijeda = false;
    private volatile int hariSimulasi = 0;
    private volatile int jedaMs = 3000;

    public SimulasiKesegaranThread(List<BatchBuah> daftarBatch, Runnable saatUpdate) {
        this.daftarBatch = daftarBatch;
        this.saatUpdate = saatUpdate;
    }

    @Override
    public void run() {
        while (berjalan) {
            try {
                Thread.sleep(jedaMs);
            } catch (InterruptedException e) {
                break;
            }

            if (!dijeda && berjalan) {
                prosesSatuHari();
            }
        }
    }

    private void prosesSatuHari() {
        // NOTE: lock nya list yg sama dgn panel & transaksi (Paket C), jgn diganti
        synchronized (daftarBatch) {
            for (BatchBuah b : daftarBatch) {
                b.prosesHarian();
            }
            simpanKeDatabase();
            hariSimulasi++;
        }

        if (saatUpdate != null) {
            SwingUtilities.invokeLater(saatUpdate);
        }
    }

    // INGAT DSINI: belum jadi, nnti update ke batch_buah (harga aktif, usia, level, kesegaran), ato tinggal panggil BatchBuahDAO klo Paket C udh jadi
    private void simpanKeDatabase() {
    }

    public boolean isDijeda() {
        return dijeda;
    }

    public void setDijeda(boolean dijeda) {
        this.dijeda = dijeda;
    }

    public int getHariSimulasi() {
        return hariSimulasi;
    }

    public void setJedaMs(int jedaMs) {
        this.jedaMs = jedaMs;
    }

    public void hentikan() {
        berjalan = false;
    }
}
