package view;

import java.util.Scanner;
import model.entity.Kelas;
import model.entity.Member;
import service.KelasService;
import service.KelasService.InfoJadwal;
import service.KelasService.JadwalHarian;

/**
 * View CLI untuk modul Manajemen Kelas Gym, Relasi MLL, dan Jadwal Member.
 */
public class KelasView {

    /**
     * DTO sederhana untuk menampung input pembuatan kelas baru dari UI.
     */
    public static class InputKelas {
        public final String id;
        public final String nama;
        public final String hari;
        public final String jam;
        public final String instruktur;
        public final int kapasitas;

        // I.S. : seluruh atribut input kelas terdefinisi
        // F.S. : objek InputKelas terbentuk
        public InputKelas(String id, String nama, String hari, String jam, String instruktur, int kapasitas) {
            this.id = id;
            this.nama = nama;
            this.hari = hari;
            this.jam = jam;
            this.instruktur = instruktur;
            this.kapasitas = kapasitas;
        }
    }

    /**
     * DTO sederhana untuk menampung input pembuatan member baru dari UI.
     */
    public static class InputMember {
        public final String id;
        public final String nama;
        public final String paket;

        // I.S. : id, nama, paket terdefinisi
        // F.S. : objek InputMember terbentuk
        public InputMember(String id, String nama, String paket) {
            this.id = id;
            this.nama = nama;
            this.paket = paket;
        }
    }

    private final Scanner scanner;

    // I.S. : -
    // F.S. : KelasView terbentuk dengan Scanner System.in
    public KelasView() {
        this(new Scanner(System.in));
    }

    // I.S. : scanner boleh null
    // F.S. : KelasView terbentuk menggunakan scanner yang diberikan (atau System.in jika null)
    public KelasView(Scanner scanner) {
        this.scanner = scanner != null ? scanner : new Scanner(System.in);
    }

    // I.S. : -
    // F.S. : menu manajemen kelas tercetak ke konsol
    public void tampilkanMenu() {
        System.out.println("\n==================================================");
        System.out.println("   PUSAT PELATIHAN GYM NGAWI - MANAJEMEN KELAS");
        System.out.println("==================================================");
        System.out.println("1. Tambah Kelas");
        System.out.println("2. Lihat Daftar Kelas (Semua / per Hari)");
        System.out.println("3. Cari Kelas & Lihat Peserta");
        System.out.println("4. Hapus Kelas");
        System.out.println("5. Tambah Member");
        System.out.println("6. Lihat Daftar Member (Status & Kelas)");
        System.out.println("7. Hapus Member");
        System.out.println("8. Daftarkan Member ke Kelas");
        System.out.println("9. Batalkan Pendaftaran Member");
        System.out.println("0. Kembali ke Menu Utama");
        System.out.println("==================================================");
    }

    // I.S. : scanner terdefinisi
    // F.S. : membaca dan mengembalikan nomor pilihan menu
    public int bacaPilihanMenu() {
        return bacaInt("Pilih menu: ");
    }

    // I.S. : prompt terdefinisi
    // F.S. : prompt tercetak dan mengembalikan teks input ter-trim
    public String bacaString(String prompt) {
        System.out.print(prompt);
        if (scanner.hasNextLine()) {
            return scanner.nextLine().trim();
        }
        return "";
    }

    // I.S. : prompt terdefinisi
    // F.S. : mengulang sampai input berupa angka bulat lalu mengembalikannya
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

    // I.S. : scanner terdefinisi
    // F.S. : membaca seluruh input data kelas baru dan mengembalikan InputKelas
    public InputKelas inputDataKelas() {
        System.out.println("\n--- Input Data Kelas Baru ---");
        String id = bacaString("ID Kelas (mis. KLS09)      : ");
        String nama = bacaString("Nama Kelas                 : ");
        String hari = bacaString("Hari (Senin..Minggu)       : ");
        String jam = bacaString("Jam (mis. 09:00 - 10:00)   : ");
        String instruktur = bacaString("Nama Instruktur            : ");
        int kapasitas = bacaInt("Kapasitas Maksimal         : ");
        return new InputKelas(id, nama, hari, jam, instruktur, kapasitas);
    }

    // I.S. : scanner terdefinisi
    // F.S. : membaca seluruh input data member baru dan mengembalikan InputMember
    public InputMember inputDataMember() {
        System.out.println("\n--- Input Data Member Baru ---");
        String id = bacaString("ID Member (mis. MBR04)     : ");
        String nama = bacaString("Nama Member                : ");
        String paket = bacaString("Paket (Reguler/VIP/Premium): ");
        return new InputMember(id, nama, paket);
    }

    // I.S. : daftarKelas boleh null, service terdefinisi
    // F.S. : daftar seluruh kelas beserta jumlah peserta tercetak ke konsol
    public void tampilkanDaftarKelas(InfoJadwal[] daftarKelas, KelasService service) {
        System.out.println("\n--- Daftar Kelas Gym ---");
        if (daftarKelas == null || daftarKelas.length == 0) {
            System.out.println("(Belum ada data kelas)");
            return;
        }
        for (int i = 0; i < daftarKelas.length; i++) {
            InfoJadwal info = daftarKelas[i];
            Kelas kelas = info.getKelas();
            int peserta = service.hitungPesertaKelas(kelas.getId());
            System.out.printf("%d. [%s] %-22s | %-7s | %-13s | %-14s | Peserta: %d/%d%n",
                    i + 1,
                    kelas.getId(),
                    kelas.getNama(),
                    info.getHari(),
                    info.getJam(),
                    info.getInstruktur(),
                    peserta,
                    kelas.getKapasitas());
        }
    }

    // I.S. : info dan peserta terdefinisi
    // F.S. : detail kelas beserta daftar pesertanya tercetak ke konsol
    public void tampilkanDetailKelas(InfoJadwal info, Member[] peserta) {
        System.out.println("\n--- Detail Kelas ---");
        System.out.println(info);
        int jumlah = peserta != null ? peserta.length : 0;
        System.out.println("Daftar Peserta (" + jumlah + "):");
        if (jumlah == 0) {
            System.out.println("  (Belum ada member terdaftar di kelas ini)");
        } else {
            for (int i = 0; i < peserta.length; i++) {
                Member m = peserta[i];
                System.out.printf("  %d. [%s] %s (Paket: %s)%n",
                        i + 1, m.getId(), m.getNama(), m.getJenisPaket());
            }
        }
    }

    // I.S. : daftarMember dan service terdefinisi
    // F.S. : daftar seluruh member beserta status, masa aktif, kuota, dan kelas yang diikuti tercetak
    public void tampilkanDaftarMember(Member[] daftarMember, KelasService service) {
        System.out.println("\n--- Daftar Member, Status & Kelas Diikuti ---");
        if (daftarMember == null || daftarMember.length == 0) {
            System.out.println("(Belum ada data member)");
            return;
        }
        for (int i = 0; i < daftarMember.length; i++) {
            Member member = daftarMember[i];
            int jmlKelas = service.hitungKelasMember(member.getId());
            int batas = member.getKebijakanPaket().getBatasKelas();
            String infoKuota = formatKuotaKelas(jmlKelas, batas);
            String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
            System.out.printf("%d. [%s] %s | Paket: %s | Status: %s (%d hari) | Kelas: %s%n",
                    i + 1, member.getId(), member.getNama(), member.getJenisPaket(),
                    status, member.getMasaAktifHari(), infoKuota);
            Kelas[] kelasDiikuti = service.getRepository().getKelasDariMember(member.getId());
            if (kelasDiikuti.length == 0) {
                System.out.println("   - Belum terdaftar di kelas manapun");
            } else {
                for (int j = 0; j < kelasDiikuti.length; j++) {
                    Kelas k = kelasDiikuti[j];
                    InfoJadwal info = service.getInfoJadwal(k.getId());
                    System.out.printf("   - [%s] %s (%s, %s)%n",
                            k.getId(), k.getNama(), info.getHari(), info.getJam());
                }
            }
        }
    }

    // I.S. : member, hari, dan jadwal terdefinisi
    // F.S. : status member dan jadwal kelas member pada hari tersebut tercetak
    public void tampilkanJadwalPerHari(Member member, String hari, InfoJadwal[] jadwal) {
        System.out.println("\n--- Status & Jadwal Kelas Member ---");
        String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
        System.out.printf("Member : [%s] %s (Paket: %s | Status: %s, %d hari)%n",
                member.getId(), member.getNama(), member.getJenisPaket(),
                status, member.getMasaAktifHari());
        System.out.println("Hari   : " + hari);
        if (jadwal == null || jadwal.length == 0) {
            System.out.println("Tidak ada jadwal kelas pada hari " + hari + ".");
            return;
        }
        for (int i = 0; i < jadwal.length; i++) {
            InfoJadwal info = jadwal[i];
            Kelas kelas = info.getKelas();
            System.out.printf("%d. [%s] %s | Jam: %s | Instruktur: %s%n",
                    i + 1, kelas.getId(), kelas.getNama(), info.getJam(), info.getInstruktur());
        }
    }

    // I.S. : member dan jadwalMingguan terdefinisi
    // F.S. : status member dan seluruh daftar kelas per hari dalam seminggu tercetak
    public void tampilkanJadwalMingguan(Member member, JadwalHarian[] jadwalMingguan) {
        System.out.println("\n--- Status & Daftar Kelas Member ---");
        String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
        int jmlKelas = member.getJumlahKelasTerdaftar();
        int batas = member.getKebijakanPaket().getBatasKelas();
        System.out.printf("Member : [%s] %s (Paket: %s | Status: %s, %d hari | Kelas: %s)%n",
                member.getId(), member.getNama(), member.getJenisPaket(),
                status, member.getMasaAktifHari(), formatKuotaKelas(jmlKelas, batas));
        for (int i = 0; i < jadwalMingguan.length; i++) {
            JadwalHarian harian = jadwalMingguan[i];
            System.out.println("[" + harian.getHari() + "]");
            InfoJadwal[] kelasHari = harian.getDaftarKelas();
            if (kelasHari.length == 0) {
                System.out.println("  - Tidak ada kelas");
            } else {
                for (int j = 0; j < kelasHari.length; j++) {
                    InfoJadwal info = kelasHari[j];
                    Kelas k = info.getKelas();
                    System.out.printf("  - %s | [%s] %s (%s)%n",
                            info.getJam(), k.getId(), k.getNama(), info.getInstruktur());
                }
            }
        }
    }

    // I.S. : jumlahSaatIni >= 0 dan batas terdefinisi
    // F.S. : mengembalikan teks format kuota kelas (mis. "1/2" atau "2 (Tanpa Batas)")
    private static String formatKuotaKelas(int jumlahSaatIni, int batas) {
        String hasil;
        if (batas >= Integer.MAX_VALUE) {
            hasil = jumlahSaatIni + " (Tanpa Batas)";
        } else {
            hasil = jumlahSaatIni + "/" + batas;
        }
        return hasil;
    }

    // I.S. : hari, daftarKelas, dan service terdefinisi
    // F.S. : daftar kelas pada hari tersebut beserta sisa slot tercetak ke konsol
    public void tampilkanKelasPerHari(String hari, InfoJadwal[] daftarKelas, KelasService service) {
        System.out.println("\n--- Kelas Tersedia Hari " + hari + " ---");
        if (daftarKelas == null || daftarKelas.length == 0) {
            System.out.println("Tidak ada kelas yang dijadwalkan pada hari " + hari + ".");
            return;
        }
        for (int i = 0; i < daftarKelas.length; i++) {
            InfoJadwal info = daftarKelas[i];
            Kelas k = info.getKelas();
            int peserta = service.hitungPesertaKelas(k.getId());
            System.out.printf("%d. %s | [%s] %s | Instruktur: %s | Slot: %d/%d%n",
                    i + 1, info.getJam(), k.getId(), k.getNama(),
                    info.getInstruktur(), peserta, k.getKapasitas());
        }
    }

    // I.S. : pesan terdefinisi
    // F.S. : pesan informasi tercetak ke konsol
    public void tampilkanPesan(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    // I.S. : pesan terdefinisi
    // F.S. : pesan error tercetak ke konsol
    public void tampilkanError(String pesan) {
        System.out.println("[ERROR] " + pesan);
    }
}
