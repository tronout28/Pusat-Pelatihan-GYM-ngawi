package service;

import model.Interface.IRepositoryMember;
import model.Interface.KebijakanPaket;
import model.entity.Kelas;
import model.entity.Member;
import repository.KelasRepository;
import service.QueueService.HasilPendaftaran;
import service.QueueService.PromosiInfo;

/**
 * Service untuk mengelola data kelas gym, relasi member-kelas melalui KelasRepository (MLL),
 * serta fitur jadwal kelas per hari untuk seorang member.
 */
public class KelasService {

    public static final String[] DAFTAR_HARI = {
            "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    };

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
            if (kelas == null) {
                throw new IllegalArgumentException("Kelas tidak boleh null");
            }
            this.kelas = kelas;
            this.hari = hari;
            this.jam = jam;
            this.instruktur = instruktur;
        }

        // I.S. : objek InfoJadwal terdefinisi
        // F.S. : mengembalikan entitas Kelas
        public Kelas getKelas() {
            return kelas;
        }

        // I.S. : objek InfoJadwal terdefinisi
        // F.S. : mengembalikan hari pelaksanaan kelas
        public String getHari() {
            return hari;
        }

        // I.S. : objek InfoJadwal terdefinisi
        // F.S. : mengembalikan jam pelaksanaan kelas
        public String getJam() {
            return jam;
        }

        // I.S. : objek InfoJadwal terdefinisi
        // F.S. : mengembalikan nama instruktur kelas
        public String getInstruktur() {
            return instruktur;
        }

        // I.S. : objek InfoJadwal terdefinisi
        // F.S. : mengembalikan representasi teks InfoJadwal
        @Override
        public String toString() {
            return String.format("[%s] %s | %s, %s | Instruktur: %s | Kapasitas: %d",
                    kelas.getId(), kelas.getNama(), hari, jam, instruktur, kelas.getKapasitas());
        }
    }

    /**
     * Pengelompokan daftar InfoJadwal untuk satu hari tertentu dalam jadwal mingguan.
     */
    public static class JadwalHarian {
        private final String hari;
        private final InfoJadwal[] daftarKelas;

        // I.S. : hari dan daftarKelas terdefinisi
        // F.S. : objek JadwalHarian terbentuk
        public JadwalHarian(String hari, InfoJadwal[] daftarKelas) {
            this.hari = hari;
            this.daftarKelas = daftarKelas != null ? daftarKelas : new InfoJadwal[0];
        }

        // I.S. : objek JadwalHarian terdefinisi
        // F.S. : mengembalikan nama hari
        public String getHari() {
            return hari;
        }

        // I.S. : objek JadwalHarian terdefinisi
        // F.S. : mengembalikan array InfoJadwal pada hari tersebut
        public InfoJadwal[] getDaftarKelas() {
            return daftarKelas;
        }
    }

    private static class NodeJadwal {
        private final String kelasKey;
        private InfoJadwal info;
        private NodeJadwal next;

        // I.S. : kelasKey dan info terdefinisi
        // F.S. : NodeJadwal terbentuk
        NodeJadwal(String kelasKey, InfoJadwal info) {
            this.kelasKey = kelasKey;
            this.info = info;
            this.next = null;
        }
    }

    private final KelasRepository repository;
    private NodeJadwal headJadwal;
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
        this.headJadwal = null;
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
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas tidak boleh null");
        }
        String hariNormal = normalisasiHari(hari);
        String jamNormal = wajibIsi(jam, "Jam Kelas");
        String namaInstruktur = wajibIsi(instruktur, "Instruktur");
        if (repository.cariKelas(kelas.getId()) != null) {
            throw new IllegalArgumentException("ID Kelas '" + kelas.getId() + "' sudah terdaftar.");
        }
        return simpanKelasDenganJadwal(kelas, hariNormal, jamNormal, namaInstruktur);
    }

    // I.S. : kelas, hariNormal, jamNormal, instruktur terdefinisi
    // F.S. : kelas tersimpan ke MLL dan InfoJadwal dicatat ke daftar jadwal
    private InfoJadwal simpanKelasDenganJadwal(Kelas kelas, String hariNormal, String jamNormal, String instruktur) {
        repository.tambahKelas(kelas);
        InfoJadwal info = new InfoJadwal(kelas, hariNormal, jamNormal, instruktur);
        simpanAtauPerbaruiJadwal(kelas.getId().toLowerCase(), info);
        return info;
    }

    // I.S. : key dan info terdefinisi
    // F.S. : node jadwal dengan key diperbarui atau ditambahkan jika belum ada
    private void simpanAtauPerbaruiJadwal(String key, InfoJadwal info) {
        NodeJadwal curr = headJadwal;
        boolean ditemukan = false;
        while (curr != null && !ditemukan) {
            if (curr.kelasKey.equals(key)) {
                curr.info = info;
                ditemukan = true;
            } else {
                curr = curr.next;
            }
        }
        if (!ditemukan) {
            NodeJadwal baru = new NodeJadwal(key, info);
            baru.next = headJadwal;
            headJadwal = baru;
        }
    }

    // I.S. : key terdefinisi
    // F.S. : mengembalikan InfoJadwal dari daftar jadwal atau null jika tidak ada
    private InfoJadwal cariJadwalNode(String key) {
        NodeJadwal curr = headJadwal;
        InfoJadwal hasil = null;
        while (curr != null && hasil == null) {
            if (curr.kelasKey.equals(key)) {
                hasil = curr.info;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. : key terdefinisi
    // F.S. : node jadwal dengan key dihapus jika ditemukan
    private void hapusJadwalNode(String key) {
        NodeJadwal prev = null;
        NodeJadwal curr = headJadwal;
        boolean terhapus = false;
        while (curr != null && !terhapus) {
            if (curr.kelasKey.equals(key)) {
                if (prev == null) {
                    headJadwal = curr.next;
                } else {
                    prev.next = curr.next;
                }
                curr.next = null;
                terhapus = true;
            } else {
                prev = curr;
                curr = curr.next;
            }
        }
    }

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan Kelas sesuai idKelas atau null jika tidak ditemukan
    public Kelas cariKelas(String idKelas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        return repository.cariKelas(id);
    }

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan InfoJadwal milik kelas (dari daftar jadwal atau atribut Kelas)
    public InfoJadwal getInfoJadwal(String idKelas) {
        String id = wajibIsi(idKelas, "ID Kelas");
        InfoJadwal info = cariJadwalNode(id.toLowerCase());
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
        Member[] anggotaLama = kelas.getAnggota();
        for (int i = 0; i < anggotaLama.length; i++) {
            kelas.hapusAnggota(anggotaLama[i]);
        }
        hapusJadwalNode(kelas.getId().toLowerCase());
        if (queueService != null) {
            queueService.hapusAntreanKelas(kelas.getId());
        }
        return repository.hapusKelas(id);
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan array seluruh kelas terurut berdasarkan ID kelas
    public Kelas[] getSemuaKelas() {
        Kelas[] sumber = repository.getSemuaKelas();
        Kelas[] daftar = new Kelas[sumber.length];
        for (int i = 0; i < sumber.length; i++) {
            daftar[i] = sumber[i];
        }
        urutkanKelasById(daftar);
        return daftar;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan array InfoJadwal seluruh kelas terurut berdasarkan ID kelas
    public InfoJadwal[] getSemuaInfoJadwal() {
        Kelas[] daftar = getSemuaKelas();
        InfoJadwal[] hasil = new InfoJadwal[daftar.length];
        for (int i = 0; i < daftar.length; i++) {
            hasil[i] = getInfoJadwal(daftar[i].getId());
        }
        return hasil;
    }

    // I.S. : hari valid (Senin..Minggu)
    // F.S. : mengembalikan array kelas pada hari tersebut terurut berdasarkan jam
    public InfoJadwal[] getKelasPerHari(String hari) {
        String hariNormal = normalisasiHari(hari);
        Kelas[] semua = getSemuaKelas();
        InfoJadwal[] sementara = new InfoJadwal[semua.length];
        int jumlah = 0;
        for (int i = 0; i < semua.length; i++) {
            InfoJadwal info = getInfoJadwal(semua[i].getId());
            if (info != null && info.getHari().equalsIgnoreCase(hariNormal)) {
                sementara[jumlah] = info;
                jumlah++;
            }
        }
        InfoJadwal[] hasil = potongArrayInfoJadwal(sementara, jumlah);
        urutkanJadwalByJam(hasil);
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

        Member memberBaru = Member.buatSesuaiPaket(id, nama, paket);
        repository.tambahMember(memberBaru);
        sinkronTambahMemberKeBst(memberBaru);
        return memberBaru;
    }

    // I.S. : member tidak null dan belum terdaftar
    // F.S. : member ditambahkan ke MLL (sebagai Parent) dan disinkronkan ke BST
    public Member tambahMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member tidak boleh null");
        }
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

    // I.S. : member tidak null
    // F.S. : member ditambahkan ke BST bila belum terdaftar
    private void sinkronTambahMemberKeBst(Member member) {
        if (memberRepository != null && memberRepository.cariById(member.getId()) == null) {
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
    public PromosiInfo[] hapusMemberDanPromosi(String idMember) {
        String id = wajibIsi(idMember, "ID Member");
        Member member = repository.cariMember(id);
        if (member == null) {
            throw new IllegalArgumentException("Member dengan ID '" + id + "' tidak ditemukan.");
        }
        Kelas[] kelasTerkait = kumpulkanKelasMember(member);
        member.nonaktifkan();
        if (queueService != null) {
            queueService.hapusMemberDariSemuaAntrean(member.getId());
        }
        repository.hapusMember(member.getId());
        if (memberRepository != null) {
            memberRepository.hapusById(member.getId());
        }
        PromosiInfo[] promosi = new PromosiInfo[0];
        if (queueService != null) {
            promosi = queueService.promosikanUntukKelas(kelasTerkait);
        }
        return promosi;
    }

    // I.S. : idMember tidak kosong
    // F.S. : relasi MLL dan antrean milik member nonaktif dibersihkan dan kursi kosong dipromosikan
    public PromosiInfo[] tanganiMemberNonaktif(String idMember) {
        String id = wajibIsi(idMember, "ID Member");
        Member member = repository.cariMember(id);
        PromosiInfo[] promosi = new PromosiInfo[0];
        if (member == null) {
            if (queueService != null) {
                queueService.hapusMemberDariSemuaAntrean(id);
            }
        } else {
            Kelas[] kelasTerkait = kumpulkanKelasMember(member);
            for (int i = 0; i < kelasTerkait.length; i++) {
                Kelas kelas = kelasTerkait[i];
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

    // I.S. : member tidak null
    // F.S. : mengembalikan array unik gabungan kelas dari MLL dan entitas Member
    private Kelas[] kumpulkanKelasMember(Member member) {
        Kelas[] dariMll = repository.getKelasDariMember(member.getId());
        Kelas[] dariEntity = member.getKelasTerdaftar();
        Kelas[] gabungan = new Kelas[dariMll.length + dariEntity.length];
        int jumlah = 0;
        for (int i = 0; i < dariMll.length; i++) {
            if (!sudahAdaKelas(gabungan, jumlah, dariMll[i])) {
                gabungan[jumlah] = dariMll[i];
                jumlah++;
            }
        }
        for (int i = 0; i < dariEntity.length; i++) {
            if (!sudahAdaKelas(gabungan, jumlah, dariEntity[i])) {
                gabungan[jumlah] = dariEntity[i];
                jumlah++;
            }
        }
        Kelas[] hasil = new Kelas[jumlah];
        for (int i = 0; i < jumlah; i++) {
            hasil[i] = gabungan[i];
        }
        return hasil;
    }

    // I.S. : array, batas, dan target terdefinisi
    // F.S. : mengembalikan true jika target ber-ID sama sudah ada di array[0..batas-1]
    private boolean sudahAdaKelas(Kelas[] array, int batas, Kelas target) {
        boolean ada = false;
        int i = 0;
        while (i < batas && !ada) {
            if (array[i] != null && array[i].getId().equalsIgnoreCase(target.getId())) {
                ada = true;
            } else {
                i++;
            }
        }
        return ada;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan array seluruh Member pada MLL
    public Member[] getSemuaMember() {
        return repository.getSemuaMember();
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
    // F.S. : relasi dihapus dan mengembalikan member hasil promosi antrean (null jika tidak ada)
    public Member batalkanPendaftaranDanPromosi(String idKelas, String idMember) {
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

        Member pengganti = null;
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
    // F.S. : mengembalikan array Member yang terdaftar pada kelas
    public Member[] getPesertaKelas(String idKelas) {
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
    // F.S. : mengembalikan array InfoJadwal kelas member pada hari tersebut terurut jam
    public InfoJadwal[] getJadwalMemberPerHari(String idMember, String hari) {
        String memberId = wajibIsi(idMember, "ID Member");
        if (repository.cariMember(memberId) == null) {
            throw new IllegalArgumentException("Member dengan ID '" + memberId + "' tidak ditemukan.");
        }
        String hariNormal = normalisasiHari(hari);

        Kelas[] semuaKelasMember = repository.getKelasDariMember(memberId);
        InfoJadwal[] sementara = new InfoJadwal[semuaKelasMember.length];
        int jumlah = 0;
        for (int i = 0; i < semuaKelasMember.length; i++) {
            InfoJadwal info = getInfoJadwal(semuaKelasMember[i].getId());
            if (info != null && info.getHari().equalsIgnoreCase(hariNormal)) {
                sementara[jumlah] = info;
                jumlah++;
            }
        }
        InfoJadwal[] jadwalHari = potongArrayInfoJadwal(sementara, jumlah);
        urutkanJadwalByJam(jadwalHari);
        return jadwalHari;
    }

    // I.S. : idMember terdaftar
    // F.S. : mengembalikan array JadwalHarian (Senin..Minggu) member terurut jam
    public JadwalHarian[] getJadwalMingguanMember(String idMember) {
        String memberId = wajibIsi(idMember, "ID Member");
        if (repository.cariMember(memberId) == null) {
            throw new IllegalArgumentException("Member dengan ID '" + memberId + "' tidak ditemukan.");
        }

        Kelas[] kelasMember = repository.getKelasDariMember(memberId);
        JadwalHarian[] mingguan = new JadwalHarian[DAFTAR_HARI.length];
        for (int h = 0; h < DAFTAR_HARI.length; h++) {
            String namaHari = DAFTAR_HARI[h];
            InfoJadwal[] sementara = new InfoJadwal[kelasMember.length];
            int jumlah = 0;
            for (int k = 0; k < kelasMember.length; k++) {
                InfoJadwal info = getInfoJadwal(kelasMember[k].getId());
                if (info != null && info.getHari().equalsIgnoreCase(namaHari)) {
                    sementara[jumlah] = info;
                    jumlah++;
                }
            }
            InfoJadwal[] harian = potongArrayInfoJadwal(sementara, jumlah);
            urutkanJadwalByJam(harian);
            mingguan[h] = new JadwalHarian(namaHari, harian);
        }
        return mingguan;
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
    // HELPER SORTING & VALIDASI
    // =========================================================================

    // I.S. : daftar tidak null
    // F.S. : elemen daftar terurut menaik berdasarkan ID kelas (case-insensitive)
    private static void urutkanKelasById(Kelas[] daftar) {
        for (int i = 0; i < daftar.length - 1; i++) {
            for (int j = 0; j < daftar.length - 1 - i; j++) {
                if (daftar[j].getId().compareToIgnoreCase(daftar[j + 1].getId()) > 0) {
                    Kelas temp = daftar[j];
                    daftar[j] = daftar[j + 1];
                    daftar[j + 1] = temp;
                }
            }
        }
    }

    // I.S. : daftar tidak null
    // F.S. : elemen daftar terurut menaik berdasarkan jam kelas
    private static void urutkanJadwalByJam(InfoJadwal[] daftar) {
        for (int i = 0; i < daftar.length - 1; i++) {
            for (int j = 0; j < daftar.length - 1 - i; j++) {
                if (daftar[j].getJam().compareToIgnoreCase(daftar[j + 1].getJam()) > 0) {
                    InfoJadwal temp = daftar[j];
                    daftar[j] = daftar[j + 1];
                    daftar[j + 1] = temp;
                }
            }
        }
    }

    // I.S. : sumber terdefinisi dan 0 <= jumlah <= sumber.length
    // F.S. : mengembalikan array baru berukuran jumlah berisi salinan elemen awal sumber
    private static InfoJadwal[] potongArrayInfoJadwal(InfoJadwal[] sumber, int jumlah) {
        InfoJadwal[] hasil = new InfoJadwal[jumlah];
        for (int i = 0; i < jumlah; i++) {
            hasil[i] = sumber[i];
        }
        return hasil;
    }

    // I.S. : hari tidak kosong
    // F.S. : mengembalikan nama hari baku (Senin..Minggu), atau melempar IllegalArgumentException
    public static String normalisasiHari(String hari) {
        String input = wajibIsi(hari, "Hari");
        String hasil = null;
        int i = 0;
        while (i < DAFTAR_HARI.length && hasil == null) {
            if (DAFTAR_HARI[i].equalsIgnoreCase(input)) {
                hasil = DAFTAR_HARI[i];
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

    // I.S. : value dan namaField terdefinisi
    // F.S. : mengembalikan teks ter-trim jika tidak kosong
    private static String wajibIsi(String value, String namaField) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return value.trim();
    }
}
