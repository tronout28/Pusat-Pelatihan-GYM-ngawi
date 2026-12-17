package view;

import java.util.Scanner;
import util.InputHelper;

/**
 * View CLI untuk Menu Utama dan Menu Laporan Pusat Pelatihan GYM Ngawi.
 */
public class MenuUtamaView {

    private final InputHelper inputHelper;

    public MenuUtamaView() {
        this(new InputHelper());
    }

    public MenuUtamaView(Scanner scanner) {
        this(new InputHelper(scanner));
    }

    public MenuUtamaView(InputHelper inputHelper) {
        this.inputHelper = inputHelper != null ? inputHelper : new InputHelper();
    }

    public InputHelper getInputHelper() {
        return inputHelper;
    }

    public void tampilkanBannerSelamatDatang() {
        InputHelper.cetakGaris();
        System.out.println("   SELAMAT DATANG DI PUSAT PELATIHAN GYM NGAWI");
        System.out.println("   Sistem Manajemen Member, Kelas, Antrean & Laporan");
        InputHelper.cetakGaris();
    }

    public void tampilkanMenuUtama() {
        InputHelper.cetakHeader("MENU UTAMA - PUSAT PELATIHAN GYM NGAWI");
        System.out.println("1. Manajemen Member (BST)");
        System.out.println("2. Manajemen Kelas, Jadwal & Relasi (MLL)");
        System.out.println("3. Manajemen Antrean Tunggu Prioritas (Queue)");
        System.out.println("4. Laporan & Instruktur Peserta Terbanyak");
        System.out.println("0. Keluar Program");
        InputHelper.cetakGaris();
    }

    public void tampilkanMenuLaporan() {
        InputHelper.cetakHeader("LAPORAN OPERASIONAL GYM");
        System.out.println("1. Laporan Ringkas Keseluruhan Gym");
        System.out.println("2. Instruktur dengan Peserta Terbanyak & Peringkat");
        System.out.println("3. Laporan Okupansi Kelas & Status Antrean");
        System.out.println("0. Kembali ke Menu Utama");
        InputHelper.cetakGaris();
    }

    public int bacaPilihanMenu() {
        return inputHelper.bacaInt("Pilih menu: ");
    }

    public void tampilkanLaporan(String judul, String isiLaporan) {
        InputHelper.cetakHeader(judul);
        System.out.print(isiLaporan);
        InputHelper.cetakGarisTipis();
    }

    public void jeda() {
        inputHelper.jedaEnter();
    }

    public void tampilkanPesan(String pesan) {
        InputHelper.cetakInfo(pesan);
    }

    public void tampilkanError(String pesan) {
        InputHelper.cetakError(pesan);
    }
}
