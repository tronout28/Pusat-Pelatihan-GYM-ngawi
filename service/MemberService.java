package service;

import java.util.Objects;
import model.Interface.IRepositoryMember;
import model.Interface.KebijakanPaket;
import model.entity.Kelas;
import model.entity.Member;

public class MemberService {

    private final IRepositoryMember repositoryMember;

    public MemberService(IRepositoryMember repositoryMember) {
        this.repositoryMember = Objects.requireNonNull(repositoryMember, "Repository member tidak boleh null");
    }

    public void daftarkanMember(Member member) {
        Objects.requireNonNull(member, "Member tidak boleh null");
        validasiPaket(member);
        if (!member.isAktif()) {
            throw new IllegalArgumentException("Member yang tidak aktif tidak dapat didaftarkan");
        }
        if (repositoryMember.cariById(member.getId()).isPresent()) {
            throw new IllegalArgumentException("ID member sudah terdaftar: " + member.getId());
        }
        repositoryMember.simpan(member);
    }

    public void daftarkanKeKelas(String memberId, Kelas kelas) {
        Objects.requireNonNull(kelas, "Kelas tidak boleh null");
        Member member = repositoryMember.cariById(requireId(memberId))
                .orElseThrow(() -> new IllegalArgumentException("Member tidak ditemukan: " + memberId));

        if (!member.isAktif()) {
            throw new IllegalStateException("Member tidak aktif");
        }
        validasiPaket(member);
        if (member.terdaftarDi(kelas)) {
            throw new IllegalStateException("Member sudah terdaftar di kelas ini");
        }

        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (member.getKelasTerdaftar().size() >= kebijakan.getBatasKelas()) {
            throw new IllegalStateException("Batas kelas untuk paket " + kebijakan.getNamaPaket() + " sudah tercapai");
        }
        if (kelas.isPenuh()) {
            throw new IllegalStateException("Kapasitas kelas sudah penuh");
        }

        kelas.tambahAnggota(member);
    }

    public void nonaktifkanMember(String memberId) {
        Member member = repositoryMember.cariById(requireId(memberId))
                .orElseThrow(() -> new IllegalArgumentException("Member tidak ditemukan: " + memberId));
        member.nonaktifkan();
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
