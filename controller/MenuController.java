package controller;

import service.LaporanService;
import view.MenuUtamaView;

/**
 * Controller utama yang mengoordinasikan navigasi menu konsol
 * ke modul Member (BST), Kelas (MLL), Antrean Prioritas (Queue), dan Laporan.
 */
public class MenuController {

    private final MenuUtamaView view;
    private final MemberController memberController;
    private final KelasController kelasController;
    private final QueueController queueController;
    private final LaporanService laporanService;

    // I.S. : seluruh dependensi view, controller, dan laporanService tidak null
    // F.S. : MenuController terbentuk dengan dependensi hasil injeksi
    public MenuController(
            MenuUtamaView view,
            MemberController memberController,
            KelasController kelasController,
            QueueController queueController,
            LaporanService laporanService) {
        if (view == null) {
            throw new IllegalArgumentException("MenuUtamaView tidak boleh null");
        }
        if (memberController == null) {
            throw new IllegalArgumentException("MemberController tidak boleh null");
        }
        if (kelasController == null) {
            throw new IllegalArgumentException("KelasController tidak boleh null");
        }
        if (queueController == null) {
            throw new IllegalArgumentException("QueueController tidak boleh null");
        }
        if (laporanService == null) {
            throw new IllegalArgumentException("LaporanService tidak boleh null");
        }
        this.view = view;
        this.memberController = memberController;
        this.kelasController = kelasController;
        this.queueController = queueController;
        this.laporanService = laporanService;
    }

    // I.S. : view dan controller/service terdefinisi
    // F.S. : menu utama berjalan hingga pengguna memilih 0
    public void jalankan() {
        view.tampilkanBannerSelamatDatang();
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenuUtama();
            int pilihan = view.bacaPilihanMenu();
            berjalan = prosesPilihanUtama(pilihan);
        }
    }

    // I.S. : pilihan terdefinisi
    // F.S. : menavigasi ke sub-menu sesuai pilihan; mengembalikan false jika pilihan 0
    public boolean prosesPilihanUtama(int pilihan) {
        switch (pilihan) {
            case 1:
                memberController.jalankan();
                break;
            case 2:
                kelasController.jalankan();
                break;
            case 3:
                queueController.jalankan();
                break;
            case 4:
                jalankanMenuLaporan();
                break;
            case 0:
                view.tampilkanPesan("Terima kasih telah menggunakan sistem Pusat Pelatihan GYM Ngawi.");
                return false;
            default:
                view.tampilkanError("Pilihan menu utama tidak dikenal.");
                break;
        }
        return true;
    }

    // I.S. : view dan laporanService terdefinisi
    // F.S. : sub-menu laporan berjalan hingga pengguna memilih 0
    public void jalankanMenuLaporan() {
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenuLaporan();
            int pilihan = view.bacaPilihanMenu();
            berjalan = prosesPilihanLaporan(pilihan);
        }
    }

    // I.S. : pilihan terdefinisi
    // F.S. : menampilkan laporan sesuai pilihan; mengembalikan false jika pilihan 0
    public boolean prosesPilihanLaporan(int pilihan) {
        switch (pilihan) {
            case 1:
                view.tampilkanLaporan("RINGKASAN GYM, OKUPANSI KELAS & ANTREAN",
                        laporanService.generateLaporanRingkasDanOkupansi());
                break;
            case 2:
                view.tampilkanLaporan("LAPORAN INSTRUKTUR & PESERTA TERBANYAK",
                        laporanService.generateLaporanInstruktur());
                break;
            case 0:
                return false;
            default:
                view.tampilkanError("Pilihan menu laporan tidak dikenal.");
                break;
        }
        return true;
    }
}
