package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
        this.repositoryMember = Objects.requireNonNull(repositoryMember, "Repository member tidak boleh null");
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
        Objects.requireNonNull(member, "Member tidak boleh null");
        validasiPaket(member);
        if (!member.isAktif() || member.getMasaAktifHari() <= 0) {
            throw new IllegalArgumentException("Member yang tidak aktif tidak dapat didaftarkan");
        }
        if (repositoryMember.cariById(member.getId()).isPresent()) {
            throw new IllegalArgumentException("ID member sudah terdaftar: " + member.getId());
        }
        repositoryMember.simpan(member);
        if (kelasService != null) {
            kelasService.sinkronTambahMemberKeMll(member);
        }
    }

    // I.S. : memberId terdaftar, member aktif, kelas tidak null dan belum penuh, batas paket belum tercapai
    // F.S. : member ditambahkan ke daftar anggota kelas
    public void daftarkanKeKelas(String memberId, Kelas kelas) {
        Objects.requireNonNull(kelas, "Kelas tidak boleh null");
        Member member = repositoryMember.cariById(requireId(memberId))
                .orElseThrow(() -> new IllegalArgumentException("Member tidak ditemukan: " + memberId));

        if (!member.isAktif() || member.getMasaAktifHari() <= 0) {
            throw new IllegalStateException("Member tidak aktif");
        }
        validasiPaket(member);
        if (member.terdaftarDi(kelas)) {
            throw new IllegalStateException("Member sudah terdaftar di kelas ini");
        }

        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan.getBatasKelas() < Integer.MAX_VALUE
                && member.getKelasTerdaftar().size() >= kebijakan.getBatasKelas()) {
            throw new IllegalStateException("Batas kelas untuk paket " + kebijakan.getNamaPaket() + " sudah tercapai");
        }
        if (kelas.isPenuh()) {
            throw new IllegalStateException("Kapasitas kelas sudah penuh");
        }

        kelas.tambahAnggota(member);
    }

    // I.S. : memberId terdaftar
    // F.S. : member dinonaktifkan beserta seluruh relasinya
    public void nonaktifkanMember(String memberId) {
        nonaktifkanMemberDanPromosi(memberId);
    }

    // I.S. : memberId terdaftar
    // F.S. : member dinonaktifkan, relasi MLL/antrean dibersihkan, dan mengembalikan daftar promosi antrean
    public List<PromosiInfo> nonaktifkanMemberDanPromosi(String memberId) {
        Member member = repositoryMember.cariById(requireId(memberId))
                .orElseThrow(() -> new IllegalArgumentException("Member tidak ditemukan: " + memberId));
        member.nonaktifkan();
        List<PromosiInfo> promosi = new ArrayList<>();
        if (kelasService != null) {
            promosi = kelasService.tanganiMemberNonaktif(member.getId());
        }
        return promosi;
    }

    private static void validasiPaket(Member member) {
        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan.getBatasKelas() <= 0 || !kebijakan.getNamaPaket().equals(member.getJenisPaket())) {
            throw new IllegalArgumentException("Kebijakan paket tidak sesuai dengan tipe member");
        }
    }

    private static String requireId(String id) {
        Objects.requireNonNull(id, "ID member tidak boleh null");
        if (id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID member tidak boleh kosong");
        }
        return id.trim();
    }
}
