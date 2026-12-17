package view;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import model.adt.queue.NodeQueue;
import model.entity.Kelas;
import model.entity.Member;
import service.KelasService;
import service.KelasService.InfoJadwal;
import util.InputHelper;

/**
 * View CLI untuk menampilkan dan mengelola antrean tunggu prioritas per kelas.
 */
public class QueueView {

    private final InputHelper inputHelper;

    public QueueView() {
        this(new InputHelper());
    }

    public QueueView(Scanner scanner) {
        this(new InputHelper(scanner));
    }

    public QueueView(InputHelper inputHelper) {
        this.inputHelper = inputHelper != null ? inputHelper : new InputHelper();
    }

    public void tampilkanMenu() {
        InputHelper.cetakHeader("PUSAT PELATIHAN GYM NGAWI - ANTREAN TUNGGU KELAS");
        System.out.println("1. Daftarkan Member ke Kelas / Antrean Prioritas");
        System.out.println("2. Lihat Daftar Antrean Tunggu per Kelas");
        System.out.println("3. Lihat Ringkasan Antrean Semua Kelas");
        System.out.println("4. Lihat Kandidat Prioritas Berikutnya (Peek)");
        System.out.println("5. Promosikan Member dari Antrean (Jika Kursi Kosong)");
        System.out.println("6. Batalkan Antrean Member di Kelas");
        System.out.println("0. Kembali ke Menu Utama");
        InputHelper.cetakGaris();
    }

    public int bacaPilihanMenu() {
        return inputHelper.bacaInt("Pilih menu antrean: ");
    }

    public String bacaString(String prompt) {
        return inputHelper.bacaString(prompt);
    }

    public void tampilkanDaftarAntreanKelas(InfoJadwal info, int jumlahPeserta, List<NodeQueue> daftarAntrean) {
        Kelas kelas = info.getKelas();
        InputHelper.cetakSubHeader("Antrean Tunggu Kelas [" + kelas.getId() + "] " + kelas.getNama());
        System.out.printf("Jadwal   : %s, %s | Instruktur: %s%n",
                info.getHari(), info.getJam(), info.getInstruktur());
        System.out.printf("Kapasitas: %d/%d peserta | Dalam Antrean: %d%n",
                jumlahPeserta, kelas.getKapasitas(), daftarAntrean.size());
        InputHelper.cetakGarisTipis();

        if (daftarAntrean.isEmpty()) {
            System.out.println("(Belum ada member dalam antrean tunggu untuk kelas ini)");
            return;
        }

        System.out.printf("%-4s %-10s %-20s %-10s %-10s %-8s%n",
                "No", "ID Member", "Nama Member", "Paket", "Prioritas", "Daftar");
        InputHelper.cetakGarisTipis();
        int no = 1;
        for (NodeQueue node : daftarAntrean) {
            Member m = node.getData();
            System.out.printf("%-4d %-10s %-20s %-10s %-10s %-8s%n",
                    no++,
                    m.getId(),
                    potongTeks(m.getNama(), 20),
                    m.getJenisPaket(),
                    labelPrioritas(node.getPrioritas()),
                    node.getWaktuDaftarFormatted());
        }
    }

    public void tampilkanRingkasanSemuaAntrean(Map<Kelas, List<NodeQueue>> semuaAntrean, KelasService kelasService) {
        InputHelper.cetakSubHeader("Ringkasan Antrean Tunggu Seluruh Kelas");
        if (semuaAntrean == null || semuaAntrean.isEmpty()) {
            System.out.println("(Belum ada data kelas)");
            return;
        }

        System.out.printf("%-8s %-22s %-10s %-10s %-25s%n",
                "ID", "Nama Kelas", "Slot", "Antrean", "Prioritas Teratas");
        InputHelper.cetakGarisTipis();
        for (Map.Entry<Kelas, List<NodeQueue>> entry : semuaAntrean.entrySet()) {
            Kelas k = entry.getKey();
            List<NodeQueue> nodes = entry.getValue();
            int peserta = kelasService.hitungPesertaKelas(k.getId());
            String teratas = "-";
            if (!nodes.isEmpty()) {
                Member top = nodes.get(0).getData();
                teratas = String.format("[%s] %s (%s)", top.getId(), potongTeks(top.getNama(), 12), top.getJenisPaket());
            }
            System.out.printf("%-8s %-22s %3d/%-6d %-10d %-25s%n",
                    k.getId(),
                    potongTeks(k.getNama(), 22),
                    peserta,
                    k.getKapasitas(),
                    nodes.size(),
                    teratas);
        }
    }

    public void tampilkanBerikutnya(Kelas kelas, Optional<Member> berikutnya) {
        InputHelper.cetakSubHeader("Kandidat Berikutnya Kelas [" + kelas.getId() + "] " + kelas.getNama());
        if (!berikutnya.isPresent()) {
            System.out.println("(Antrean kosong)");
            return;
        }
        Member m = berikutnya.get();
        System.out.printf("Berikutnya: [%s] %s | Paket: %s%n", m.getId(), m.getNama(), m.getJenisPaket());
    }

    public void tampilkanPesan(String pesan) {
        InputHelper.cetakInfo(pesan);
    }

    public void tampilkanError(String pesan) {
        InputHelper.cetakError(pesan);
    }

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
