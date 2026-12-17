package controller;

import java.util.Objects;
import java.util.Scanner;
import repository.KelasRepository;
import repository.MemberRepository;
import service.KelasService;
import service.LaporanService;
import service.MemberService;
import service.QueueService;
import util.InputHelper;
import view.KelasView;
import view.MemberView;
import view.MenuUtamaView;
import view.QueueView;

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

    public MenuController() {
        Scanner scanner = new Scanner(System.in);
        InputHelper inputHelper = new InputHelper(scanner);

        MemberRepository memberRepository = new MemberRepository();
        MemberService memberService = new MemberService(memberRepository);
        KelasRepository kelasRepository = new KelasRepository();
        KelasService kelasService = new KelasService(kelasRepository, false);

        kelasService.setMemberRepository(memberRepository);
        memberService.setKelasService(kelasService);
        QueueService queueService = new QueueService(kelasService);
        kelasService.inisialisasiDataAwal();

        this.laporanService = new LaporanService(kelasService, memberRepository, queueService);
        this.memberController = new MemberController(memberRepository, memberService, new MemberView(scanner));
        this.kelasController = new KelasController(kelasService, new KelasView(scanner));
        this.queueController = new QueueController(queueService, new QueueView(inputHelper));
        this.view = new MenuUtamaView(inputHelper);
    }

    public MenuController(
            MenuUtamaView view,
            MemberController memberController,
            KelasController kelasController,
            QueueController queueController,
            LaporanService laporanService) {
        this.view = Objects.requireNonNull(view, "MenuUtamaView tidak boleh null");
        this.memberController = Objects.requireNonNull(memberController, "MemberController tidak boleh null");
        this.kelasController = Objects.requireNonNull(kelasController, "KelasController tidak boleh null");
        this.queueController = Objects.requireNonNull(queueController, "QueueController tidak boleh null");
        this.laporanService = Objects.requireNonNull(laporanService, "LaporanService tidak boleh null");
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
