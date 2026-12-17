import controller.KelasController;
import controller.MemberController;
import controller.MenuController;
import controller.QueueController;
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
 * Titik masuk utama aplikasi konsol Pusat Pelatihan GYM Ngawi.
 */
public class Main {

    // I.S. : aplikasi siap dijalankan pada konsol standar
    // F.S. : seluruh modul terintegrasi melalui dependency injection dan menu utama berjalan hingga selesai
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputHelper inputHelper = new InputHelper(scanner);

        // Inisialisasi repository & service (BST Member + MLL Kelas + Priority Queue Antrean)
        MemberRepository memberRepository = new MemberRepository();
        MemberService memberService = new MemberService(memberRepository);

        KelasRepository kelasRepository = new KelasRepository();
        KelasService kelasService = new KelasService(kelasRepository, false);

        // Hubungkan sinkronisasi BST <-> MLL dan antrean otomatis
        kelasService.setMemberRepository(memberRepository);
        memberService.setKelasService(kelasService);
        QueueService queueService = new QueueService(kelasService);

        // Isi data awal kelas & member ke MLL dan BST sekaligus
        kelasService.inisialisasiDataAwal();

        LaporanService laporanService = new LaporanService(kelasService, memberRepository, queueService);

        // Inisialisasi view & controller dengan Scanner bersama
        MemberController memberController = new MemberController(
                memberRepository, memberService, new MemberView(scanner));
        KelasController kelasController = new KelasController(
                kelasService, new KelasView(scanner));
        QueueController queueController = new QueueController(
                queueService, new QueueView(inputHelper));
        MenuUtamaView menuUtamaView = new MenuUtamaView(inputHelper);

        MenuController menuController = new MenuController(
                menuUtamaView, memberController, kelasController, queueController, laporanService);
        menuController.jalankan();
    }
}
