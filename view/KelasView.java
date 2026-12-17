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
        System.out.println("1.  Tambah Data Kelas (Insert Parent di Akhir)");
        System.out.println("2.  Lihat Semua Data Kelas");
        System.out.println("3.  Cari Kelas & Lihat Peserta");
        System.out.println("4.  Hapus Kelas (Hapus Parent & Relasi)");
        System.out.println("5.  Tambah Data Member (Insert Child di Awal)");
        System.out.println("6.  Lihat Semua Data Member");
        System.out.println("7.  Hapus Member (Hapus Child & Relasi)");
        System.out.println("8.  Daftarkan Member ke Kelas (Insert Relasi di Akhir)");
        System.out.println("9.  Batalkan Pendaftaran Member (Hapus Relasi)");
        System.out.println("10. Cek Relasi Member & Kelas");
        System.out.println("11. Lihat Jadwal Kelas per Hari untuk Member");
        System.out.println("12. Lihat Jadwal Mingguan Member (Senin - Minggu)");
        System.out.println("13. Lihat Kelas Tersedia per Hari");
        System.out.println("14. Tampilkan Relasi Dua Arah (MLL)");
        System.out.println("15. Lihat Jumlah Data (Parent, Child, Relasi)");
        System.out.println("0.  Keluar");
        System.out.println("==================================================");
    }

    public int bacaPilihanMenu() {
        return bacaInt("Pilih menu: ");
    }

    public String bacaString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public int bacaInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                tampilkanError("Input harus berupa angka.");
            }
        }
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

    public void tampilkanDaftarMember(List<Member> daftarMember, KelasService service) {
        System.out.println("\n--- Daftar Member ---");
        if (daftarMember == null || daftarMember.isEmpty()) {
            System.out.println("(Belum ada data member)");
            return;
        }
        int no = 1;
        for (Member member : daftarMember) {
            int jmlKelas = service.hitungKelasMember(member.getId());
            int batas = member.getKebijakanPaket().getBatasKelas();
            System.out.printf("%d. [%s] %s (Paket: %s) | Kelas: %d/%d%n",
                    no++, member.getId(), member.getNama(), member.getJenisPaket(), jmlKelas, batas);
        }
    }

    public void tampilkanJadwalPerHari(Member member, String hari, List<InfoJadwal> jadwal) {
        System.out.println("\n--- Jadwal Kelas Member ---");
        System.out.printf("Member : [%s] %s (Paket: %s)%n",
                member.getId(), member.getNama(), member.getJenisPaket());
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

    public void tampilkanJadwalMingguan(Member member, Map<String, List<InfoJadwal>> jadwalMingguan) {
        System.out.println("\n--- Jadwal Mingguan Member ---");
        System.out.printf("Member : [%s] %s (Paket: %s)%n",
                member.getId(), member.getNama(), member.getJenisPaket());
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

    public void tampilkanDuaArah(String kelasKeMember, String memberKeKelas) {
        System.out.println("\n=== TAMPILAN DUA ARAH: KELAS (PARENT) -> MEMBER (CHILD) ===");
        System.out.print(kelasKeMember);
        System.out.println("\n=== TAMPILAN DUA ARAH: MEMBER (CHILD) -> KELAS (PARENT) ===");
        System.out.print(memberKeKelas);
    }

    public void tampilkanStatistik(int jumlahKelas, int jumlahMember, int jumlahRelasi) {
        System.out.println("\n--- Ringkasan Jumlah Data MLL ---");
        System.out.println("Jumlah Kelas (Parent) : " + jumlahKelas);
        System.out.println("Jumlah Member (Child) : " + jumlahMember);
        System.out.println("Jumlah Relasi         : " + jumlahRelasi);
    }

    public void tampilkanPesan(String pesan) {
        System.out.println("[INFO] " + pesan);
    }

    public void tampilkanError(String pesan) {
        System.out.println("[ERROR] " + pesan);
    }
}
