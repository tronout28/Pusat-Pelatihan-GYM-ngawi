package util;

import java.util.Scanner;

/**
 * Helper terpusat untuk pembacaan input konsol yang aman dan pemformatan tampilan CLI yang rapi.
 */
public class InputHelper {

    public static final int LEBAR_GARIS = 60;

    private final Scanner scanner;

    public InputHelper() {
        this(new Scanner(System.in));
    }

    public InputHelper(Scanner scanner) {
        this.scanner = scanner != null ? scanner : new Scanner(System.in);
    }

    public Scanner getScanner() {
        return scanner;
    }

    public String bacaString(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "";
        }
        return scanner.nextLine().trim();
    }

    public String bacaStringWajib(String prompt) {
        while (true) {
            String input = bacaString(prompt);
            if (!input.isEmpty()) {
                return input;
            }
            cetakError("Input tidak boleh kosong.");
        }
    }

    public int bacaInt(String prompt) {
        while (true) {
            String input = bacaString(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                cetakError("Input harus berupa angka bulat.");
            }
        }
    }

    public int bacaIntRentang(String prompt, int min, int max) {
        while (true) {
            int nilai = bacaInt(prompt);
            if (nilai >= min && nilai <= max) {
                return nilai;
            }
            cetakError("Pilihan harus antara " + min + " sampai " + max + ".");
        }
    }

    public boolean bacaKonfirmasi(String prompt) {
        while (true) {
            String jawab = bacaString(prompt + " (y/n): ");
            if (jawab.equalsIgnoreCase("y") || jawab.equalsIgnoreCase("ya")) {
                return true;
            }
            if (jawab.equalsIgnoreCase("n") || jawab.equalsIgnoreCase("tidak")) {
                return false;
            }
            cetakError("Masukkan 'y' atau 'n'.");
        }
    }

    public void jedaEnter() {
        System.out.print("\nTekan [Enter] untuk melanjutkan...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    public static void cetakGaris() {
        cetakGaris(LEBAR_GARIS, '=');
    }

    public static void cetakGarisTipis() {
        cetakGaris(LEBAR_GARIS, '-');
    }

    public static void cetakGaris(int panjang, char karakter) {
        StringBuilder sb = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        System.out.println(sb.toString());
    }

    public static void cetakHeader(String judul) {
        System.out.println();
        cetakGaris();
        System.out.println("  " + judul);
        cetakGaris();
    }

    public static void cetakSubHeader(String judul) {
        System.out.println();
        System.out.println("--- " + judul + " ---");
    }

    public static void cetakInfo(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    public static void cetakSukses(String pesan) {
        System.out.println("[SUKSES] " + pesan);
    }

    public static void cetakError(String pesan) {
        System.out.println("[ERROR] " + pesan);
    }
}
