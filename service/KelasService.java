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

        // I.S. : kelas tidak null, hari, jam, instruktur terdefinisi
        // F.S. : objek InfoJadwal terbentuk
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

    // I.S. : -
    // F.S. : KelasService terbentuk dengan repository baru dan data awal terisi
    public KelasService() {
        this(new KelasRepository(), true);
    }

    // I.S. : repository boleh null
    // F.S. : KelasService terbentuk tanpa seed data awal
    public KelasService(KelasRepository repository) {
        this(repository, false);
    }

    // I.S. : repository boleh null, seedDataAwal terdefinisi
    // F.S. : KelasService terbentuk dan terisi data awal jika seedDataAwal true
    public KelasService(KelasRepository repository, boolean seedDataAwal) {
        this.repository = repository != null ? repository : new KelasRepository();
        if (seedDataAwal) {
            inisialisasiDataAwal();
        }
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan KelasRepository yang digunakan
    public KelasRepository getRepository() {
        return repository;
    }

    // I.S. : service terdefinisi
    // F.S. : queueService terpasang pada KelasService
    public void setQueueService(QueueService queueService) {
        this.queueService = queueService;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan QueueService yang terhubung
    public QueueService getQueueService() {
        return queueService;
    }

    // I.S. : service terdefinisi
    // F.S. : memberRepository terpasang untuk sinkronisasi MLL <-> BST
    public void setMemberRepository(IRepositoryMember memberRepository) {
        this.memberRepository = memberRepository;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan memberRepository yang terhubung
    public IRepositoryMember getMemberRepository() {
        return memberRepository;
    }

    // I.S. : service terdefinisi dan repository siap diisi
    // F.S. : data awal kelas, member, dan relasi pendaftaran terisi ke MLL dan BST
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
    // MANAJEMEN DATA KELAS (CHILD)
    // =========================================================================

    // I.S. : data kelas valid dan idKelas belum terdaftar
    // F.S. : entitas Kelas dibuat dengan atribut jadwal dan ditambahkan ke MLL sebagai Child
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

        Kelas kelasBaru = new Kelas(id, nama, hariNormal, jamNormal, namaInstruktur, kapasitas);
        return simpanKelasDenganJadwal(kelasBaru, hariNormal, jamNormal, namaInstruktur);
    }

    // I.S. : kelas tidak null dan belum terdaftar di MLL
    // F.S. : kelas ditambahkan ke MLL sebagai Child dan jadwalnya dicatat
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

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan Kelas sesuai idKelas atau null jika tidak ditemukan
    public Kelas cariKelas(String idKelas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        return repository.cariKelas(id);
    }

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan InfoJadwal milik kelas (dari map jadwal atau atribut Kelas)
    public InfoJadwal getInfoJadwal(String idKelas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        InfoJadwal info = jadwalByIdKelas.get(id.toLowerCase());
        if (info != null) {
            return info;
        }
        Kelas kelas = repository.cariKelas(id);
        if (kelas != null) {
            info = new InfoJadwal(kelas, kelas.getHari(), kelas.getJam(), kelas.getInstruktur());
        }
        return info;
    }

    // I.S. : idKelas terdaftar di repository
    // F.S. : kelas, relasi anggotanya, dan antreannya dihapus dari MLL serta entitas Member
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

    // I.S. : service terdefinisi
    // F.S. : mengembalikan daftar seluruh kelas terurut berdasarkan ID kelas
    public List<Kelas> getSemuaKelas() {
        List<Kelas> daftar = new ArrayList<>(repository.getSemuaKelas());
        daftar.sort(Comparator.comparing(Kelas::getId, String.CASE_INSENSITIVE_ORDER));
        return daftar;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan daftar InfoJadwal seluruh kelas terurut berdasarkan ID kelas
    public List<InfoJadwal> getSemuaInfoJadwal() {
        List<InfoJadwal> hasil = new ArrayList<>();
        for (Kelas kelas : getSemuaKelas()) {
            hasil.add(getInfoJadwal(kelas.getId()));
        }
        return hasil;
    }

    // I.S. : hari valid (Senin..Minggu)
    // F.S. : mengembalikan daftar kelas pada hari tersebut terurut berdasarkan jam
    public List<InfoJadwal> getKelasPerHari(String hari) {
        String hariNormal = normalisasiHari(hari);
        List<InfoJadwal> hasil = new ArrayList<>();
        for (Kelas kelas : getSemuaKelas()) {
            InfoJadwal info = getInfoJadwal(kelas.getId());
            if (info != null && info.getHari().equalsIgnoreCase(hariNormal)) {
                hasil.add(info);
            }
        }
        hasil.sort(Comparator.comparing(InfoJadwal::getJam));
        return hasil;
    }

    // =========================================================================
    // MANAJEMEN DATA MEMBER (PARENT)
    // =========================================================================

    // I.S. : data member valid dan idMember belum terdaftar
    // F.S. : member baru ditambahkan ke MLL (sebagai Parent) dan disinkronkan ke BST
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

    // I.S. : member tidak null dan belum terdaftar
    // F.S. : member ditambahkan ke MLL (sebagai Parent) dan disinkronkan ke BST
    public Member tambahMember(Member member) {
        Objects.requireNonNull(member, "Member tidak boleh null");
        if (repository.cariMember(member.getId()) != null) {
            throw new IllegalArgumentException("ID Member '" + member.getId() + "' sudah terdaftar.");
        }
        repository.tambahMember(member);
        sinkronTambahMemberKeBst(member);
        return member;
    }

    // I.S. : member terdefinisi
    // F.S. : member disinkronkan ke MLL tanpa memicu insert ulang ke BST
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

    // I.S. : idMember tidak kosong
    // F.S. : mengembalikan Member atau null jika tidak ditemukan
    public Member cariMember(String idMember) {
        String id = wajibIsi(idMember, "ID Member");
        return repository.cariMember(id);
    }

    // I.S. : idMember terdaftar
    // F.S. : member dihapus beserta relasinya dan antrean kelas dipromosikan
    public boolean hapusMember(String idMember) {
        hapusMemberDanPromosi(idMember);
        return true;
    }

    // I.S. : idMember terdaftar
    // F.S. : member dihapus dari MLL, BST, dan antrean; kursi kosong diisi otomatis dari antrean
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
        List<PromosiInfo> promosi = new ArrayList<>();
        if (queueService != null) {
            promosi = queueService.promosikanUntukKelas(kelasTerkait);
        }
        return promosi;
    }

    // I.S. : idMember tidak kosong
    // F.S. : relasi MLL dan antrean milik member nonaktif dibersihkan dan kursi kosong dipromosikan
    public List<PromosiInfo> tanganiMemberNonaktif(String idMember) {
        String id = wajibIsi(idMember, "ID Member");
        Member member = repository.cariMember(id);
        List<PromosiInfo> promosi = new ArrayList<>();
        if (member == null) {
            if (queueService != null) {
                queueService.hapusMemberDariSemuaAntrean(id);
            }
        } else {
            List<Kelas> kelasTerkait = kumpulkanKelasMember(member);
            for (Kelas kelas : kelasTerkait) {
                repository.hapusRelasi(kelas.getId(), member.getId());
                kelas.hapusAnggota(member);
            }
            if (queueService != null) {
                queueService.hapusMemberDariSemuaAntrean(member.getId());
                promosi = queueService.promosikanUntukKelas(kelasTerkait);
            }
        }
        return promosi;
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

    // I.S. : service terdefinisi
    // F.S. : mengembalikan daftar seluruh Member pada MLL
    public List<Member> getSemuaMember() {
        return repository.getSemuaMember();
    }

    private Member buatMemberSesuaiPaket(String id, String nama, String tipePaket) {
        Member hasil = null;
        if ("Reguler".equalsIgnoreCase(tipePaket)) {
            hasil = new MemberReguler(id, nama);
        } else if ("VIP".equalsIgnoreCase(tipePaket)) {
            hasil = new MemberVIP(id, nama);
        } else if ("Premium".equalsIgnoreCase(tipePaket)) {
            hasil = new MemberPremium(id, nama);
        } else {
            throw new IllegalArgumentException(
                    "Tipe paket '" + tipePaket + "' tidak valid. Gunakan: Reguler, VIP, atau Premium."
            );
        }
        return hasil;
    }

    // =========================================================================
    // MANAJEMEN RELASI MEMBER (PARENT) <-> KELAS (CHILD)
    // =========================================================================

    // I.S. : idKelas dan idMember valid, member aktif, belum penuh, dan belum melebihi batas paket
    // F.S. : relasi Member -> Kelas tercatat di MLL dan entitas Kelas/Member tersinkron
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
        if (!member.isAktif() || member.getMasaAktifHari() <= 0) {
            throw new IllegalStateException("Member '" + member.getNama() + "' tidak aktif.");
        }
        if (repository.cekRelasi(kelasId, memberId)) {
            throw new IllegalArgumentException(
                    "Member '" + member.getNama() + "' sudah terdaftar di kelas '" + kelas.getNama() + "'."
            );
        }

        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan != null
                && kebijakan.getBatasKelas() < Integer.MAX_VALUE
                && repository.hitungKelasMember(memberId) >= kebijakan.getBatasKelas()) {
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

    // I.S. : idKelas dan idMember valid
    // F.S. : member terdaftar langsung ke kelas atau masuk antrean prioritas jika penuh
    public HasilPendaftaran daftarkanAtauAntre(String idKelas, String idMember) {
        HasilPendaftaran hasil;
        if (queueService != null) {
            hasil = queueService.daftarkanAtauAntre(idKelas, idMember);
        } else {
            daftarkanMemberKeKelas(idKelas, idMember);
            hasil = new HasilPendaftaran(true, 0, cariKelas(idKelas), cariMember(idMember));
        }
        return hasil;
    }

    // I.S. : idKelas dan idMember terdaftar dan saling berelasi
    // F.S. : pendaftaran dibatalkan dan antrean teratas dipromosikan jika tersedia
    public void batalkanPendaftaran(String idKelas, String idMember) {
        batalkanPendaftaranDanPromosi(idKelas, idMember);
    }

    // I.S. : idKelas dan idMember terdaftar dan saling berelasi
    // F.S. : relasi dihapus dan mengembalikan Optional berisi member hasil promosi antrean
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

        Optional<Member> pengganti = Optional.empty();
        if (queueService != null) {
            pengganti = queueService.promosikanDariAntrean(kelas.getId());
        }
        return pengganti;
    }

    // I.S. : idKelas dan idMember tidak kosong
    // F.S. : mengembalikan true jika member terdaftar di kelas tersebut
    public boolean cekMemberTerdaftarDiKelas(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");
        return repository.cekRelasi(kelasId, memberId);
    }

    // I.S. : idKelas terdaftar
    // F.S. : mengembalikan daftar Member yang terdaftar pada kelas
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

    // I.S. : idMember terdaftar dan hari valid (Senin..Minggu)
    // F.S. : mengembalikan daftar InfoJadwal kelas member pada hari tersebut terurut jam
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

    // I.S. : idMember terdaftar
    // F.S. : mengembalikan peta jadwal mingguan (Senin..Minggu) member terurut jam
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

    // I.S. : service terdefinisi
    // F.S. : mengembalikan jumlah kelas di MLL
    public int hitungJumlahKelas() {
        return repository.hitungJumlahKelas();
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan jumlah member di MLL
    public int hitungJumlahMember() {
        return repository.hitungJumlahMember();
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan jumlah relasi di MLL
    public int hitungJumlahRelasi() {
        return repository.hitungJumlahRelasi();
    }

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan jumlah peserta pada kelas
    public int hitungPesertaKelas(String idKelas) {
        return repository.hitungPesertaKelas(wajibIsi(idKelas, "ID Kelas"));
    }

    // I.S. : idMember tidak kosong
    // F.S. : mengembalikan jumlah kelas yang diikuti member
    public int hitungKelasMember(String idMember) {
        return repository.hitungKelasMember(wajibIsi(idMember, "ID Member"));
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan format teks relasi Member (Parent) -> Kelas (Child)
    public String formatTampilanDuaArahMemberKeKelas() {
        return repository.formatParentKeChild();
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan format teks relasi Kelas (Child) -> Member (Parent)
    public String formatTampilanDuaArahKelasKeMember() {
        return repository.formatChildKeParent();
    }

    // =========================================================================
    // HELPER VALIDASI
    // =========================================================================

    // I.S. : hari tidak kosong
    // F.S. : mengembalikan nama hari baku (Senin..Minggu), atau melempar IllegalArgumentException
    public static String normalisasiHari(String hari) {
        String input = wajibIsi(hari, "Hari");
        String hasil = null;
        int i = 0;
        while (i < DAFTAR_HARI.size() && hasil == null) {
            if (DAFTAR_HARI.get(i).equalsIgnoreCase(input)) {
                hasil = DAFTAR_HARI.get(i);
            } else {
                i++;
            }
        }
        if (hasil == null) {
            throw new IllegalArgumentException(
                    "Hari '" + input + "' tidak valid. Gunakan: Senin, Selasa, Rabu, Kamis, Jumat, Sabtu, atau Minggu."
            );
        }
        return hasil;
    }

    private static String wajibIsi(String value, String namaField) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return value.trim();
    }
}
