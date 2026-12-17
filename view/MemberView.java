package view;

import java.util.Scanner;
import model.adt.bst.NodeBST;
import model.entity.Kelas;
import model.entity.Member;

public class MemberView {

    private final Scanner scanner;

    // I.S. : -
    // F.S. : MemberView terbentuk dengan Scanner membaca dari System.in
    public MemberView() {
        this.scanner = new Scanner(System.in);
    }

    // I.S. : scanner boleh terdefinisi atau null
    // F.S. : MemberView terbentuk memakai scanner yang diberikan (atau System.in jika null)
    public MemberView(Scanner scanner) {
        if (scanner == null) {
            this.scanner = new Scanner(System.in);
        } else {
            this.scanner = scanner;
        }
    }

    // I.S. : -
    // F.S. : menu manajemen member yang ringkas tercetak
    public void tampilkanMenu() {
        System.out.println("\n==================================================");
        System.out.println("   PUSAT PELATIHAN GYM NGAWI - MANAJEMEN MEMBER");
        System.out.println("==================================================");
        System.out.println("1. Daftarkan Member Baru");
        System.out.println("2. Cari Member");
        System.out.println("3. Tampilkan Member (Terurut)");
        System.out.println("4. Nonaktifkan / Hapus Member");
        System.out.println("5. Tampilkan Struktur Pohon BST");
        System.out.println("0. Kembali ke Menu Utama");
        System.out.println("==================================================");
    }

    // I.S. : prompt terdefinisi
    // F.S. : prompt tercetak dan mengembalikan teks yang diketik pengguna
    public String bacaString(String prompt) {
        System.out.print(prompt);
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }
        return "";
    }

    // I.S. : prompt terdefinisi
    // F.S. : mengulang sampai pengguna mengetik angka, lalu mengembalikan angka tersebut
    public int bacaInt(String prompt) {
        int hasil = 0;
        boolean valid = false;
        while (!valid) {
            String input = bacaString(prompt);
            try {
                hasil = Integer.parseInt(input);
                valid = true;
            } catch (NumberFormatException e) {
                tampilkanError("Input harus berupa angka.");
            }
        }
        return hasil;
    }

    // I.S. : prompt terdefinisi
    // F.S. : mengembalikan true jika pengguna menjawab y / ya
    public boolean bacaKonfirmasi(String prompt) {
        String jawab = bacaString(prompt + " (y/n): ");
        return jawab.equalsIgnoreCase("y") || jawab.equalsIgnoreCase("ya");
    }

    // I.S. : judul terdefinisi
    // F.S. : judul bagian tercetak
    public void tampilkanJudul(String judul) {
        System.out.println("\n--- " + judul + " ---");
    }

    // I.S. : member boleh null
    // F.S. : detail member (atau pesan tidak ditemukan) tercetak
    public void tampilkanDetailMember(Member member) {
        tampilkanJudul("Detail Member");
        if (member == null) {
            System.out.println("(Member tidak ditemukan)");
        } else {
            String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
            Kelas[] kelasDiikuti = member.getKelasTerdaftar();
            System.out.println("Nomor Member : " + member.getId());
            System.out.println("Nama         : " + member.getNama());
            System.out.println("Paket        : " + member.getJenisPaket());
            System.out.println("Status       : " + status);
            System.out.println("Masa Aktif   : " + member.getMasaAktifHari() + " hari");
            System.out.println("Jumlah Kelas : " + kelasDiikuti.length);
            for (int i = 0; i < kelasDiikuti.length; i++) {
                Kelas k = kelasDiikuti[i];
                System.out.println("  - [" + k.getId() + "] " + k.getNama());
            }
        }
    }

    // I.S. : total dan aktif terdefinisi
    // F.S. : ringkasan jumlah member tercetak
    public void tampilkanRingkasanSingkat(int total, int aktif) {
        System.out.printf("Total Member: %d (Aktif: %d, Nonaktif: %d)%n",
                total, aktif, total - aktif);
    }

    // I.S. : node adalah akar subtree (boleh null), level >= 0
    // F.S. : pohon tercetak miring (kanan di atas, kiri di bawah), 1 level = 6 spasi
    public void tampilkanPohon(NodeBST node, int level) {
        if (node != null) {
            tampilkanPohon(node.getRight(), level + 1);
            for (int i = 0; i < level; i++) {
                System.out.print("      ");
            }
            System.out.println(node.getKey());
            tampilkanPohon(node.getLeft(), level + 1);
        }
    }

    // I.S. : pesan terdefinisi
    // F.S. : pesan informasi tercetak
    public void tampilkanPesan(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    // I.S. : pesan terdefinisi
    // F.S. : pesan error tercetak
    public void tampilkanError(String pesan) {
        System.out.println("[ERROR] " + pesan);
    }
}
