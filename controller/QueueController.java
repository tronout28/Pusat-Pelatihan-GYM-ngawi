package controller;

import model.adt.queue.NodeQueue;
import model.entity.Kelas;
import model.entity.Member;
import service.KelasService;
import service.KelasService.InfoJadwal;
import service.QueueService;
import service.QueueService.AntreanKelasInfo;
import service.QueueService.HasilPendaftaran;
import view.QueueView;

/**
 * Controller untuk menghubungkan QueueView dengan QueueService dan KelasService.
 */
public class QueueController {

    private final QueueService queueService;
    private final KelasService kelasService;
    private final QueueView view;

    // I.S. : queueService tidak null, view boleh null
    // F.S. : QueueController terbentuk
    public QueueController(QueueService queueService, QueueView view) {
        if (queueService == null) {
            throw new IllegalArgumentException("QueueService tidak boleh null");
        }
        this.queueService = queueService;
        this.kelasService = queueService.getKelasService();
        this.view = view != null ? view : new QueueView();
    }

    // I.S. : controller terdefinisi
    // F.S. : mengembalikan QueueService
    public QueueService getQueueService() {
        return queueService;
    }

    // I.S. : controller terdefinisi
    // F.S. : mengembalikan QueueView
    public QueueView getView() {
        return view;
    }

    // I.S. : queueService dan view terdefinisi
    // F.S. : menu antrean berjalan hingga pengguna memilih 0
    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenu();
            int pilihan = view.bacaPilihanMenu();
            berjalan = prosesPilihan(pilihan);
        }
    }

    // I.S. : pilihan terdefinisi
    // F.S. : aksi sesuai pilihan dijalankan; mengembalikan false jika pilihan 0
    public boolean prosesPilihan(int pilihan) {
        try {
            switch (pilihan) {
                case 1:
                    handleDaftarkanAtauAntre();
                    break;
                case 2:
                    handleLihatAntrean();
                    break;
                case 3:
                    handleLihatBerikutnya();
                    break;
                case 4:
                    handlePromosikanAntrean();
                    break;
                case 5:
                    handleBatalkanAntrean();
                    break;
                case 0:
                    view.tampilkanPesan("Kembali ke menu utama.");
                    return false;
                default:
                    view.tampilkanError("Pilihan menu tidak dikenal.");
                    break;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.tampilkanError(e.getMessage());
        }
        return true;
    }

    // I.S. : view dan queueService terdefinisi
    // F.S. : member didaftarkan ke kelas atau masuk antrean prioritas dan hasilnya tercetak
    private void handleDaftarkanAtauAntre() {
        String idKelas = view.bacaString("Masukkan ID Kelas  : ");
        String idMember = view.bacaString("Masukkan ID Member : ");
        HasilPendaftaran hasil = queueService.daftarkanAtauAntre(idKelas, idMember);
        if (hasil.isLangsungTerdaftar()) {
            view.tampilkanPesan("Kursi masih tersedia! Member [" + hasil.getMember().getId() + "] "
                    + hasil.getMember().getNama() + " langsung terdaftar di kelas '"
                    + hasil.getKelas().getNama() + "'.");
        } else {
            view.tampilkanPesan("Kelas '" + hasil.getKelas().getNama() + "' penuh. Member ["
                    + hasil.getMember().getId() + "] " + hasil.getMember().getNama()
                    + " (Paket: " + hasil.getMember().getJenisPaket()
                    + ") masuk antrean prioritas di posisi #" + hasil.getPosisiAntrean() + ".");
        }
    }

    // I.S. : view, kelasService, dan queueService terdefinisi
    // F.S. : antrean kelas tertentu atau ringkasan seluruh antrean tercetak
    private void handleLihatAntrean() {
        String idKelas = view.bacaString("Masukkan ID Kelas (Enter untuk ringkasan semua): ");
        if (idKelas.isEmpty() || "semua".equalsIgnoreCase(idKelas)) {
            AntreanKelasInfo[] semua = queueService.getSemuaAntreanPerKelas();
            view.tampilkanRingkasanSemuaAntrean(semua, kelasService);
            return;
        }
        Kelas kelas = kelasService.cariKelas(idKelas);
        if (kelas == null) {
            view.tampilkanError("Kelas dengan ID '" + idKelas + "' tidak ditemukan.");
            return;
        }
        InfoJadwal info = kelasService.getInfoJadwal(kelas.getId());
        int peserta = kelasService.hitungPesertaKelas(kelas.getId());
        NodeQueue[] daftar = queueService.getDaftarAntrean(kelas.getId());
        view.tampilkanDaftarAntreanKelas(info, peserta, daftar);
    }

    // I.S. : view, kelasService, dan queueService terdefinisi
    // F.S. : kandidat prioritas teratas pada antrean kelas tercetak
    private void handleLihatBerikutnya() {
        String idKelas = view.bacaString("Masukkan ID Kelas: ");
        Kelas kelas = kelasService.cariKelas(idKelas);
        if (kelas == null) {
            view.tampilkanError("Kelas dengan ID '" + idKelas + "' tidak ditemukan.");
            return;
        }
        Member berikutnya = queueService.lihatBerikutnya(kelas.getId());
        view.tampilkanBerikutnya(kelas, berikutnya);
    }

    // I.S. : view, kelasService, dan queueService terdefinisi
    // F.S. : kandidat teratas antrean dipromosikan ke kelas jika ada kursi tersedia
    private void handlePromosikanAntrean() {
        String idKelas = view.bacaString("Masukkan ID Kelas: ");
        Kelas kelas = kelasService.cariKelas(idKelas);
        if (kelas == null) {
            view.tampilkanError("Kelas dengan ID '" + idKelas + "' tidak ditemukan.");
            return;
        }
        int peserta = kelasService.hitungPesertaKelas(kelas.getId());
        if (peserta >= kelas.getKapasitas() || kelas.isPenuh()) {
            view.tampilkanError("Kelas '" + kelas.getNama() + "' masih penuh ("
                    + peserta + "/" + kelas.getKapasitas() + ").");
            return;
        }
        Member dipromosikan = queueService.promosikanDariAntrean(kelas.getId());
        if (dipromosikan != null) {
            view.tampilkanPesan("Berhasil mempromosikan [" + dipromosikan.getId() + "] " + dipromosikan.getNama()
                    + " (Paket: " + dipromosikan.getJenisPaket() + ") ke kelas '" + kelas.getNama() + "'.");
        } else {
            view.tampilkanPesan("Tidak ada member yang memenuhi syarat pada antrean kelas '" + kelas.getNama() + "'.");
        }
    }

    // I.S. : view dan queueService terdefinisi
    // F.S. : member dihapus dari antrean kelas jika ada dan hasilnya tercetak
    private void handleBatalkanAntrean() {
        String idKelas = view.bacaString("Masukkan ID Kelas  : ");
        String idMember = view.bacaString("Masukkan ID Member : ");
        boolean terhapus = queueService.batalkanAntrean(idKelas, idMember);
        if (terhapus) {
            view.tampilkanPesan("Member '" + idMember + "' berhasil dikeluarkan dari antrean kelas '" + idKelas + "'.");
        } else {
            view.tampilkanError("Member '" + idMember + "' tidak berada dalam antrean kelas '" + idKelas + "'.");
        }
    }
}
