package service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import model.Interface.KebijakanPaket;
import model.adt.queue.NodeQueue;
import model.adt.queue.QueuePrioritas;
import model.entity.Kelas;
import model.entity.Member;
import repository.KelasRepository;

/**
 * Service untuk mengelola antrean tunggu prioritas per kelas gym:
 * - Enqueue otomatis ketika kelas penuh (VIP > Premium > Reguler, lalu FCFS).
 * - Dequeue otomatis ketika ada kursi kosong akibat pembatalan pendaftaran
 *   atau member menjadi nonaktif / dihapus.
 */
public class QueueService {

    /**
     * Hasil operasi pendaftaran member ke kelas (langsung terdaftar atau masuk antrean).
     */
    public static class HasilPendaftaran {
        private final boolean langsungTerdaftar;
        private final int posisiAntrean;
        private final Kelas kelas;
        private final Member member;

        public HasilPendaftaran(boolean langsungTerdaftar, int posisiAntrean, Kelas kelas, Member member) {
            this.langsungTerdaftar = langsungTerdaftar;
            this.posisiAntrean = posisiAntrean;
            this.kelas = kelas;
            this.member = member;
        }

        public boolean isLangsungTerdaftar() {
            return langsungTerdaftar;
        }

        public boolean isMasukAntrean() {
            return !langsungTerdaftar;
        }

        public int getPosisiAntrean() {
            return posisiAntrean;
        }

        public Kelas getKelas() {
            return kelas;
        }

        public Member getMember() {
            return member;
        }
    }

    /**
     * Informasi promosi otomatis seorang member dari antrean tunggu ke dalam kelas.
     */
    public static class PromosiInfo {
        private final Kelas kelas;
        private final Member member;

        public PromosiInfo(Kelas kelas, Member member) {
            this.kelas = kelas;
            this.member = member;
        }

        public Kelas getKelas() {
            return kelas;
        }

        public Member getMember() {
            return member;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s -> [%s] %s (Paket: %s)",
                    kelas.getId(), kelas.getNama(),
                    member.getId(), member.getNama(), member.getJenisPaket());
        }
    }

    private final KelasService kelasService;
    private final Map<String, QueuePrioritas> antreanPerKelas = new LinkedHashMap<>();

    // I.S. : kelasService tidak null
    // F.S. : QueueService terbentuk dan terpasang pada kelasService
    public QueueService(KelasService kelasService) {
        this.kelasService = Objects.requireNonNull(kelasService, "KelasService tidak boleh null");
        this.kelasService.setQueueService(this);
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan KelasService yang terhubung
    public KelasService getKelasService() {
        return kelasService;
    }

    // I.S. : idKelas dan idMember valid, member layak mengikuti kelas
    // F.S. : member langsung terdaftar jika ada kursi kosong, atau masuk antrean prioritas jika penuh
    public HasilPendaftaran daftarkanAtauAntre(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");

        Kelas kelas = wajibAdaKelas(kelasId);
        Member member = wajibAdaMember(memberId);
        validasiKelayakanMemberUntukKelas(kelas, member);

        KelasRepository repo = kelasService.getRepository();
        int pesertaSaatIni = repo.hitungPesertaKelas(kelas.getId());
        HasilPendaftaran hasil;
        if (pesertaSaatIni < kelas.getKapasitas() && !kelas.isPenuh()) {
            kelasService.daftarkanMemberKeKelas(kelas.getId(), member.getId());
            hasil = new HasilPendaftaran(true, 0, kelas, member);
        } else {
            int posisi = enqueueInternal(kelas, member);
            hasil = new HasilPendaftaran(false, posisi, kelas, member);
        }
        return hasil;
    }

    // I.S. : idKelas dan idMember valid, member layak dan belum ada di antrean
    // F.S. : member masuk antrean prioritas kelas dan mengembalikan posisi antrean (1-based)
    public int enqueue(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");

        Kelas kelas = wajibAdaKelas(kelasId);
        Member member = wajibAdaMember(memberId);
        validasiKelayakanMemberUntukKelas(kelas, member);

        KelasRepository repo = kelasService.getRepository();
        int pesertaSaatIni = repo.hitungPesertaKelas(kelas.getId());
        if (pesertaSaatIni < kelas.getKapasitas() && !kelas.isPenuh()) {
            throw new IllegalStateException(
                    "Kelas '" + kelas.getNama() + "' masih memiliki kursi tersedia ("
                            + pesertaSaatIni + "/" + kelas.getKapasitas()
                            + "). Member dapat langsung didaftarkan tanpa antrean."
            );
        }
        return enqueueInternal(kelas, member);
    }

    private int enqueueInternal(Kelas kelas, Member member) {
        QueuePrioritas queue = ambilAtauBuatAntrean(kelas.getId());
        if (queue.mengandung(member.getId())) {
            throw new IllegalArgumentException(
                    "Member '" + member.getNama() + "' sudah berada dalam antrean kelas '" + kelas.getNama() + "'."
            );
        }
        queue.masukkan(member);
        return hitungPosisiMember(queue, member.getId());
    }

    // I.S. : idKelas terdaftar
    // F.S. : member prioritas tertinggi dikeluarkan dari antrean tanpa didaftarkan ke kelas
    public Optional<Member> dequeue(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        wajibAdaKelas(kelasId);
        QueuePrioritas queue = antreanPerKelas.get(kelasId.toLowerCase());
        Optional<Member> hasil = Optional.empty();
        if (queue != null && !queue.kosong()) {
            hasil = queue.keluarkan();
        }
        return hasil;
    }

    // I.S. : idKelas valid
    // F.S. : jika ada kursi kosong dan kandidat layak di antrean, kandidat dikeluarkan lalu didaftarkan ke kelas
    public Optional<Member> promosikanDariAntrean(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        Kelas kelas = kelasService.cariKelas(kelasId);
        Optional<Member> dipromosikan = Optional.empty();

        if (kelas != null) {
            QueuePrioritas queue = antreanPerKelas.get(kelas.getId().toLowerCase());
            if (queue != null && !queue.kosong()) {
                KelasRepository repo = kelasService.getRepository();
                while (!dipromosikan.isPresent()
                        && !queue.kosong()
                        && repo.hitungPesertaKelas(kelas.getId()) < kelas.getKapasitas()
                        && !kelas.isPenuh()) {
                    Optional<Member> kandidatOpt = queue.keluarkan();
                    if (kandidatOpt.isPresent()) {
                        Member kandidat = kandidatOpt.get();
                        if (layakDipromosikan(kelas, kandidat, repo)) {
                            if (!kelas.memilikiAnggota(kandidat)) {
                                kelas.tambahAnggota(kandidat);
                            }
                            if (repo.tambahRelasi(kelas.getId(), kandidat.getId())) {
                                dipromosikan = Optional.of(kandidat);
                            } else {
                                kelas.hapusAnggota(kandidat);
                            }
                        }
                    }
                }
            }
        }
        return dipromosikan;
    }

    // I.S. : daftarKelas boleh null
    // F.S. : mencoba mempromosikan antrean pada setiap kelas dalam daftar dan mengembalikan hasilnya
    public List<PromosiInfo> promosikanUntukKelas(List<Kelas> daftarKelas) {
        List<PromosiInfo> hasil = new ArrayList<>();
        if (daftarKelas != null) {
            for (Kelas kelas : daftarKelas) {
                if (kelas != null) {
                    Optional<Member> dipromosikan = promosikanDariAntrean(kelas.getId());
                    if (dipromosikan.isPresent()) {
                        hasil.add(new PromosiInfo(kelas, dipromosikan.get()));
                    }
                }
            }
        }
        return hasil;
    }

    // I.S. : idKelas dan idMember tidak kosong
    // F.S. : member dihapus dari antrean kelas jika ada
    public boolean batalkanAntrean(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");
        wajibAdaKelas(kelasId);
        QueuePrioritas queue = antreanPerKelas.get(kelasId.toLowerCase());
        boolean hasil = false;
        if (queue != null) {
            hasil = queue.hapusById(memberId);
        }
        return hasil;
    }

    // I.S. : idMember boleh null
    // F.S. : member dihapus dari seluruh antrean kelas; mengembalikan jumlah antrean yang terdampak
    public int hapusMemberDariSemuaAntrean(String idMember) {
        int terhapus = 0;
        if (idMember != null && !idMember.trim().isEmpty()) {
            String target = idMember.trim();
            for (QueuePrioritas queue : antreanPerKelas.values()) {
                if (queue.hapusById(target)) {
                    terhapus++;
                }
            }
        }
        return terhapus;
    }

    // I.S. : idKelas boleh null
    // F.S. : seluruh antrean kelas dihapus dan dibersihkan
    public void hapusAntreanKelas(String idKelas) {
        if (idKelas != null && !idKelas.trim().isEmpty()) {
            QueuePrioritas queue = antreanPerKelas.remove(idKelas.trim().toLowerCase());
            if (queue != null) {
                queue.bersihkan();
            }
        }
    }

    // I.S. : idKelas terdaftar
    // F.S. : mengembalikan QueuePrioritas milik kelas
    public QueuePrioritas getAntreanKelas(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        wajibAdaKelas(kelasId);
        return antreanPerKelas.getOrDefault(kelasId.toLowerCase(), new QueuePrioritas());
    }

    // I.S. : idKelas terdaftar
    // F.S. : mengembalikan daftar NodeQueue pada antrean kelas
    public List<NodeQueue> getDaftarAntrean(String idKelas) {
        return getAntreanKelas(idKelas).getDaftarNode();
    }

    // I.S. : idKelas terdaftar
    // F.S. : mengembalikan kandidat teratas pada antrean kelas tanpa menghapusnya
    public Optional<Member> lihatBerikutnya(String idKelas) {
        return getAntreanKelas(idKelas).lihatBerikutnya();
    }

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan jumlah member dalam antrean kelas
    public int hitungUkuranAntrean(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        QueuePrioritas queue = antreanPerKelas.get(kelasId.toLowerCase());
        return queue != null ? queue.ukuran() : 0;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan total member yang sedang mengantre di semua kelas
    public int hitungTotalAntreanSemuaKelas() {
        int total = 0;
        for (QueuePrioritas queue : antreanPerKelas.values()) {
            total += queue.ukuran();
        }
        return total;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan peta seluruh kelas beserta daftar node antreannya
    public Map<Kelas, List<NodeQueue>> getSemuaAntreanPerKelas() {
        Map<Kelas, List<NodeQueue>> hasil = new LinkedHashMap<>();
        for (Kelas kelas : kelasService.getSemuaKelas()) {
            QueuePrioritas queue = antreanPerKelas.get(kelas.getId().toLowerCase());
            List<NodeQueue> nodes = queue != null ? queue.getDaftarNode() : new ArrayList<>();
            hasil.put(kelas, nodes);
        }
        return hasil;
    }

    // =========================================================================
    // HELPER INTERNAL
    // =========================================================================

    private QueuePrioritas ambilAtauBuatAntrean(String idKelas) {
        String key = idKelas.toLowerCase();
        return antreanPerKelas.computeIfAbsent(key, k -> new QueuePrioritas());
    }

    private Kelas wajibAdaKelas(String idKelas) {
        Kelas kelas = kelasService.cariKelas(idKelas);
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas dengan ID '" + idKelas + "' tidak ditemukan.");
        }
        return kelas;
    }

    private Member wajibAdaMember(String idMember) {
        Member member = kelasService.cariMember(idMember);
        if (member == null) {
            throw new IllegalArgumentException("Member dengan ID '" + idMember + "' tidak ditemukan.");
        }
        return member;
    }

    private void validasiKelayakanMemberUntukKelas(Kelas kelas, Member member) {
        if (!member.isAktif() || member.getMasaAktifHari() <= 0) {
            throw new IllegalStateException("Member '" + member.getNama() + "' tidak aktif.");
        }
        KelasRepository repo = kelasService.getRepository();
        if (repo.cekRelasi(kelas.getId(), member.getId())) {
            throw new IllegalArgumentException(
                    "Member '" + member.getNama() + "' sudah terdaftar di kelas '" + kelas.getNama() + "'."
            );
        }
        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan != null
                && kebijakan.getBatasKelas() < Integer.MAX_VALUE
                && repo.hitungKelasMember(member.getId()) >= kebijakan.getBatasKelas()) {
            throw new IllegalStateException(
                    "Batas kelas untuk paket " + kebijakan.getNamaPaket()
                            + " (" + kebijakan.getBatasKelas() + " kelas) sudah tercapai."
            );
        }
    }

    private boolean layakDipromosikan(Kelas kelas, Member kandidat, KelasRepository repo) {
        boolean layak = true;
        if (kandidat == null || !kandidat.isAktif() || kandidat.getMasaAktifHari() <= 0) {
            layak = false;
        } else if (repo.cariMember(kandidat.getId()) == null) {
            layak = false;
        } else if (repo.cekRelasi(kelas.getId(), kandidat.getId())) {
            layak = false;
        } else {
            KebijakanPaket kebijakan = kandidat.getKebijakanPaket();
            if (kebijakan != null
                    && kebijakan.getBatasKelas() < Integer.MAX_VALUE
                    && repo.hitungKelasMember(kandidat.getId()) >= kebijakan.getBatasKelas()) {
                layak = false;
            }
        }
        return layak;
    }

    private int hitungPosisiMember(QueuePrioritas queue, String idMember) {
        List<NodeQueue> nodes = queue.getDaftarNode();
        int posisi = nodes.size();
        boolean ketemu = false;
        int i = 0;
        while (i < nodes.size() && !ketemu) {
            if (nodes.get(i).getData().getId().equalsIgnoreCase(idMember)) {
                posisi = i + 1;
                ketemu = true;
            } else {
                i++;
            }
        }
        return posisi;
    }

    private static String wajibIsi(String value, String namaField) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return value.trim();
    }
}
