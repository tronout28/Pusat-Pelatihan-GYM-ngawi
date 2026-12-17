package view;

import java.util.List;
import java.util.Map;
import java.util.Scanner;
import model.entity.Kelas;
import model.entity.Member;
import service.KelasService;
import service.KelasService.InfoJadwal;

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

        public InputMember(String id, String nama, String paket) {
            this.id = id;
            this.nama = nama;
            this.paket = paket;
        }
    }

    private final Scanner scanner;

    public KelasView() {
        this(new Scanner(System.in));
    }

    public KelasView(Scanner scanner) {
        this.scanner = scanner != null ? scanner : new Scanner(System.in);
    }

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

    public int bacaPilihanMenu() {
        return bacaInt("Pilih menu: ");
    }

    public String bacaString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // I.S. : prompt terdefinisi
    // F.S. : mengulang sampai input berupa angka bulat lalu mengembalikannya
    public int bacaInt(String prompt) {
        int hasil = 0;
        boolean valid = false;
        while (!valid) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                hasil = Integer.parseInt(input);
                valid = true;
            } catch (NumberFormatException e) {
                tampilkanError("Input harus berupa angka.");
            }
        }
        return hasil;
    }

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

    public InputMember inputDataMember() {
        System.out.println("\n--- Input Data Member Baru ---");
        String id = bacaString("ID Member (mis. MBR04)     : ");
        String nama = bacaString("Nama Member                : ");
        String paket = bacaString("Paket (Reguler/VIP/Premium): ");
        return new InputMember(id, nama, paket);
    }

    public void tampilkanDaftarKelas(List<InfoJadwal> daftarKelas, KelasService service) {
        System.out.println("\n--- Daftar Kelas Gym ---");
        if (daftarKelas == null || daftarKelas.isEmpty()) {
            System.out.println("(Belum ada data kelas)");
            return;
        }
        int no = 1;
        for (InfoJadwal info : daftarKelas) {
            Kelas kelas = info.getKelas();
            int peserta = service.hitungPesertaKelas(kelas.getId());
            System.out.printf("%d. [%s] %-22s | %-7s | %-13s | %-14s | Peserta: %d/%d%n",
                    no++,
                    kelas.getId(),
                    kelas.getNama(),
                    info.getHari(),
                    info.getJam(),
                    info.getInstruktur(),
                    peserta,
                    kelas.getKapasitas());
        }
    }

    public void tampilkanDetailKelas(InfoJadwal info, List<Member> peserta) {
        System.out.println("\n--- Detail Kelas ---");
        System.out.println(info);
        System.out.println("Daftar Peserta (" + peserta.size() + "):");
        if (peserta.isEmpty()) {
            System.out.println("  (Belum ada member terdaftar di kelas ini)");
        } else {
            int no = 1;
            for (Member m : peserta) {
                System.out.printf("  %d. [%s] %s (Paket: %s)%n",
                        no++, m.getId(), m.getNama(), m.getJenisPaket());
            }
        }
    }

    // I.S. : daftarMember dan service terdefinisi
    // F.S. : daftar seluruh member beserta status, masa aktif, kuota, dan kelas yang diikuti tercetak
    public void tampilkanDaftarMember(List<Member> daftarMember, KelasService service) {
        System.out.println("\n--- Daftar Member, Status & Kelas Diikuti ---");
        if (daftarMember == null || daftarMember.isEmpty()) {
            System.out.println("(Belum ada data member)");
            return;
        }
        int no = 1;
        for (Member member : daftarMember) {
            int jmlKelas = service.hitungKelasMember(member.getId());
            int batas = member.getKebijakanPaket().getBatasKelas();
            String infoKuota = formatKuotaKelas(jmlKelas, batas);
            String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
            System.out.printf("%d. [%s] %s | Paket: %s | Status: %s (%d hari) | Kelas: %s%n",
                    no++, member.getId(), member.getNama(), member.getJenisPaket(),
                    status, member.getMasaAktifHari(), infoKuota);
            List<Kelas> kelasDiikuti = service.getRepository().getKelasDariMember(member.getId());
            if (kelasDiikuti.isEmpty()) {
                System.out.println("   - Belum terdaftar di kelas manapun");
            } else {
                for (Kelas k : kelasDiikuti) {
                    InfoJadwal info = service.getInfoJadwal(k.getId());
                    System.out.printf("   - [%s] %s (%s, %s)%n",
                            k.getId(), k.getNama(), info.getHari(), info.getJam());
                }
            }
        }
    }

    // I.S. : member, hari, dan jadwal terdefinisi
    // F.S. : status member dan jadwal kelas member pada hari tersebut tercetak
    public void tampilkanJadwalPerHari(Member member, String hari, List<InfoJadwal> jadwal) {
        System.out.println("\n--- Status & Jadwal Kelas Member ---");
        String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
        System.out.printf("Member : [%s] %s (Paket: %s | Status: %s, %d hari)%n",
                member.getId(), member.getNama(), member.getJenisPaket(),
                status, member.getMasaAktifHari());
        System.out.println("Hari   : " + hari);
        if (jadwal == null || jadwal.isEmpty()) {
            System.out.println("Tidak ada jadwal kelas pada hari " + hari + ".");
            return;
        }
        int no = 1;
        for (InfoJadwal info : jadwal) {
            Kelas kelas = info.getKelas();
            System.out.printf("%d. [%s] %s | Jam: %s | Instruktur: %s%n",
                    no++, kelas.getId(), kelas.getNama(), info.getJam(), info.getInstruktur());
        }
    }

    // I.S. : member dan jadwalMingguan terdefinisi
    // F.S. : status member dan seluruh daftar kelas per hari dalam seminggu tercetak
    public void tampilkanJadwalMingguan(Member member, Map<String, List<InfoJadwal>> jadwalMingguan) {
        System.out.println("\n--- Status & Daftar Kelas Member ---");
        String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
        int jmlKelas = member.getKelasTerdaftar().size();
        int batas = member.getKebijakanPaket().getBatasKelas();
        System.out.printf("Member : [%s] %s (Paket: %s | Status: %s, %d hari | Kelas: %s)%n",
                member.getId(), member.getNama(), member.getJenisPaket(),
                status, member.getMasaAktifHari(), formatKuotaKelas(jmlKelas, batas));
        for (Map.Entry<String, List<InfoJadwal>> entry : jadwalMingguan.entrySet()) {
            System.out.println("[" + entry.getKey() + "]");
            List<InfoJadwal> kelasHari = entry.getValue();
            if (kelasHari.isEmpty()) {
                System.out.println("  - Tidak ada kelas");
            } else {
                for (InfoJadwal info : kelasHari) {
                    Kelas k = info.getKelas();
                    System.out.printf("  - %s | [%s] %s (%s)%n",
                            info.getJam(), k.getId(), k.getNama(), info.getInstruktur());
                }
            }
        }
    }

    private static String formatKuotaKelas(int jumlahSaatIni, int batas) {
        String hasil;
        if (batas >= Integer.MAX_VALUE) {
            hasil = jumlahSaatIni + " (Tanpa Batas)";
        } else {
            hasil = jumlahSaatIni + "/" + batas;
        }
        return hasil;
    }

    public void tampilkanKelasPerHari(String hari, List<InfoJadwal> daftarKelas, KelasService service) {
        System.out.println("\n--- Kelas Tersedia Hari " + hari + " ---");
        if (daftarKelas == null || daftarKelas.isEmpty()) {
            System.out.println("Tidak ada kelas yang dijadwalkan pada hari " + hari + ".");
            return;
        }
        int no = 1;
        for (InfoJadwal info : daftarKelas) {
            Kelas k = info.getKelas();
            int peserta = service.hitungPesertaKelas(k.getId());
            System.out.printf("%d. %s | [%s] %s | Instruktur: %s | Slot: %d/%d%n",
                    no++, info.getJam(), k.getId(), k.getNama(),
                    info.getInstruktur(), peserta, k.getKapasitas());
        }
    }

    public void tampilkanPesan(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    public void tampilkanError(String pesan) {
        System.out.println("[ERROR] " + pesan);
    }
}
