package service;

import model.Interface.IRepositoryMember;
import model.entity.Kelas;
import model.entity.Member;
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
        private final String[] daftarKelas;

        // I.S. : seluruh parameter terdefinisi
        // F.S. : objek StatistikInstruktur terbentuk
        public StatistikInstruktur(String namaInstruktur, int jumlahKelas, int totalPeserta,
                                   int totalKapasitas, String[] daftarKelas) {
            this.namaInstruktur = namaInstruktur;
            this.jumlahKelas = jumlahKelas;
            this.totalPeserta = totalPeserta;
            this.totalKapasitas = totalKapasitas;
            if (daftarKelas == null) {
                this.daftarKelas = new String[0];
            } else {
                this.daftarKelas = new String[daftarKelas.length];
                for (int i = 0; i < daftarKelas.length; i++) {
                    this.daftarKelas[i] = daftarKelas[i];
                }
            }
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan nama instruktur
        public String getNamaInstruktur() {
            return namaInstruktur;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan jumlah kelas yang diampu
        public int getJumlahKelas() {
            return jumlahKelas;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan total peserta di seluruh kelas instruktur
        public int getTotalPeserta() {
            return totalPeserta;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan total kapasitas seluruh kelas instruktur
        public int getTotalKapasitas() {
            return totalKapasitas;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan persentase okupansi peserta terhadap kapasitas
        public double getPersentaseOkupansi() {
            if (totalKapasitas <= 0) {
                return 0.0;
            }
            return (totalPeserta * 100.0) / totalKapasitas;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan salinan array daftar kelas instruktur
        public String[] getDaftarKelas() {
            String[] salinan = new String[daftarKelas.length];
            for (int i = 0; i < daftarKelas.length; i++) {
                salinan[i] = daftarKelas[i];
            }
            return salinan;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan ringkasan teks statistik instruktur
        @Override
        public String toString() {
            return String.format("%s | Kelas: %d | Total Peserta: %d/%d (%.1f%%)",
                    namaInstruktur, jumlahKelas, totalPeserta, totalKapasitas, getPersentaseOkupansi());
        }
    }

    /**
     * DTO ringkasan distribusi paket member.
     */
    public static class DistribusiPaket {
        private final int vip;
        private final int premium;
        private final int reguler;

        // I.S. : vip, premium, reguler >= 0
        // F.S. : objek DistribusiPaket terbentuk
        public DistribusiPaket(int vip, int premium, int reguler) {
            this.vip = vip;
            this.premium = premium;
            this.reguler = reguler;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan jumlah member paket VIP
        public int getVip() {
            return vip;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan jumlah member paket Premium
        public int getPremium() {
            return premium;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan jumlah member paket Reguler
        public int getReguler() {
            return reguler;
        }
    }

    private final KelasService kelasService;
    private final IRepositoryMember memberRepository;
    private final QueueService queueService;

    // I.S. : kelasService terdefinisi, memberRepository dan queueService boleh null
    // F.S. : LaporanService terbentuk
    public LaporanService(KelasService kelasService, IRepositoryMember memberRepository, QueueService queueService) {
        if (kelasService == null) {
            throw new IllegalArgumentException("KelasService tidak boleh null");
        }
        this.kelasService = kelasService;
        this.memberRepository = memberRepository;
        this.queueService = queueService;
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan rekap seluruh instruktur terurut dari total peserta terbanyak
    public StatistikInstruktur[] getRekapInstruktur() {
        InfoJadwal[] semuaInfo = kelasService.getSemuaInfoJadwal();
        AccumulatorInstruktur[] accumulators = new AccumulatorInstruktur[semuaInfo.length];
        int jumlahInstruktur = 0;

        for (int i = 0; i < semuaInfo.length; i++) {
            InfoJadwal info = semuaInfo[i];
            String namaInstruktur = info.getInstruktur();
            if (namaInstruktur != null && !namaInstruktur.trim().isEmpty() && !"-".equals(namaInstruktur.trim())) {
                String namaBersih = namaInstruktur.trim();
                AccumulatorInstruktur acc = cariAccumulator(accumulators, jumlahInstruktur, namaBersih);
                if (acc == null) {
                    acc = new AccumulatorInstruktur(namaBersih, semuaInfo.length);
                    accumulators[jumlahInstruktur] = acc;
                    jumlahInstruktur++;
                }
                Kelas kelas = info.getKelas();
                int peserta = kelasService.hitungPesertaKelas(kelas.getId());
                acc.tambahKelas(kelas.getId(), kelas.getNama(), peserta, kelas.getKapasitas());
            }
        }

        StatistikInstruktur[] hasil = new StatistikInstruktur[jumlahInstruktur];
        for (int i = 0; i < jumlahInstruktur; i++) {
            hasil[i] = accumulators[i].toStatistik();
        }
        urutkanInstruktur(hasil);
        return hasil;
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan satu instruktur dengan total peserta terbanyak (null jika kosong)
    public StatistikInstruktur getInstrukturPesertaTerbanyak() {
        StatistikInstruktur[] rekap = getRekapInstruktur();
        if (rekap.length == 0) {
            return null;
        }
        return rekap[0];
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan array instruktur dengan total peserta terbanyak (termasuk kondisi seri)
    public StatistikInstruktur[] getDaftarInstrukturPesertaTerbanyak() {
        StatistikInstruktur[] rekap = getRekapInstruktur();
        if (rekap.length == 0) {
            return new StatistikInstruktur[0];
        }
        int maksPeserta = rekap[0].getTotalPeserta();
        int jumlahTeratas = 0;
        while (jumlahTeratas < rekap.length && rekap[jumlahTeratas].getTotalPeserta() == maksPeserta) {
            jumlahTeratas++;
        }
        StatistikInstruktur[] teratas = new StatistikInstruktur[jumlahTeratas];
        for (int i = 0; i < jumlahTeratas; i++) {
            teratas[i] = rekap[i];
        }
        return teratas;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan distribusi jumlah member per jenis paket (VIP, Premium, Reguler)
    public DistribusiPaket getDistribusiPaketMember() {
        int vip = 0;
        int premium = 0;
        int reguler = 0;

        Member[] semua = ambilSemuaMember();
        for (int i = 0; i < semua.length; i++) {
            String paket = semua[i].getJenisPaket();
            if ("VIP".equalsIgnoreCase(paket)) {
                vip++;
            } else if ("Premium".equalsIgnoreCase(paket)) {
                premium++;
            } else if ("Reguler".equalsIgnoreCase(paket)) {
                reguler++;
            }
        }
        return new DistribusiPaket(vip, premium, reguler);
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan array kelas terurut dari jumlah peserta terbanyak
    public InfoJadwal[] getKelasTerpopuler() {
        InfoJadwal[] sumber = kelasService.getSemuaInfoJadwal();
        InfoJadwal[] daftar = new InfoJadwal[sumber.length];
        for (int i = 0; i < sumber.length; i++) {
            daftar[i] = sumber[i];
        }
        for (int i = 0; i < daftar.length - 1; i++) {
            for (int j = 0; j < daftar.length - 1 - i; j++) {
                int p1 = kelasService.hitungPesertaKelas(daftar[j].getKelas().getId());
                int p2 = kelasService.hitungPesertaKelas(daftar[j + 1].getKelas().getId());
                boolean perluTukar = false;
                if (p1 < p2) {
                    perluTukar = true;
                } else if (p1 == p2 && daftar[j].getKelas().getId()
                        .compareToIgnoreCase(daftar[j + 1].getKelas().getId()) > 0) {
                    perluTukar = true;
                }
                if (perluTukar) {
                    InfoJadwal temp = daftar[j];
                    daftar[j] = daftar[j + 1];
                    daftar[j + 1] = temp;
                }
            }
        }
        return daftar;
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan array kelas yang saat ini sudah penuh
    public InfoJadwal[] getKelasPenuh() {
        InfoJadwal[] semua = kelasService.getSemuaInfoJadwal();
        InfoJadwal[] sementara = new InfoJadwal[semua.length];
        int jumlah = 0;
        for (int i = 0; i < semua.length; i++) {
            Kelas k = semua[i].getKelas();
            if (kelasService.hitungPesertaKelas(k.getId()) >= k.getKapasitas() || k.isPenuh()) {
                sementara[jumlah] = semua[i];
                jumlah++;
            }
        }
        InfoJadwal[] penuh = new InfoJadwal[jumlah];
        for (int i = 0; i < jumlah; i++) {
            penuh[i] = sementara[i];
        }
        return penuh;
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan teks laporan instruktur dan pemenang peserta terbanyak
    public String generateLaporanInstruktur() {
        StringBuilder sb = new StringBuilder();
        StatistikInstruktur[] rekap = getRekapInstruktur();
        if (rekap.length == 0) {
            sb.append("(Belum ada data kelas atau instruktur)\n");
            return sb.toString();
        }

        StatistikInstruktur[] terbanyak = getDaftarInstrukturPesertaTerbanyak();
        sb.append(">>> INSTRUKTUR DENGAN PESERTA TERBANYAK <<<\n");
        for (int i = 0; i < terbanyak.length; i++) {
            StatistikInstruktur top = terbanyak[i];
            sb.append(String.format("  * %s - %d peserta dari %d kelas (%s)%n",
                    top.getNamaInstruktur(),
                    top.getTotalPeserta(),
                    top.getJumlahKelas(),
                    gabungTeks(top.getDaftarKelas(), ", ")));
        }

        sb.append("\n>>> PERINGKAT SELURUH INSTRUKTUR <<<\n");
        sb.append(String.format("%-4s %-18s %-8s %-12s %-10s%n",
                "No", "Instruktur", "Kelas", "Peserta/Kap", "Okupansi"));
        sb.append("------------------------------------------------------------\n");
        for (int i = 0; i < rekap.length; i++) {
            StatistikInstruktur stat = rekap[i];
            sb.append(String.format("%-4d %-18s %-8d %4d/%-7d %6.1f%%%n",
                    i + 1,
                    stat.getNamaInstruktur(),
                    stat.getJumlahKelas(),
                    stat.getTotalPeserta(),
                    stat.getTotalKapasitas(),
                    stat.getPersentaseOkupansi()));
        }
        return sb.toString();
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan teks laporan okupansi seluruh kelas dan jumlah antrean tunggu
    public String generateLaporanOkupansiKelas() {
        StringBuilder sb = new StringBuilder();
        InfoJadwal[] daftar = getKelasTerpopuler();
        if (daftar.length == 0) {
            sb.append("(Belum ada data kelas)\n");
            return sb.toString();
        }

        sb.append(String.format("%-8s %-21s %-14s %-10s %-8s %-8s%n",
                "ID", "Nama Kelas", "Instruktur", "Peserta", "Antrean", "Status"));
        sb.append("--------------------------------------------------------------------------\n");
        for (int i = 0; i < daftar.length; i++) {
            InfoJadwal info = daftar[i];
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

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan teks laporan ringkas keseluruhan sistem gym
    public String generateLaporanRingkas() {
        StringBuilder sb = new StringBuilder();
        Member[] semuaMember = ambilSemuaMember();
        int totalMember = semuaMember.length;
        int memberAktif = 0;
        for (int i = 0; i < semuaMember.length; i++) {
            if (semuaMember[i].isAktif()) {
                memberAktif++;
            }
        }
        int totalKelas = kelasService.hitungJumlahKelas();
        int totalRelasi = kelasService.hitungJumlahRelasi();
        int totalAntrean = queueService != null ? queueService.hitungTotalAntreanSemuaKelas() : 0;
        DistribusiPaket paket = getDistribusiPaketMember();

        sb.append("Jumlah Kelas Terdaftar     : ").append(totalKelas).append("\n");
        sb.append("Jumlah Member Terdaftar    : ").append(totalMember)
                .append(" (Aktif: ").append(memberAktif)
                .append(", Nonaktif: ").append(totalMember - memberAktif).append(")\n");
        sb.append("Distribusi Paket Member    : VIP=").append(paket.getVip())
                .append(", Premium=").append(paket.getPremium())
                .append(", Reguler=").append(paket.getReguler()).append("\n");
        sb.append("Total Pendaftaran Kelas    : ").append(totalRelasi).append("\n");
        sb.append("Total Member di Antrean    : ").append(totalAntrean).append("\n");
        sb.append("Jumlah Kelas Penuh         : ").append(getKelasPenuh().length).append("\n");

        StatistikInstruktur top = getInstrukturPesertaTerbanyak();
        if (top != null) {
            sb.append("Instruktur Terfavorit      : ").append(top.getNamaInstruktur())
                    .append(" (").append(top.getTotalPeserta()).append(" peserta, ")
                    .append(top.getJumlahKelas()).append(" kelas)\n");
        } else {
            sb.append("Instruktur Terfavorit      : -\n");
        }
        return sb.toString();
    }

    // I.S. : kelasService terdefinisi
    // F.S. : mengembalikan laporan gabungan ringkasan sistem gym beserta okupansi kelas dan antrean
    public String generateLaporanRingkasDanOkupansi() {
        StringBuilder sb = new StringBuilder();
        sb.append(generateLaporanRingkas());
        sb.append("\n>>> OKUPANSI KELAS & ANTREAN <<<\n");
        sb.append(generateLaporanOkupansiKelas());
        return sb.toString();
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan array seluruh member dari memberRepository atau kelasService
    private Member[] ambilSemuaMember() {
        if (memberRepository != null) {
            return memberRepository.ambilSemua();
        }
        return kelasService.getSemuaMember();
    }

    // I.S. : accumulators, batas, dan nama terdefinisi
    // F.S. : mengembalikan AccumulatorInstruktur yang cocok (case-insensitive) atau null
    private static AccumulatorInstruktur cariAccumulator(AccumulatorInstruktur[] accumulators, int batas, String nama) {
        AccumulatorInstruktur hasil = null;
        int i = 0;
        while (i < batas && hasil == null) {
            if (accumulators[i].nama.equalsIgnoreCase(nama)) {
                hasil = accumulators[i];
            } else {
                i++;
            }
        }
        return hasil;
    }

    // I.S. : daftar tidak null
    // F.S. : daftar terurut menurun berdasarkan totalPeserta, lalu jumlahKelas, lalu nama menaik
    private static void urutkanInstruktur(StatistikInstruktur[] daftar) {
        for (int i = 0; i < daftar.length - 1; i++) {
            for (int j = 0; j < daftar.length - 1 - i; j++) {
                if (harusTukarInstruktur(daftar[j], daftar[j + 1])) {
                    StatistikInstruktur temp = daftar[j];
                    daftar[j] = daftar[j + 1];
                    daftar[j + 1] = temp;
                }
            }
        }
    }

    // I.S. : a dan b tidak null
    // F.S. : mengembalikan true jika urutan b seharusnya lebih dulu daripada a
    private static boolean harusTukarInstruktur(StatistikInstruktur a, StatistikInstruktur b) {
        boolean tukar = false;
        if (a.getTotalPeserta() != b.getTotalPeserta()) {
            tukar = a.getTotalPeserta() < b.getTotalPeserta();
        } else if (a.getJumlahKelas() != b.getJumlahKelas()) {
            tukar = a.getJumlahKelas() < b.getJumlahKelas();
        } else {
            tukar = a.getNamaInstruktur().compareToIgnoreCase(b.getNamaInstruktur()) > 0;
        }
        return tukar;
    }

    // I.S. : items dan pemisah terdefinisi
    // F.S. : mengembalikan gabungan elemen array dipisahkan oleh pemisah
    private static String gabungTeks(String[] items, String pemisah) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                sb.append(pemisah);
            }
            sb.append(items[i]);
        }
        return sb.toString();
    }

    // I.S. : maks >= 4
    // F.S. : mengembalikan teks maksimal maks karakter (dipotong dengan "..." jika melebihi)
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
        private final String[] daftarKelas;

        // I.S. : nama terdefinisi dan kapasitasDaftar >= 0
        // F.S. : akumulator instruktur terbentuk
        AccumulatorInstruktur(String nama, int kapasitasDaftar) {
            this.nama = nama;
            this.daftarKelas = new String[kapasitasDaftar];
        }

        // I.S. : idKelas, namaKelas, peserta, kapasitas terdefinisi
        // F.S. : statistik instruktur bertambah dengan data kelas baru
        void tambahKelas(String idKelas, String namaKelas, int peserta, int kapasitas) {
            if (this.jumlahKelas < this.daftarKelas.length) {
                this.daftarKelas[this.jumlahKelas] = "[" + idKelas + "] " + namaKelas;
            }
            this.jumlahKelas++;
            this.totalPeserta += peserta;
            this.totalKapasitas += kapasitas;
        }

        // I.S. : akumulator terdefinisi
        // F.S. : mengembalikan objek StatistikInstruktur berdasarkan akumulasi saat ini
        StatistikInstruktur toStatistik() {
            int n = Math.min(jumlahKelas, daftarKelas.length);
            String[] kelasAktif = new String[n];
            for (int i = 0; i < n; i++) {
                kelasAktif[i] = daftarKelas[i];
            }
            return new StatistikInstruktur(nama, jumlahKelas, totalPeserta, totalKapasitas, kelasAktif);
        }
    }
}
