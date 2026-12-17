package service;

import model.Interface.IRepositoryMember;
import model.Interface.KebijakanPaket;
import model.entity.Kelas;
import model.entity.Member;
import service.QueueService.PromosiInfo;

public class MemberService {

    private final IRepositoryMember repositoryMember;
    private KelasService kelasService;

    // I.S. : repositoryMember tidak null
    // F.S. : MemberService terbentuk dengan repositoryMember terpasang
    public MemberService(IRepositoryMember repositoryMember) {
        if (repositoryMember == null) {
            throw new IllegalArgumentException("Repository member tidak boleh null");
        }
        this.repositoryMember = repositoryMember;
    }

    // I.S. : service terdefinisi
    // F.S. : kelasService terpasang untuk sinkronisasi BST <-> MLL
    public void setKelasService(KelasService kelasService) {
        this.kelasService = kelasService;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan KelasService yang terhubung
    public KelasService getKelasService() {
        return kelasService;
    }

    // I.S. : member tidak null, aktif, paket valid, dan ID belum terdaftar
    // F.S. : member tersimpan ke repositoryMember (BST) dan disinkronkan ke MLL
    public void daftarkanMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member tidak boleh null");
        }
        validasiPaket(member);
        if (!member.isAktif() || member.getMasaAktifHari() <= 0) {
            throw new IllegalArgumentException("Member yang tidak aktif tidak dapat didaftarkan");
        }
        if (repositoryMember.cariById(member.getId()) != null) {
            throw new IllegalArgumentException("ID member sudah terdaftar: " + member.getId());
        }
        repositoryMember.simpan(member);
        if (kelasService != null) {
            kelasService.sinkronTambahMemberKeMll(member);
        }
    }

    // I.S. : memberId terdaftar, member aktif, kelas tidak null dan belum penuh, batas paket belum tercapai
    // F.S. : member ditambahkan ke daftar anggota kelas serta disinkronkan ke MLL jika kelasService terhubung
    public void daftarkanKeKelas(String memberId, Kelas kelas) {
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas tidak boleh null");
        }
        Member member = repositoryMember.cariById(requireId(memberId));
        if (member == null) {
            throw new IllegalArgumentException("Member tidak ditemukan: " + memberId);
        }

        if (!member.isAktif() || member.getMasaAktifHari() <= 0) {
            throw new IllegalStateException("Member tidak aktif");
        }
        validasiPaket(member);
        if (member.terdaftarDi(kelas)) {
            throw new IllegalStateException("Member sudah terdaftar di kelas ini");
        }

        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan.getBatasKelas() < Integer.MAX_VALUE
                && member.getJumlahKelasTerdaftar() >= kebijakan.getBatasKelas()) {
            throw new IllegalStateException("Batas kelas untuk paket " + kebijakan.getNamaPaket() + " sudah tercapai");
        }
        if (kelas.isPenuh()) {
            throw new IllegalStateException("Kapasitas kelas sudah penuh");
        }

        if (kelasService != null && kelasService.cariKelas(kelas.getId()) != null) {
            kelasService.sinkronTambahMemberKeMll(member);
            kelasService.daftarkanMemberKeKelas(kelas.getId(), member.getId());
        } else {
            kelas.tambahAnggota(member);
        }
    }

    // I.S. : memberId terdaftar dan tambahHari > 0
    // F.S. : masa aktif member bertambah dan status member menjadi aktif
    public void perpanjangMasaAktif(String memberId, int tambahHari) {
        Member member = repositoryMember.cariById(requireId(memberId));
        if (member == null) {
            throw new IllegalArgumentException("Member tidak ditemukan: " + memberId);
        }
        member.perpanjangMasaAktif(tambahHari);
    }

    // I.S. : memberId terdaftar dan hari > 0
    // F.S. : masa aktif berkurang; jika habis, member dinonaktifkan beserta relasi MLL/antrean dan mempromosikan antrean
    public PromosiInfo[] kurangiMasaAktif(String memberId, int hari) {
        Member member = repositoryMember.cariById(requireId(memberId));
        if (member == null) {
            throw new IllegalArgumentException("Member tidak ditemukan: " + memberId);
        }
        member.kurangiMasaAktif(hari);
        PromosiInfo[] promosi = new PromosiInfo[0];
        if (!member.isAktif() && kelasService != null) {
            promosi = kelasService.tanganiMemberNonaktif(member.getId());
        }
        return promosi;
    }

    // I.S. : memberId terdaftar
    // F.S. : member dinonaktifkan beserta seluruh relasinya
    public void nonaktifkanMember(String memberId) {
        nonaktifkanMemberDanPromosi(memberId);
    }

    // I.S. : memberId terdaftar
    // F.S. : member dinonaktifkan, relasi MLL/antrean dibersihkan, dan mengembalikan array promosi antrean
    public PromosiInfo[] nonaktifkanMemberDanPromosi(String memberId) {
        Member member = repositoryMember.cariById(requireId(memberId));
        if (member == null) {
            throw new IllegalArgumentException("Member tidak ditemukan: " + memberId);
        }
        member.nonaktifkan();
        PromosiInfo[] promosi = new PromosiInfo[0];
        if (kelasService != null) {
            promosi = kelasService.tanganiMemberNonaktif(member.getId());
        }
        return promosi;
    }

    // I.S. : member tidak null
    // F.S. : melempar IllegalArgumentException jika kebijakan paket tidak valid atau tidak sesuai tipe member
    private static void validasiPaket(Member member) {
        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan == null || kebijakan.getBatasKelas() <= 0 || !kebijakan.getNamaPaket().equals(member.getJenisPaket())) {
            throw new IllegalArgumentException("Kebijakan paket tidak sesuai dengan tipe member");
        }
    }

    // I.S. : id terdefinisi
    // F.S. : mengembalikan id ter-trim jika tidak kosong
    private static String requireId(String id) {
        if (id == null) {
            throw new IllegalArgumentException("ID member tidak boleh null");
        }
        String trimmed = id.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("ID member tidak boleh kosong");
        }
        return trimmed;
    }
}
