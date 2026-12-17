package util;

import java.util.Scanner;

/**
 * Helper terpusat untuk pembacaan input konsol yang aman dan pemformatan tampilan CLI yang rapi.
 */
public class InputHelper {

    public static final int LEBAR_GARIS = 60;

    private final Scanner scanner;

    // I.S. : -
    // F.S. : InputHelper terbentuk dengan Scanner dari System.in
    public InputHelper() {
        this(new Scanner(System.in));
    }

    // I.S. : scanner boleh null
    // F.S. : InputHelper terbentuk dengan scanner yang diberikan (atau System.in jika null)
    public InputHelper(Scanner scanner) {
        this.scanner = scanner != null ? scanner : new Scanner(System.in);
    }

    // I.S. : InputHelper terdefinisi
    // F.S. : mengembalikan objek Scanner
    public Scanner getScanner() {
        return scanner;
    }

    // I.S. : prompt terdefinisi
    // F.S. : prompt tercetak dan mengembalikan teks input ter-trim
    public String bacaString(String prompt) {
        System.out.print(prompt);
        String hasil = "";
        if (scanner.hasNextLine()) {
            hasil = scanner.nextLine().trim();
        }
        return hasil;
    }

    // I.S. : prompt terdefinisi
    // F.S. : mengulang sampai input tidak kosong, lalu mengembalikan teksnya
    public String bacaStringWajib(String prompt) {
        String hasil = "";
        boolean valid = false;
        while (!valid) {
            hasil = bacaString(prompt);
            if (!hasil.isEmpty()) {
                valid = true;
            } else {
                cetakError("Input tidak boleh kosong.");
            }
        }
        return hasil;
    }

    // I.S. : prompt terdefinisi
    // F.S. : mengulang sampai pengguna mengetik angka bulat, lalu mengembalikan nilainya
    public int bacaInt(String prompt) {
        int hasil = 0;
        boolean valid = false;
        while (!valid) {
            String input = bacaString(prompt);
            try {
                hasil = Integer.parseInt(input);
                valid = true;
            } catch (NumberFormatException e) {
                cetakError("Input harus berupa angka bulat.");
            }
        }
        return hasil;
    }

    // I.S. : prompt, min, dan max terdefinisi (min <= max)
    // F.S. : mengembalikan angka bulat dalam rentang [min, max]
    public int bacaIntRentang(String prompt, int min, int max) {
        int nilai = 0;
        boolean valid = false;
        while (!valid) {
            nilai = bacaInt(prompt);
            if (nilai >= min && nilai <= max) {
                valid = true;
            } else {
                cetakError("Pilihan harus antara " + min + " sampai " + max + ".");
            }
        }
        return nilai;
    }

    // I.S. : prompt terdefinisi
    // F.S. : mengembalikan true jika pengguna menjawab y/ya, false jika n/tidak
    public boolean bacaKonfirmasi(String prompt) {
        boolean hasil = false;
        boolean valid = false;
        while (!valid) {
            String jawab = bacaString(prompt + " (y/n): ");
            if (jawab.equalsIgnoreCase("y") || jawab.equalsIgnoreCase("ya")) {
                hasil = true;
                valid = true;
            } else if (jawab.equalsIgnoreCase("n") || jawab.equalsIgnoreCase("tidak")) {
                hasil = false;
                valid = true;
            } else {
                cetakError("Masukkan 'y' atau 'n'.");
            }
        }
        return hasil;
    }

    // I.S. : -
    // F.S. : menunggu pengguna menekan Enter
    public void jedaEnter() {
        System.out.print("\nTekan [Enter] untuk melanjutkan...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    // I.S. : -
    // F.S. : mencetak garis pemisah tebal sepanjang LEBAR_GARIS
    public static void cetakGaris() {
        cetakGaris(LEBAR_GARIS, '=');
    }

    // I.S. : -
    // F.S. : mencetak garis pemisah tipis sepanjang LEBAR_GARIS
    public static void cetakGarisTipis() {
        cetakGaris(LEBAR_GARIS, '-');
    }

    // I.S. : panjang >= 0 dan karakter terdefinisi
    // F.S. : mencetak baris berisi karakter sebanyak panjang
    public static void cetakGaris(int panjang, char karakter) {
        StringBuilder sb = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            sb.append(karakter);
        }
        System.out.println(sb.toString());
    }

    // I.S. : judul terdefinisi
    // F.S. : mencetak judul diapit dua garis tebal
    public static void cetakHeader(String judul) {
        System.out.println();
        cetakGaris();
        System.out.println("  " + judul);
        cetakGaris();
    }

    // I.S. : judul terdefinisi
    // F.S. : mencetak sub-judul dengan format "--- judul ---"
    public static void cetakSubHeader(String judul) {
        System.out.println();
        System.out.println("--- " + judul + " ---");
    }

    // I.S. : pesan terdefinisi
    // F.S. : mencetak pesan berawalan [INFO]
    public static void cetakInfo(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    // I.S. : pesan terdefinisi
    // F.S. : mencetak pesan berawalan [SUKSES]
    public static void cetakSukses(String pesan) {
        System.out.println("[SUKSES] " + pesan);
    }

    // I.S. : pesan terdefinisi
    // F.S. : mencetak pesan berawalan [ERROR]
    public static void cetakError(String pesan) {
        System.out.println("[ERROR] " + pesan);
    }
}
