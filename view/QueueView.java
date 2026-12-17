package view;

import java.util.Scanner;
import model.adt.queue.NodeQueue;
import model.entity.Kelas;
import model.entity.Member;
import service.KelasService;
import service.KelasService.InfoJadwal;
import service.QueueService.AntreanKelasInfo;
import util.InputHelper;

/**
 * View CLI untuk menampilkan dan mengelola antrean tunggu prioritas per kelas.
 */
public class QueueView {

    private final InputHelper inputHelper;

    // I.S. : -
    // F.S. : QueueView terbentuk dengan InputHelper default
    public QueueView() {
        this(new InputHelper());
    }

    // I.S. : scanner boleh null
    // F.S. : QueueView terbentuk dengan InputHelper berbasis scanner
    public QueueView(Scanner scanner) {
        this(new InputHelper(scanner));
    }

    // I.S. : inputHelper boleh null
    // F.S. : QueueView terbentuk dengan inputHelper yang diberikan (atau default jika null)
    public QueueView(InputHelper inputHelper) {
        this.inputHelper = inputHelper != null ? inputHelper : new InputHelper();
    }

    // I.S. : -
    // F.S. : menu manajemen antrean tunggu tercetak ke konsol
    public void tampilkanMenu() {
        InputHelper.cetakHeader("PUSAT PELATIHAN GYM NGAWI - ANTREAN TUNGGU KELAS");
        System.out.println("1. Daftarkan Member ke Kelas / Antrean Prioritas");
        System.out.println("2. Lihat Antrean Tunggu (per Kelas / Semua)");
        System.out.println("3. Lihat Kandidat Prioritas Berikutnya (Peek)");
        System.out.println("4. Promosikan Member dari Antrean");
        System.out.println("5. Batalkan Antrean Member");
        System.out.println("0. Kembali ke Menu Utama");
        InputHelper.cetakGaris();
    }

    // I.S. : inputHelper terdefinisi
    // F.S. : membaca dan mengembalikan nomor pilihan menu antrean
    public int bacaPilihanMenu() {
        return inputHelper.bacaInt("Pilih menu antrean: ");
    }

    // I.S. : prompt terdefinisi
    // F.S. : prompt tercetak dan mengembalikan teks input pengguna ter-trim
    public String bacaString(String prompt) {
        return inputHelper.bacaString(prompt);
    }

    // I.S. : info, jumlahPeserta, dan daftarAntrean terdefinisi
    // F.S. : tabel antrean tunggu suatu kelas tercetak rapi ke konsol
    public void tampilkanDaftarAntreanKelas(InfoJadwal info, int jumlahPeserta, NodeQueue[] daftarAntrean) {
        Kelas kelas = info.getKelas();
        InputHelper.cetakSubHeader("Antrean Tunggu Kelas [" + kelas.getId() + "] " + kelas.getNama());
        System.out.printf("Jadwal   : %s, %s | Instruktur: %s%n",
                info.getHari(), info.getJam(), info.getInstruktur());
        int ukuran = daftarAntrean != null ? daftarAntrean.length : 0;
        System.out.printf("Kapasitas: %d/%d peserta | Dalam Antrean: %d%n",
                jumlahPeserta, kelas.getKapasitas(), ukuran);
        InputHelper.cetakGarisTipis();

        if (ukuran == 0) {
            System.out.println("(Belum ada member dalam antrean tunggu untuk kelas ini)");
            return;
        }

        System.out.printf("%-4s %-10s %-20s %-10s %-10s %-8s%n",
                "No", "ID Member", "Nama Member", "Paket", "Prioritas", "Daftar");
        InputHelper.cetakGarisTipis();
        for (int i = 0; i < daftarAntrean.length; i++) {
            NodeQueue node = daftarAntrean[i];
            Member m = node.getData();
            System.out.printf("%-4d %-10s %-20s %-10s %-10s %-8s%n",
                    i + 1,
                    m.getId(),
                    potongTeks(m.getNama(), 20),
                    m.getJenisPaket(),
                    labelPrioritas(node.getPrioritas()),
                    node.getWaktuDaftarFormatted());
        }
    }

    // I.S. : semuaAntrean boleh null, kelasService terdefinisi
    // F.S. : tabel ringkasan antrean tunggu seluruh kelas tercetak ke konsol
    public void tampilkanRingkasanSemuaAntrean(AntreanKelasInfo[] semuaAntrean, KelasService kelasService) {
        InputHelper.cetakSubHeader("Ringkasan Antrean Tunggu Seluruh Kelas");
        if (semuaAntrean == null || semuaAntrean.length == 0) {
            System.out.println("(Belum ada data kelas)");
            return;
        }

        System.out.printf("%-8s %-22s %-10s %-10s %-25s%n",
                "ID", "Nama Kelas", "Slot", "Antrean", "Prioritas Teratas");
        InputHelper.cetakGarisTipis();
        for (int i = 0; i < semuaAntrean.length; i++) {
            AntreanKelasInfo entry = semuaAntrean[i];
            Kelas k = entry.getKelas();
            NodeQueue[] nodes = entry.getDaftarAntrean();
            int peserta = kelasService.hitungPesertaKelas(k.getId());
            String teratas = "-";
            if (nodes != null && nodes.length > 0) {
                Member top = nodes[0].getData();
                teratas = String.format("[%s] %s (%s)", top.getId(), potongTeks(top.getNama(), 12), top.getJenisPaket());
            }
            int jumlahAntrean = nodes != null ? nodes.length : 0;
            System.out.printf("%-8s %-22s %3d/%-6d %-10d %-25s%n",
                    k.getId(),
                    potongTeks(k.getNama(), 22),
                    peserta,
                    k.getKapasitas(),
                    jumlahAntrean,
                    teratas);
        }
    }

    // I.S. : kelas terdefinisi, berikutnya boleh null
    // F.S. : kandidat prioritas teratas pada kelas tercetak ke konsol
    public void tampilkanBerikutnya(Kelas kelas, Member berikutnya) {
        InputHelper.cetakSubHeader("Kandidat Berikutnya Kelas [" + kelas.getId() + "] " + kelas.getNama());
        if (berikutnya == null) {
            System.out.println("(Antrean kosong)");
            return;
        }
        System.out.printf("Berikutnya: [%s] %s | Paket: %s%n",
                berikutnya.getId(), berikutnya.getNama(), berikutnya.getJenisPaket());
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

    // I.S. : prioritas terdefinisi
    // F.S. : mengembalikan label teks tingkat prioritas
    private static String labelPrioritas(int prioritas) {
        switch (prioritas) {
            case 3:
                return "Tinggi(3)";
            case 2:
                return "Sedang(2)";
            case 1:
                return "Normal(1)";
            default:
                return String.valueOf(prioritas);
        }
    }

    // I.S. : maks >= 4
    // F.S. : mengembalikan teks maksimal maks karakter (dipotong dengan "..." jika melebihi)
    private static String potongTeks(String teks, int maks) {
        if (teks == null) {
            return "-";
        }
        if (teks.length() <= maks) {
            return teks;
        }
        return teks.substring(0, maks - 3) + "...";
    }
}
