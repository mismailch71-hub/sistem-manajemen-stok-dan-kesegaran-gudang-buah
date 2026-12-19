import java.util.List;
import javax.swing.SwingUtilities;

public class SimulasiKesegaranThread implements Runnable {
    private final List<BatchBuah> daftarBatch;
    private final Runnable saatUpdate;
    private final BatchBuahDAO batchBuahDAO = new BatchBuahDAO();

    private volatile boolean berjalan = true;
    private volatile boolean dijeda = false;
    private volatile int hariSimulasi = 0;
    private volatile int jedaMs = 3000;
    private volatile boolean simpanKeDb = true;

    private boolean errorDbSudahDicetak = false;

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

    // note: hrs kesimpen tiap hari, soalnya panel transaksi suka reload list dari DB
    private void simpanKeDatabase() {
        if (!simpanKeDb) {
            return;
        }
        boolean semuaBerhasil = true;
        for (BatchBuah b : daftarBatch) {
            if (!batchBuahDAO.updateHasilThread(b)) {
                semuaBerhasil = false;
            }
        }
        if (!semuaBerhasil && !errorDbSudahDicetak) {
            System.out.println("Simulasi gagal simpan ke database: " + batchBuahDAO.pesanError);
            errorDbSudahDicetak = true;
        } else if (semuaBerhasil) {
            errorDbSudahDicetak = false;
        }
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

    public void setSimpanKeDb(boolean simpanKeDb) {
        this.simpanKeDb = simpanKeDb;
    }

    public void hentikan() {
        berjalan = false;
    }
}
