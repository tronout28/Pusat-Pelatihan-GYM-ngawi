import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import model.Interface.IAntrean;
import model.Interface.IRepositoryMember;
import model.entity.Kelas;
import model.entity.Member;
import model.entity.MemberReguler;
import service.MemberService;

public class Main {

    public static void main(String[] args) {
        IRepositoryMember repositoryMember = new InMemoryMemberRepository();
        IAntrean antrean = new InMemoryAntrean();
        MemberService memberService = new MemberService(repositoryMember);

        Member contohMember = new MemberReguler("M001", "Contoh Member");
        Kelas contohKelas = new Kelas("K001", "Kebugaran Dasar", 20);
        memberService.daftarkanMember(contohMember);
        memberService.daftarkanKeKelas(contohMember.getId(), contohKelas);
        antrean.masukkan(contohMember);

        System.out.println("Member terdaftar: " + repositoryMember.ambilSemua().size());
        System.out.println("Peserta kelas " + contohKelas.getNama() + ": " + contohKelas.getJumlahAnggota());
        System.out.println("Antrean: " + antrean.ukuran());
    }

    private static final class InMemoryMemberRepository implements IRepositoryMember {

        private final Map<String, Member> membersById = new HashMap<>();

        @Override
        public void simpan(Member member) {
            Objects.requireNonNull(member, "Member tidak boleh null");
            if (membersById.putIfAbsent(member.getId(), member) != null) {
                throw new IllegalArgumentException("ID member sudah terdaftar: " + member.getId());
            }
        }

        @Override
        public Optional<Member> cariById(String id) {
            return Optional.ofNullable(membersById.get(id));
        }

        @Override
        public List<Member> ambilSemua() {
            return new ArrayList<>(membersById.values());
        }
    }

    private static final class InMemoryAntrean implements IAntrean {

        private final ArrayDeque<Member> members = new ArrayDeque<>();

        @Override
        public void masukkan(Member member) {
            members.addLast(Objects.requireNonNull(member, "Member tidak boleh null"));
        }

        @Override
        public Optional<Member> keluarkan() {
            return Optional.ofNullable(members.pollFirst());
        }

        @Override
        public Optional<Member> lihatBerikutnya() {
            return Optional.ofNullable(members.peekFirst());
        }

        @Override
        public boolean kosong() {
            return members.isEmpty();
        }

        @Override
        public int ukuran() {
            return members.size();
        }
    }
}