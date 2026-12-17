package view;

import java.util.Scanner;
import model.adt.bst.NodeBST;
import model.entity.Kelas;
import model.entity.Member;

public class MemberView {

    private Scanner scanner;

    // I.S. : -
    // F.S. : MemberView terbentuk dengan Scanner membaca dari System.in
    public MemberView() {
        scanner = new Scanner(System.in);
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
    // F.S. : menu manajemen member tercetak
    public void tampilkanMenu() {
        System.out.println("\n==================================================");
        System.out.println("   PUSAT PELATIHAN GYM NGAWI - MANAJEMEN MEMBER");
        System.out.println("==================================================");
        System.out.println("1.  Daftarkan Member Baru");
        System.out.println("2.  Cari Member");
        System.out.println("3.  Nonaktifkan Member");
        System.out.println("4.  Hapus Member dari BST");
        System.out.println("5.  Tampilkan Member (In-Order)");
        System.out.println("6.  Tampilkan Member (Pre-Order)");
        System.out.println("7.  Tampilkan Member (Post-Order)");
        System.out.println("8.  Tampilkan Member Minimum & Maksimum");
        System.out.println("9.  Tampilkan Tinggi Pohon & Jumlah Node");
        System.out.println("10. Tampilkan Struktur Pohon BST");
        System.out.println("0.  Keluar");
        System.out.println("==================================================");
    }

    // I.S. : prompt terdefinisi
    // F.S. : prompt tercetak dan mengembalikan teks yang diketik pengguna
    public String bacaString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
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
            String status = "NONAKTIF";
            if (member.isAktif()) {
                status = "AKTIF";
            }
            System.out.println("Nomor Member : " + member.getId());
            System.out.println("Nama         : " + member.getNama());
            System.out.println("Paket        : " + member.getJenisPaket());
            System.out.println("Status       : " + status);
            System.out.println("Jumlah Kelas : " + member.getKelasTerdaftar().size());
            for (Kelas k : member.getKelasTerdaftar()) {
                System.out.println("  - [" + k.getId() + "] " + k.getNama());
            }
        }
    }

    // I.S. : min dan max boleh null
    // F.S. : member minimum dan maksimum tercetak
    public void tampilkanMinMax(Member min, Member max) {
        tampilkanJudul("Member Minimum & Maksimum");
        if (min == null || max == null) {
            System.out.println("(BST kosong)");
        } else {
            System.out.println("Minimum  : [" + min.getId() + "] " + min.getNama());
            System.out.println("Maksimum : [" + max.getId() + "] " + max.getNama());
        }
    }

    // I.S. : parameter terdefinisi
    // F.S. : tinggi pohon, jumlah node, dan jumlah member aktif tercetak
    public void tampilkanStatistik(int tinggi, int jumlahNode, int jumlahAktif) {
        tampilkanJudul("Statistik BST");
        System.out.println("Tinggi Pohon   : " + tinggi);
        System.out.println("Jumlah Node    : " + jumlahNode);
        System.out.println("Member Aktif   : " + jumlahAktif);
        System.out.println("Member Nonaktif: " + (jumlahNode - jumlahAktif));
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
