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

    public QueueService(KelasService kelasService) {
        this.kelasService = Objects.requireNonNull(kelasService, "KelasService tidak boleh null");
        this.kelasService.setQueueService(this);
    }

    public KelasService getKelasService() {
        return kelasService;
    }

    /**
     * Mendaftarkan member ke kelas jika masih tersedia kursi, atau memasukkan member
     * ke antrean prioritas kelas tersebut jika kelas sudah penuh.
     */
    public HasilPendaftaran daftarkanAtauAntre(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");

        Kelas kelas = wajibAdaKelas(kelasId);
        Member member = wajibAdaMember(memberId);
        validasiKelayakanMemberUntukKelas(kelas, member);

        KelasRepository repo = kelasService.getRepository();
        int pesertaSaatIni = repo.hitungPesertaKelas(kelas.getId());
        if (pesertaSaatIni < kelas.getKapasitas() && !kelas.isPenuh()) {
            kelasService.daftarkanMemberKeKelas(kelas.getId(), member.getId());
            return new HasilPendaftaran(true, 0, kelas, member);
        }

        int posisi = enqueueInternal(kelas, member);
        return new HasilPendaftaran(false, posisi, kelas, member);
    }

    /**
     * Memasukkan member ke antrean tunggu suatu kelas (hanya jika kelas sudah penuh).
     *
     * @return posisi antrean (1-based) sesuai urutan prioritas + FCFS
     */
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
                    "Kelas '" + kelas.getNama() + "' masih memiliki kursi kosong ("
                            + pesertaSaatIni + "/" + kelas.getKapasitas()
                            + "). Silakan langsung daftarkan member ke kelas."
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

    /**
     * Mengeluarkan member prioritas tertinggi dari antrean tunggu kelas tanpa mendaftarkannya.
     */
    public Optional<Member> dequeue(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        wajibAdaKelas(kelasId);
        QueuePrioritas queue = antreanPerKelas.get(kelasId.toLowerCase());
        if (queue == null || queue.kosong()) {
            return Optional.empty();
        }
        return queue.keluarkan();
    }

    /**
     * Dequeue otomatis member dengan prioritas tertinggi yang masih memenuhi syarat
     * dan langsung mendaftarkannya ke kelas jika masih ada kursi kosong.
     */
    public Optional<Member> promosikanDariAntrean(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        Kelas kelas = kelasService.cariKelas(kelasId);
        if (kelas == null) {
            return Optional.empty();
        }

        QueuePrioritas queue = antreanPerKelas.get(kelas.getId().toLowerCase());
        if (queue == null || queue.kosong()) {
            return Optional.empty();
        }

        KelasRepository repo = kelasService.getRepository();
        while (!queue.kosong() && repo.hitungPesertaKelas(kelas.getId()) < kelas.getKapasitas() && !kelas.isPenuh()) {
            Optional<Member> kandidatOpt = queue.keluarkan();
            if (!kandidatOpt.isPresent()) {
                break;
            }
            Member kandidat = kandidatOpt.get();
            if (layakDipromosikan(kelas, kandidat, repo)) {
                if (!kelas.memilikiAnggota(kandidat)) {
                    kelas.tambahAnggota(kandidat);
                }
                if (repo.tambahRelasi(kelas.getId(), kandidat.getId())) {
                    return Optional.of(kandidat);
                } else {
                    kelas.hapusAnggota(kandidat);
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Mengisi kursi kosong pada beberapa kelas sekaligus (misalnya setelah member dinonaktifkan).
     */
    public List<PromosiInfo> promosikanUntukKelas(List<Kelas> daftarKelas) {
        List<PromosiInfo> hasil = new ArrayList<>();
        if (daftarKelas == null) {
            return hasil;
        }
        for (Kelas kelas : daftarKelas) {
            if (kelas != null) {
                Optional<Member> dipromosikan = promosikanDariAntrean(kelas.getId());
                if (dipromosikan.isPresent()) {
                    hasil.add(new PromosiInfo(kelas, dipromosikan.get()));
                }
            }
        }
        return hasil;
    }

    /**
     * Menghapus member tertentu dari antrean tunggu suatu kelas.
     */
    public boolean batalkanAntrean(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");
        wajibAdaKelas(kelasId);
        QueuePrioritas queue = antreanPerKelas.get(kelasId.toLowerCase());
        if (queue == null) {
            return false;
        }
        return queue.hapusById(memberId);
    }

    /**
     * Menghapus seorang member dari semua antrean tunggu kelas (misal saat member nonaktif/dihapus).
     *
     * @return jumlah antrean kelas yang sebelumnya berisi member tersebut
     */
    public int hapusMemberDariSemuaAntrean(String idMember) {
        if (idMember == null || idMember.trim().isEmpty()) {
            return 0;
        }
        int terhapus = 0;
        for (QueuePrioritas queue : antreanPerKelas.values()) {
            if (queue.hapusById(idMember.trim())) {
                terhapus++;
            }
        }
        return terhapus;
    }

    /**
     * Menghapus seluruh antrean milik sebuah kelas (saat kelas dihapus).
     */
    public void hapusAntreanKelas(String idKelas) {
        if (idKelas == null || idKelas.trim().isEmpty()) {
            return;
        }
        QueuePrioritas queue = antreanPerKelas.remove(idKelas.trim().toLowerCase());
        if (queue != null) {
            queue.bersihkan();
        }
    }

    public QueuePrioritas getAntreanKelas(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        wajibAdaKelas(kelasId);
        return antreanPerKelas.getOrDefault(kelasId.toLowerCase(), new QueuePrioritas());
    }

    public List<NodeQueue> getDaftarAntrean(String idKelas) {
        return getAntreanKelas(idKelas).getDaftarNode();
    }

    public Optional<Member> lihatBerikutnya(String idKelas) {
        return getAntreanKelas(idKelas).lihatBerikutnya();
    }

    public int hitungUkuranAntrean(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        QueuePrioritas queue = antreanPerKelas.get(kelasId.toLowerCase());
        return queue != null ? queue.ukuran() : 0;
    }

    public int hitungTotalAntreanSemuaKelas() {
        int total = 0;
        for (QueuePrioritas queue : antreanPerKelas.values()) {
            total += queue.ukuran();
        }
        return total;
    }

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
        if (!member.isAktif()) {
            throw new IllegalStateException("Member '" + member.getNama() + "' tidak aktif.");
        }
        KelasRepository repo = kelasService.getRepository();
        if (repo.cekRelasi(kelas.getId(), member.getId())) {
            throw new IllegalArgumentException(
                    "Member '" + member.getNama() + "' sudah terdaftar di kelas '" + kelas.getNama() + "'."
            );
        }
        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan != null && repo.hitungKelasMember(member.getId()) >= kebijakan.getBatasKelas()) {
            throw new IllegalStateException(
                    "Batas kelas untuk paket " + kebijakan.getNamaPaket()
                            + " (" + kebijakan.getBatasKelas() + " kelas) sudah tercapai."
            );
        }
    }

    private boolean layakDipromosikan(Kelas kelas, Member kandidat, KelasRepository repo) {
        if (kandidat == null || !kandidat.isAktif()) {
            return false;
        }
        if (repo.cariMember(kandidat.getId()) == null) {
            return false;
        }
        if (repo.cekRelasi(kelas.getId(), kandidat.getId())) {
            return false;
        }
        KebijakanPaket kebijakan = kandidat.getKebijakanPaket();
        if (kebijakan != null && repo.hitungKelasMember(kandidat.getId()) >= kebijakan.getBatasKelas()) {
            return false;
        }
        return true;
    }

    private int hitungPosisiMember(QueuePrioritas queue, String idMember) {
        List<NodeQueue> nodes = queue.getDaftarNode();
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getData().getId().equalsIgnoreCase(idMember)) {
                return i + 1;
            }
        }
        return nodes.size();
    }

    private static String wajibIsi(String value, String namaField) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return value.trim();
    }
}
