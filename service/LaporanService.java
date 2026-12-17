package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import model.entity.Kelas;
import model.entity.Member;
import repository.MemberRepository;
import service.KelasService.InfoJadwal;

/**
 * Service untuk menyusun laporan operasional Pusat Pelatihan GYM Ngawi,
 * termasuk analisis instruktur dengan jumlah peserta terbanyak, okupansi kelas,
 * distribusi paket member, dan status antrean.
 */
public class LaporanService {

    /**
     * DTO statistik per instruktur.
     */
    public static class StatistikInstruktur {
        private final String namaInstruktur;
        private final int jumlahKelas;
        private final int totalPeserta;
        private final int totalKapasitas;
        private final List<String> daftarKelas;

        public StatistikInstruktur(String namaInstruktur, int jumlahKelas, int totalPeserta,
                                   int totalKapasitas, List<String> daftarKelas) {
            this.namaInstruktur = namaInstruktur;
            this.jumlahKelas = jumlahKelas;
            this.totalPeserta = totalPeserta;
            this.totalKapasitas = totalKapasitas;
            this.daftarKelas = Collections.unmodifiableList(new ArrayList<>(daftarKelas));
        }

        public String getNamaInstruktur() {
            return namaInstruktur;
        }

        public int getJumlahKelas() {
            return jumlahKelas;
        }

        public int getTotalPeserta() {
            return totalPeserta;
        }

        public int getTotalKapasitas() {
            return totalKapasitas;
        }

        public double getPersentaseOkupansi() {
            if (totalKapasitas <= 0) {
                return 0.0;
            }
            return (totalPeserta * 100.0) / totalKapasitas;
        }

        public List<String> getDaftarKelas() {
            return daftarKelas;
        }

        @Override
        public String toString() {
            return String.format("%s | Kelas: %d | Total Peserta: %d/%d (%.1f%%)",
                    namaInstruktur, jumlahKelas, totalPeserta, totalKapasitas, getPersentaseOkupansi());
        }
    }

    private final KelasService kelasService;
    private final MemberRepository memberRepository;
    private final QueueService queueService;

    // I.S. : kelasService terdefinisi, memberRepository dan queueService boleh null
    // F.S. : LaporanService terbentuk
    public LaporanService(KelasService kelasService, MemberRepository memberRepository, QueueService queueService) {
        this.kelasService = Objects.requireNonNull(kelasService, "KelasService tidak boleh null");
        this.memberRepository = memberRepository;
        this.queueService = queueService;
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan rekap seluruh instruktur terurut dari total peserta terbanyak
    public List<StatistikInstruktur> getRekapInstruktur() {
        Map<String, AccumulatorInstruktur> map = new LinkedHashMap<>();

        for (InfoJadwal info : kelasService.getSemuaInfoJadwal()) {
            String namaInstruktur = info.getInstruktur();
            if (namaInstruktur != null && !namaInstruktur.trim().isEmpty() && !"-".equals(namaInstruktur.trim())) {
                String key = namaInstruktur.trim().toLowerCase();
                AccumulatorInstruktur acc = map.computeIfAbsent(key, k -> new AccumulatorInstruktur(namaInstruktur.trim()));
                Kelas kelas = info.getKelas();
                int peserta = kelasService.hitungPesertaKelas(kelas.getId());
                acc.tambahKelas(kelas.getId(), kelas.getNama(), peserta, kelas.getKapasitas());
            }
        }

        List<StatistikInstruktur> hasil = new ArrayList<>();
        for (AccumulatorInstruktur acc : map.values()) {
            hasil.add(acc.toStatistik());
        }

        hasil.sort(Comparator
                .comparingInt(StatistikInstruktur::getTotalPeserta).reversed()
                .thenComparing(Comparator.comparingInt(StatistikInstruktur::getJumlahKelas).reversed())
                .thenComparing(StatistikInstruktur::getNamaInstruktur, String.CASE_INSENSITIVE_ORDER));

        return hasil;
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan satu instruktur dengan total peserta terbanyak
    public Optional<StatistikInstruktur> getInstrukturPesertaTerbanyak() {
        List<StatistikInstruktur> rekap = getRekapInstruktur();
        Optional<StatistikInstruktur> hasil = Optional.empty();
        if (!rekap.isEmpty()) {
            hasil = Optional.of(rekap.get(0));
        }
        return hasil;
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan daftar instruktur dengan total peserta terbanyak (termasuk kondisi seri)
    public List<StatistikInstruktur> getDaftarInstrukturPesertaTerbanyak() {
        List<StatistikInstruktur> rekap = getRekapInstruktur();
        List<StatistikInstruktur> teratas = new ArrayList<>();
        if (!rekap.isEmpty()) {
            int maksPeserta = rekap.get(0).getTotalPeserta();
            int i = 0;
            while (i < rekap.size() && rekap.get(i).getTotalPeserta() == maksPeserta) {
                teratas.add(rekap.get(i));
                i++;
            }
        }
        return teratas;
    }

    /**
     * Menghitung distribusi jumlah member berdasarkan paket (VIP, Premium, Reguler).
     */
    public Map<String, Integer> getDistribusiPaketMember() {
        Map<String, Integer> distribusi = new LinkedHashMap<>();
        distribusi.put("VIP", 0);
        distribusi.put("Premium", 0);
        distribusi.put("Reguler", 0);

        List<Member> semua = ambilSemuaMember();
        for (Member m : semua) {
            String paket = m.getJenisPaket();
            distribusi.put(paket, distribusi.getOrDefault(paket, 0) + 1);
        }
        return distribusi;
    }

    /**
     * Mengembalikan daftar kelas diurutkan dari jumlah peserta terbanyak.
     */
    public List<InfoJadwal> getKelasTerpopuler() {
        List<InfoJadwal> daftar = new ArrayList<>(kelasService.getSemuaInfoJadwal());
        daftar.sort(Comparator
                .comparingInt((InfoJadwal info) -> kelasService.hitungPesertaKelas(info.getKelas().getId()))
                .reversed()
                .thenComparing(info -> info.getKelas().getId()));
        return daftar;
    }

    /**
     * Mengembalikan daftar kelas yang saat ini sudah penuh.
     */
    public List<InfoJadwal> getKelasPenuh() {
        List<InfoJadwal> penuh = new ArrayList<>();
        for (InfoJadwal info : kelasService.getSemuaInfoJadwal()) {
            Kelas k = info.getKelas();
            if (kelasService.hitungPesertaKelas(k.getId()) >= k.getKapasitas() || k.isPenuh()) {
                penuh.add(info);
            }
        }
        return penuh;
    }

    /**
     * Menghasilkan teks laporan instruktur dan pemenang peserta terbanyak.
     */
    public String generateLaporanInstruktur() {
        StringBuilder sb = new StringBuilder();
        List<StatistikInstruktur> rekap = getRekapInstruktur();
        if (rekap.isEmpty()) {
            sb.append("(Belum ada data kelas atau instruktur)\n");
            return sb.toString();
        }

        List<StatistikInstruktur> terbanyak = getDaftarInstrukturPesertaTerbanyak();
        sb.append(">>> INSTRUKTUR DENGAN PESERTA TERBANYAK <<<\n");
        for (StatistikInstruktur top : terbanyak) {
            sb.append(String.format("  * %s - %d peserta dari %d kelas (%s)%n",
                    top.getNamaInstruktur(),
                    top.getTotalPeserta(),
                    top.getJumlahKelas(),
                    String.join(", ", top.getDaftarKelas())));
        }

        sb.append("\n>>> PERINGKAT SELURUH INSTRUKTUR <<<\n");
        sb.append(String.format("%-4s %-18s %-8s %-12s %-10s%n",
                "No", "Instruktur", "Kelas", "Peserta/Kap", "Okupansi"));
        sb.append("------------------------------------------------------------\n");
        int no = 1;
        for (StatistikInstruktur stat : rekap) {
            sb.append(String.format("%-4d %-18s %-8d %4d/%-7d %6.1f%%%n",
                    no++,
                    stat.getNamaInstruktur(),
                    stat.getJumlahKelas(),
                    stat.getTotalPeserta(),
                    stat.getTotalKapasitas(),
                    stat.getPersentaseOkupansi()));
        }
        return sb.toString();
    }

    /**
     * Menghasilkan teks laporan okupansi seluruh kelas dan jumlah antrean tunggu.
     */
    public String generateLaporanOkupansiKelas() {
        StringBuilder sb = new StringBuilder();
        List<InfoJadwal> daftar = getKelasTerpopuler();
        if (daftar.isEmpty()) {
            sb.append("(Belum ada data kelas)\n");
            return sb.toString();
        }

        sb.append(String.format("%-8s %-21s %-14s %-10s %-8s %-8s%n",
                "ID", "Nama Kelas", "Instruktur", "Peserta", "Antrean", "Status"));
        sb.append("--------------------------------------------------------------------------\n");
        for (InfoJadwal info : daftar) {
            Kelas k = info.getKelas();
            int peserta = kelasService.hitungPesertaKelas(k.getId());
            int antrean = queueService != null ? queueService.hitungUkuranAntrean(k.getId()) : 0;
            String status = peserta >= k.getKapasitas() ? "PENUH" : "TERSEDIA";
            sb.append(String.format("%-8s %-21s %-14s %3d/%-6d %-8d %-8s%n",
                    k.getId(),
                    potong(k.getNama(), 21),
                    potong(info.getInstruktur(), 14),
                    peserta,
                    k.getKapasitas(),
                    antrean,
                    status));
        }
        return sb.toString();
    }

    /**
     * Menghasilkan teks laporan ringkas keseluruhan sistem gym.
     */
    public String generateLaporanRingkas() {
        StringBuilder sb = new StringBuilder();
        List<Member> semuaMember = ambilSemuaMember();
        int totalMember = semuaMember.size();
        int memberAktif = 0;
        for (Member m : semuaMember) {
            if (m.isAktif()) {
                memberAktif++;
            }
        }
        int totalKelas = kelasService.hitungJumlahKelas();
        int totalRelasi = kelasService.hitungJumlahRelasi();
        int totalAntrean = queueService != null ? queueService.hitungTotalAntreanSemuaKelas() : 0;
        Map<String, Integer> paket = getDistribusiPaketMember();

        sb.append("Jumlah Kelas Terdaftar     : ").append(totalKelas).append("\n");
        sb.append("Jumlah Member Terdaftar    : ").append(totalMember)
                .append(" (Aktif: ").append(memberAktif)
                .append(", Nonaktif: ").append(totalMember - memberAktif).append(")\n");
        sb.append("Distribusi Paket Member    : VIP=").append(paket.getOrDefault("VIP", 0))
                .append(", Premium=").append(paket.getOrDefault("Premium", 0))
                .append(", Reguler=").append(paket.getOrDefault("Reguler", 0)).append("\n");
        sb.append("Total Pendaftaran Kelas    : ").append(totalRelasi).append("\n");
        sb.append("Total Member di Antrean    : ").append(totalAntrean).append("\n");
        sb.append("Jumlah Kelas Penuh         : ").append(getKelasPenuh().size()).append("\n");

        Optional<StatistikInstruktur> topInstruktur = getInstrukturPesertaTerbanyak();
        if (topInstruktur.isPresent()) {
            StatistikInstruktur top = topInstruktur.get();
            sb.append("Instruktur Terfavorit      : ").append(top.getNamaInstruktur())
                    .append(" (").append(top.getTotalPeserta()).append(" peserta, ")
                    .append(top.getJumlahKelas()).append(" kelas)\n");
        } else {
            sb.append("Instruktur Terfavorit      : -\n");
        }
        return sb.toString();
    }

    /**
     * Menghasilkan laporan gabungan ringkasan sistem gym beserta okupansi kelas dan antrean.
     */
    public String generateLaporanRingkasDanOkupansi() {
        StringBuilder sb = new StringBuilder();
        sb.append(generateLaporanRingkas());
        sb.append("\n>>> OKUPANSI KELAS & ANTREAN <<<\n");
        sb.append(generateLaporanOkupansiKelas());
        return sb.toString();
    }

    private List<Member> ambilSemuaMember() {
        if (memberRepository != null) {
            return memberRepository.ambilSemua();
        }
        return kelasService.getSemuaMember();
    }

    private static String potong(String teks, int maks) {
        if (teks == null) {
            return "-";
        }
        return teks.length() <= maks ? teks : teks.substring(0, maks - 3) + "...";
    }

    private static class AccumulatorInstruktur {
        private final String nama;
        private int jumlahKelas;
        private int totalPeserta;
        private int totalKapasitas;
        private final List<String> daftarKelas = new ArrayList<>();

        AccumulatorInstruktur(String nama) {
            this.nama = nama;
        }

        void tambahKelas(String idKelas, String namaKelas, int peserta, int kapasitas) {
            this.jumlahKelas++;
            this.totalPeserta += peserta;
            this.totalKapasitas += kapasitas;
            this.daftarKelas.add("[" + idKelas + "] " + namaKelas);
        }

        StatistikInstruktur toStatistik() {
            return new StatistikInstruktur(nama, jumlahKelas, totalPeserta, totalKapasitas, daftarKelas);
        }
    }
}
