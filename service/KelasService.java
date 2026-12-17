package service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import model.Interface.IRepositoryMember;
import model.Interface.KebijakanPaket;
import model.entity.Kelas;
import model.entity.Member;
import model.entity.MemberPremium;
import model.entity.MemberReguler;
import model.entity.MemberVIP;
import repository.KelasRepository;
import repository.MemberRepository;
import service.QueueService.HasilPendaftaran;
import service.QueueService.PromosiInfo;

/**
 * Service untuk mengelola data kelas gym, relasi member-kelas melalui KelasRepository (MLL),
 * serta fitur jadwal kelas per hari untuk seorang member.
 */
public class KelasService {

    public static final List<String> DAFTAR_HARI = Arrays.asList(
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    );

    /**
     * Metadata jadwal untuk sebuah entitas Kelas (hari, jam, dan instruktur).
     */
    public static class InfoJadwal {
        private final Kelas kelas;
        private final String hari;
        private final String jam;
        private final String instruktur;

        public InfoJadwal(Kelas kelas, String hari, String jam, String instruktur) {
            this.kelas = Objects.requireNonNull(kelas, "Kelas tidak boleh null");
            this.hari = hari;
            this.jam = jam;
            this.instruktur = instruktur;
        }

        public Kelas getKelas() {
            return kelas;
        }

        public String getHari() {
            return hari;
        }

        public String getJam() {
            return jam;
        }

        public String getInstruktur() {
            return instruktur;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s | %s, %s | Instruktur: %s | Kapasitas: %d",
                    kelas.getId(), kelas.getNama(), hari, jam, instruktur, kelas.getKapasitas());
        }
    }

    private final KelasRepository repository;
    private final Map<String, InfoJadwal> jadwalByIdKelas = new HashMap<>();
    private QueueService queueService;
    private IRepositoryMember memberRepository;

    public KelasService() {
        this(new KelasRepository(), true);
    }

    public KelasService(KelasRepository repository) {
        this(repository, false);
    }

    public KelasService(KelasRepository repository, boolean seedDataAwal) {
        this.repository = repository != null ? repository : new KelasRepository();
        if (seedDataAwal) {
            inisialisasiDataAwal();
        }
    }

    public KelasRepository getRepository() {
        return repository;
    }

    public void setQueueService(QueueService queueService) {
        this.queueService = queueService;
    }

    public QueueService getQueueService() {
        return queueService;
    }

    public void setMemberRepository(IRepositoryMember memberRepository) {
        this.memberRepository = memberRepository;
    }

    public IRepositoryMember getMemberRepository() {
        return memberRepository;
    }

    /**
     * Mengisi data awal kelas dan contoh member untuk Pusat Pelatihan GYM Ngawi.
     */
    public void inisialisasiDataAwal() {
        tambahKelas("KLS01", "Yoga Morning", "Senin", "07:00 - 08:00", "Coach Sari", 15);
        tambahKelas("KLS02", "HIIT Cardio", "Senin", "17:00 - 18:00", "Coach Budi", 20);
        tambahKelas("KLS03", "Body Pump", "Selasa", "18:30 - 19:30", "Coach Dimas", 18);
        tambahKelas("KLS04", "Zumba Fitness", "Rabu", "16:30 - 17:30", "Coach Rina", 25);
        tambahKelas("KLS05", "Core & Pilates", "Kamis", "08:00 - 09:00", "Coach Sari", 15);
        tambahKelas("KLS06", "Spinning Class", "Jumat", "17:30 - 18:30", "Coach Budi", 20);
        tambahKelas("KLS07", "CrossFit Functional", "Sabtu", "09:00 - 10:30", "Coach Dimas", 16);
        tambahKelas("KLS08", "Stretch & Recovery", "Minggu", "08:00 - 09:00", "Coach Rina", 20);

        tambahMember("MBR01", "Andi Pratama", "VIP");
        tambahMember("MBR02", "Bela Kusuma", "Premium");
        tambahMember("MBR03", "Cahyo Nugroho", "Reguler");

        daftarkanMemberKeKelas("KLS01", "MBR01");
        daftarkanMemberKeKelas("KLS02", "MBR01");
        daftarkanMemberKeKelas("KLS04", "MBR01");
        daftarkanMemberKeKelas("KLS01", "MBR02");
        daftarkanMemberKeKelas("KLS03", "MBR02");
        daftarkanMemberKeKelas("KLS06", "MBR03");
    }

    // =========================================================================
    // MANAJEMEN DATA KELAS (PARENT)
    // =========================================================================

    public InfoJadwal tambahKelas(String idKelas, String namaKelas, String hari, String jam,
                                  String instruktur, int kapasitas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        String nama = wajibIsi(namaKelas, "Nama Kelas");
        String hariNormal = normalisasiHari(hari);
        String jamNormal = wajibIsi(jam, "Jam Kelas");
        String namaInstruktur = wajibIsi(instruktur, "Instruktur");
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas kelas harus lebih dari 0.");
        }
        if (repository.cariKelas(id) != null) {
            throw new IllegalArgumentException("ID Kelas '" + id + "' sudah terdaftar.");
        }

        Kelas kelasBaru = new Kelas(id, nama, kapasitas);
        return simpanKelasDenganJadwal(kelasBaru, hariNormal, jamNormal, namaInstruktur);
    }

    public InfoJadwal tambahKelas(Kelas kelas, String hari, String jam, String instruktur) {
        Objects.requireNonNull(kelas, "Kelas tidak boleh null");
        String hariNormal = normalisasiHari(hari);
        String jamNormal = wajibIsi(jam, "Jam Kelas");
        String namaInstruktur = wajibIsi(instruktur, "Instruktur");
        if (repository.cariKelas(kelas.getId()) != null) {
            throw new IllegalArgumentException("ID Kelas '" + kelas.getId() + "' sudah terdaftar.");
        }
        return simpanKelasDenganJadwal(kelas, hariNormal, jamNormal, namaInstruktur);
    }

    private InfoJadwal simpanKelasDenganJadwal(Kelas kelas, String hariNormal, String jamNormal, String instruktur) {
        repository.tambahKelas(kelas);
        InfoJadwal info = new InfoJadwal(kelas, hariNormal, jamNormal, instruktur);
        jadwalByIdKelas.put(kelas.getId().toLowerCase(), info);
        return info;
    }

    public Kelas cariKelas(String idKelas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        return repository.cariKelas(id);
    }

    public InfoJadwal getInfoJadwal(String idKelas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        InfoJadwal info = jadwalByIdKelas.get(id.toLowerCase());
        if (info != null) {
            return info;
        }
        Kelas kelas = repository.cariKelas(id);
        return kelas != null ? new InfoJadwal(kelas, "-", "-", "-") : null;
    }

    public boolean hapusKelas(String idKelas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        Kelas kelas = repository.cariKelas(id);
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas dengan ID '" + id + "' tidak ditemukan.");
        }
        for (Member anggota : new ArrayList<>(kelas.getAnggota())) {
            kelas.hapusAnggota(anggota);
        }
        jadwalByIdKelas.remove(kelas.getId().toLowerCase());
        if (queueService != null) {
            queueService.hapusAntreanKelas(kelas.getId());
        }
        return repository.hapusKelas(id);
    }

    public List<Kelas> getSemuaKelas() {
        return repository.getSemuaKelas();
    }

    public List<InfoJadwal> getSemuaInfoJadwal() {
        List<InfoJadwal> hasil = new ArrayList<>();
        for (Kelas kelas : repository.getSemuaKelas()) {
            hasil.add(getInfoJadwal(kelas.getId()));
        }
        return hasil;
    }

    public List<InfoJadwal> getKelasPerHari(String hari) {
        String hariNormal = normalisasiHari(hari);
        List<InfoJadwal> hasil = new ArrayList<>();
        for (Kelas kelas : repository.getSemuaKelas()) {
            InfoJadwal info = getInfoJadwal(kelas.getId());
            if (info != null && info.getHari().equalsIgnoreCase(hariNormal)) {
                hasil.add(info);
            }
        }
        hasil.sort(Comparator.comparing(InfoJadwal::getJam));
        return hasil;
    }

    // =========================================================================
    // MANAJEMEN DATA MEMBER (CHILD)
    // =========================================================================

    public Member tambahMember(String idMember, String namaMember, String tipePaket) {
        String id = wajibIsi(idMember, "ID Member");
        String nama = wajibIsi(namaMember, "Nama Member");
        String paket = wajibIsi(tipePaket, "Tipe Paket");
        if (repository.cariMember(id) != null) {
            throw new IllegalArgumentException("ID Member '" + id + "' sudah terdaftar.");
        }

        Member memberBaru = buatMemberSesuaiPaket(id, nama, paket);
        repository.tambahMember(memberBaru);
        sinkronTambahMemberKeBst(memberBaru);
        return memberBaru;
    }

    public Member tambahMember(Member member) {
        Objects.requireNonNull(member, "Member tidak boleh null");
        if (repository.cariMember(member.getId()) != null) {
            throw new IllegalArgumentException("ID Member '" + member.getId() + "' sudah terdaftar.");
        }
        repository.tambahMember(member);
        sinkronTambahMemberKeBst(member);
        return member;
    }

    /**
     * Sinkronisasi internal: menambahkan member dari BST ke MLL tanpa memicu balik ke BST.
     */
    public void sinkronTambahMemberKeMll(Member member) {
        if (member != null && repository.cariMember(member.getId()) == null) {
            repository.tambahMember(member);
        }
    }

    private void sinkronTambahMemberKeBst(Member member) {
        if (memberRepository != null && !memberRepository.cariById(member.getId()).isPresent()) {
            memberRepository.simpan(member);
        }
    }

    public Member cariMember(String idMember) {
        String id = wajibIsi(idMember, "ID Member");
        return repository.cariMember(id);
    }

    public boolean hapusMember(String idMember) {
        hapusMemberDanPromosi(idMember);
        return true;
    }

    /**
     * Menghapus member dari MLL, BST, antrean tunggu, dan mempromosikan member antrean
     * ke kelas-kelas yang ditinggalkan.
     */
    public List<PromosiInfo> hapusMemberDanPromosi(String idMember) {
        String id = wajibIsi(idMember, "ID Member");
        Member member = repository.cariMember(id);
        if (member == null) {
            throw new IllegalArgumentException("Member dengan ID '" + id + "' tidak ditemukan.");
        }
        List<Kelas> kelasTerkait = kumpulkanKelasMember(member);
        member.nonaktifkan();
        if (queueService != null) {
            queueService.hapusMemberDariSemuaAntrean(member.getId());
        }
        repository.hapusMember(member.getId());
        if (memberRepository instanceof MemberRepository) {
            ((MemberRepository) memberRepository).hapusById(member.getId());
        }
        if (queueService != null) {
            return queueService.promosikanUntukKelas(kelasTerkait);
        }
        return new ArrayList<>();
    }

    /**
     * Menangani penonaktifan member: menghapus relasi MLL, menghapus dari antrean tunggu,
     * dan otomatis melakukan dequeue dari antrean untuk setiap kursi kelas yang kosong.
     */
    public List<PromosiInfo> tanganiMemberNonaktif(String idMember) {
        String id = wajibIsi(idMember, "ID Member");
        Member member = repository.cariMember(id);
        if (member == null) {
            if (queueService != null) {
                queueService.hapusMemberDariSemuaAntrean(id);
            }
            return new ArrayList<>();
        }
        List<Kelas> kelasTerkait = kumpulkanKelasMember(member);
        for (Kelas kelas : kelasTerkait) {
            repository.hapusRelasi(kelas.getId(), member.getId());
            kelas.hapusAnggota(member);
        }
        if (queueService != null) {
            queueService.hapusMemberDariSemuaAntrean(member.getId());
            return queueService.promosikanUntukKelas(kelasTerkait);
        }
        return new ArrayList<>();
    }

    private List<Kelas> kumpulkanKelasMember(Member member) {
        Map<String, Kelas> unik = new LinkedHashMap<>();
        for (Kelas k : repository.getKelasDariMember(member.getId())) {
            unik.put(k.getId().toLowerCase(), k);
        }
        for (Kelas k : member.getKelasTerdaftar()) {
            unik.putIfAbsent(k.getId().toLowerCase(), k);
        }
        return new ArrayList<>(unik.values());
    }

    public List<Member> getSemuaMember() {
        return repository.getSemuaMember();
    }

    private Member buatMemberSesuaiPaket(String id, String nama, String tipePaket) {
        if ("Reguler".equalsIgnoreCase(tipePaket)) {
            return new MemberReguler(id, nama);
        }
        if ("VIP".equalsIgnoreCase(tipePaket)) {
            return new MemberVIP(id, nama);
        }
        if ("Premium".equalsIgnoreCase(tipePaket)) {
            return new MemberPremium(id, nama);
        }
        throw new IllegalArgumentException(
                "Tipe paket '" + tipePaket + "' tidak valid. Gunakan: Reguler, VIP, atau Premium."
        );
    }

    // =========================================================================
    // MANAJEMEN RELASI KELAS <-> MEMBER
    // =========================================================================

    public void daftarkanMemberKeKelas(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");

        Kelas kelas = repository.cariKelas(kelasId);
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas dengan ID '" + kelasId + "' tidak ditemukan.");
        }
        Member member = repository.cariMember(memberId);
        if (member == null) {
            throw new IllegalArgumentException("Member dengan ID '" + memberId + "' tidak ditemukan.");
        }
        if (!member.isAktif()) {
            throw new IllegalStateException("Member '" + member.getNama() + "' tidak aktif.");
        }
        if (repository.cekRelasi(kelasId, memberId)) {
            throw new IllegalArgumentException(
                    "Member '" + member.getNama() + "' sudah terdaftar di kelas '" + kelas.getNama() + "'."
            );
        }

        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan != null && repository.hitungKelasMember(memberId) >= kebijakan.getBatasKelas()) {
            throw new IllegalStateException(
                    "Batas kelas untuk paket " + kebijakan.getNamaPaket()
                            + " (" + kebijakan.getBatasKelas() + " kelas) sudah tercapai."
            );
        }

        int pesertaSaatIni = repository.hitungPesertaKelas(kelasId);
        if (pesertaSaatIni >= kelas.getKapasitas() || kelas.isPenuh()) {
            throw new IllegalArgumentException(
                    "Kelas '" + kelas.getNama() + "' sudah penuh (" + pesertaSaatIni + "/" + kelas.getKapasitas() + ")."
            );
        }

        if (!kelas.memilikiAnggota(member)) {
            kelas.tambahAnggota(member);
        }
        boolean berhasil = repository.tambahRelasi(kelasId, memberId);
        if (!berhasil) {
            kelas.hapusAnggota(member);
            throw new IllegalStateException("Gagal mendaftarkan member ke kelas.");
        }
    }

    public HasilPendaftaran daftarkanAtauAntre(String idKelas, String idMember) {
        if (queueService != null) {
            return queueService.daftarkanAtauAntre(idKelas, idMember);
        }
        daftarkanMemberKeKelas(idKelas, idMember);
        return new HasilPendaftaran(true, 0, cariKelas(idKelas), cariMember(idMember));
    }

    public void batalkanPendaftaran(String idKelas, String idMember) {
        batalkanPendaftaranDanPromosi(idKelas, idMember);
    }

    public Optional<Member> batalkanPendaftaranDanPromosi(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");

        Kelas kelas = repository.cariKelas(kelasId);
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas dengan ID '" + kelasId + "' tidak ditemukan.");
        }
        Member member = repository.cariMember(memberId);
        if (member == null) {
            throw new IllegalArgumentException("Member dengan ID '" + memberId + "' tidak ditemukan.");
        }
        if (!repository.cekRelasi(kelasId, memberId)) {
            throw new IllegalArgumentException(
                    "Member '" + memberId + "' belum terdaftar pada kelas '" + kelasId + "'."
            );
        }

        repository.hapusRelasi(kelasId, memberId);
        kelas.hapusAnggota(member);

        if (queueService != null) {
            return queueService.promosikanDariAntrean(kelas.getId());
        }
        return Optional.empty();
    }

    public boolean cekMemberTerdaftarDiKelas(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");
        return repository.cekRelasi(kelasId, memberId);
    }

    public List<Member> getPesertaKelas(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        if (repository.cariKelas(kelasId) == null) {
            throw new IllegalArgumentException("Kelas dengan ID '" + kelasId + "' tidak ditemukan.");
        }
        return repository.getMemberDiKelas(kelasId);
    }

    // =========================================================================
    // FITUR JADWAL KELAS PER HARI UNTUK SEORANG MEMBER
    // =========================================================================

    /**
     * Mengambil daftar kelas yang diikuti seorang member pada hari tertentu,
     * terurut berdasarkan jam kelas.
     */
    public List<InfoJadwal> getJadwalMemberPerHari(String idMember, String hari) {
        String memberId = wajibIsi(idMember, "ID Member");
        if (repository.cariMember(memberId) == null) {
            throw new IllegalArgumentException("Member dengan ID '" + memberId + "' tidak ditemukan.");
        }
        String hariNormal = normalisasiHari(hari);

        List<Kelas> semuaKelasMember = repository.getKelasDariMember(memberId);
        List<InfoJadwal> jadwalHari = new ArrayList<>();
        for (Kelas kelas : semuaKelasMember) {
            InfoJadwal info = getInfoJadwal(kelas.getId());
            if (info != null && info.getHari().equalsIgnoreCase(hariNormal)) {
                jadwalHari.add(info);
            }
        }
        jadwalHari.sort(Comparator.comparing(InfoJadwal::getJam));
        return jadwalHari;
    }

    /**
     * Mengambil rekap jadwal kelas seorang member per hari dalam satu minggu (Senin - Minggu).
     */
    public Map<String, List<InfoJadwal>> getJadwalMingguanMember(String idMember) {
        String memberId = wajibIsi(idMember, "ID Member");
        if (repository.cariMember(memberId) == null) {
            throw new IllegalArgumentException("Member dengan ID '" + memberId + "' tidak ditemukan.");
        }

        Map<String, List<InfoJadwal>> jadwalMingguan = new LinkedHashMap<>();
        for (String hari : DAFTAR_HARI) {
            jadwalMingguan.put(hari, new ArrayList<>());
        }

        for (Kelas kelas : repository.getKelasDariMember(memberId)) {
            InfoJadwal info = getInfoJadwal(kelas.getId());
            if (info != null && jadwalMingguan.containsKey(info.getHari())) {
                jadwalMingguan.get(info.getHari()).add(info);
            }
        }

        for (List<InfoJadwal> listHarian : jadwalMingguan.values()) {
            listHarian.sort(Comparator.comparing(InfoJadwal::getJam));
        }
        return jadwalMingguan;
    }

    // =========================================================================
    // STATISTIK & TAMPILAN DUA ARAH
    // =========================================================================

    public int hitungJumlahKelas() {
        return repository.hitungJumlahKelas();
    }

    public int hitungJumlahMember() {
        return repository.hitungJumlahMember();
    }

    public int hitungJumlahRelasi() {
        return repository.hitungJumlahRelasi();
    }

    public int hitungPesertaKelas(String idKelas) {
        return repository.hitungPesertaKelas(wajibIsi(idKelas, "ID Kelas"));
    }

    public int hitungKelasMember(String idMember) {
        return repository.hitungKelasMember(wajibIsi(idMember, "ID Member"));
    }

    public String formatTampilanDuaArahKelasKeMember() {
        return repository.formatParentKeChild();
    }

    public String formatTampilanDuaArahMemberKeKelas() {
        return repository.formatChildKeParent();
    }

    // =========================================================================
    // HELPER VALIDASI
    // =========================================================================

    public static String normalisasiHari(String hari) {
        String input = wajibIsi(hari, "Hari");
        for (String valid : DAFTAR_HARI) {
            if (valid.equalsIgnoreCase(input)) {
                return valid;
            }
        }
        throw new IllegalArgumentException(
                "Hari '" + input + "' tidak valid. Gunakan: Senin, Selasa, Rabu, Kamis, Jumat, Sabtu, atau Minggu."
        );
    }

    private static String wajibIsi(String value, String namaField) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return value.trim();
    }
}
