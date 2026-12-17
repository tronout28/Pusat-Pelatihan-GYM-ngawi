package view;

import java.util.Scanner;
import util.InputHelper;

/**
 * View CLI untuk Menu Utama dan Menu Laporan Pusat Pelatihan GYM Ngawi.
 */
public class MenuUtamaView {

    private final InputHelper inputHelper;

    // I.S. : -
    // F.S. : MenuUtamaView terbentuk dengan InputHelper default
    public MenuUtamaView() {
        this(new InputHelper());
    }

    // I.S. : scanner boleh null
    // F.S. : MenuUtamaView terbentuk dengan InputHelper berbasis scanner
    public MenuUtamaView(Scanner scanner) {
        this(new InputHelper(scanner));
    }

    // I.S. : inputHelper boleh null
    // F.S. : MenuUtamaView terbentuk dengan inputHelper yang diberikan (atau default jika null)
    public MenuUtamaView(InputHelper inputHelper) {
        this.inputHelper = inputHelper != null ? inputHelper : new InputHelper();
    }

    // I.S. : view terdefinisi
    // F.S. : mengembalikan objek InputHelper
    public InputHelper getInputHelper() {
        return inputHelper;
    }

    // I.S. : -
    // F.S. : banner selamat datang tercetak ke konsol
    public void tampilkanBannerSelamatDatang() {
        InputHelper.cetakGaris();
        System.out.println("   SELAMAT DATANG DI PUSAT PELATIHAN GYM NGAWI");
        System.out.println("   Sistem Manajemen Member, Kelas, Antrean & Laporan");
        InputHelper.cetakGaris();
    }

    // I.S. : -
    // F.S. : pilihan menu utama tercetak ke konsol
    public void tampilkanMenuUtama() {
        InputHelper.cetakHeader("MENU UTAMA - PUSAT PELATIHAN GYM NGAWI");
        System.out.println("1. Manajemen Member (BST)");
        System.out.println("2. Manajemen Kelas, Jadwal & Relasi (MLL)");
        System.out.println("3. Manajemen Antrean Tunggu (Queue)");
        System.out.println("4. Laporan Operasional & Instruktur");
        System.out.println("0. Keluar Program");
        InputHelper.cetakGaris();
    }

    // I.S. : -
    // F.S. : pilihan sub-menu laporan tercetak ke konsol
    public void tampilkanMenuLaporan() {
        InputHelper.cetakHeader("LAPORAN OPERASIONAL GYM");
        System.out.println("1. Ringkasan Gym, Okupansi Kelas & Antrean");
        System.out.println("2. Instruktur dengan Peserta Terbanyak & Peringkat");
        System.out.println("0. Kembali ke Menu Utama");
        InputHelper.cetakGaris();
    }

    // I.S. : inputHelper terdefinisi
    // F.S. : membaca dan mengembalikan nomor pilihan menu dari pengguna
    public int bacaPilihanMenu() {
        return inputHelper.bacaInt("Pilih menu: ");
    }

    // I.S. : judul dan isiLaporan terdefinisi
    // F.S. : laporan tercetak rapi dengan header dan garis pemisah
    public void tampilkanLaporan(String judul, String isiLaporan) {
        InputHelper.cetakHeader(judul);
        System.out.print(isiLaporan);
        InputHelper.cetakGarisTipis();
    }

    // I.S. : pesan terdefinisi
    // F.S. : pesan informasi tercetak ke konsol
    public void tampilkanPesan(String pesan) {
        InputHelper.cetakInfo(pesan);
    }

    // I.S. : pesan terdefinisi
    // F.S. : pesan error tercetak ke konsol
    public void tampilkanError(String pesan) {
        InputHelper.cetakError(pesan);
    }
}
