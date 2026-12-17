package repository;

import java.util.List;
import model.adt.mll.MLL;
import model.adt.mll.NodeChild;
import model.adt.mll.NodeParent;
import model.entity.Kelas;
import model.entity.Member;

/**
 * Repository yang membungkus ADT MLL untuk mengelola relasi many-to-many
 * antara entitas Kelas (Parent) dan Member (Child).
 */
public class KelasRepository {

    private final MLL<Kelas, Member> mll;

    public KelasRepository() {
        this.mll = new MLL<>();
    }

    public KelasRepository(MLL<Kelas, Member> mll) {
        this.mll = mll != null ? mll : new MLL<>();
    }

    public MLL<Kelas, Member> getMll() {
        return mll;
    }

    // =========================================================================
    // OPERASI INSERT (Membungkus MLL)
    // =========================================================================

    public boolean tambahKelas(Kelas kelas) {
        if (kelas == null || cariNodeKelas(kelas.getId()) != null) {
            return false;
        }
        mll.insertParentAkhir(kelas);
        return true;
    }

    public boolean tambahMember(Member member) {
        if (member == null || cariNodeMember(member.getId()) != null) {
            return false;
        }
        mll.insertChildAwal(member);
        return true;
    }

    public boolean tambahRelasi(String idKelas, String idMember) {
        NodeParent<Kelas, Member> parent = cariNodeKelas(idKelas);
        NodeChild<Member> child = cariNodeMember(idMember);
        return mll.insertRelasiAkhir(parent, child);
    }

    // =========================================================================
    // OPERASI CARI & CEK RELASI
    // =========================================================================

    public NodeParent<Kelas, Member> cariNodeKelas(String idKelas) {
        if (idKelas == null || idKelas.trim().isEmpty()) {
            return null;
        }
        String key = idKelas.trim();
        return mll.cariParentBy(k -> k.getId().equalsIgnoreCase(key));
    }

    public NodeChild<Member> cariNodeMember(String idMember) {
        if (idMember == null || idMember.trim().isEmpty()) {
            return null;
        }
        String key = idMember.trim();
        return mll.cariChildBy(m -> m.getId().equalsIgnoreCase(key));
    }

    public Kelas cariKelas(String idKelas) {
        NodeParent<Kelas, Member> node = cariNodeKelas(idKelas);
        return node != null ? node.getData() : null;
    }

    public Member cariMember(String idMember) {
        NodeChild<Member> node = cariNodeMember(idMember);
        return node != null ? node.getData() : null;
    }

    public boolean cekRelasi(String idKelas, String idMember) {
        return mll.cekRelasi(cariNodeKelas(idKelas), cariNodeMember(idMember));
    }

    // =========================================================================
    // OPERASI HAPUS
    // =========================================================================

    public boolean hapusKelas(String idKelas) {
        return mll.hapusParent(cariNodeKelas(idKelas));
    }

    public boolean hapusMember(String idMember) {
        return mll.hapusChild(cariNodeMember(idMember));
    }

    public boolean hapusRelasi(String idKelas, String idMember) {
        return mll.hapusRelasi(cariNodeKelas(idKelas), cariNodeMember(idMember));
    }

    // =========================================================================
    // QUERY & HITUNG JUMLAH
    // =========================================================================

    public List<Kelas> getSemuaKelas() {
        return mll.getAllParent();
    }

    public List<Member> getSemuaMember() {
        return mll.getAllChild();
    }

    public List<Member> getMemberDiKelas(String idKelas) {
        return mll.getChildDariParent(cariNodeKelas(idKelas));
    }

    public List<Kelas> getKelasDariMember(String idMember) {
        return mll.getParentDariChild(cariNodeMember(idMember));
    }

    public int hitungJumlahKelas() {
        return mll.hitungJumlahParent();
    }

    public int hitungJumlahMember() {
        return mll.hitungJumlahChild();
    }

    public int hitungJumlahRelasi() {
        return mll.hitungJumlahRelasi();
    }

    public int hitungPesertaKelas(String idKelas) {
        return mll.hitungJumlahChildDariParent(cariNodeKelas(idKelas));
    }

    public int hitungKelasMember(String idMember) {
        return mll.hitungJumlahParentDariChild(cariNodeMember(idMember));
    }

    // =========================================================================
    // TAMPILAN DUA ARAH
    // =========================================================================

    public String formatParentKeChild() {
        return mll.formatParentKeChild(this::formatKelas, this::formatMember);
    }

    public String formatChildKeParent() {
        return mll.formatChildKeParent(this::formatKelas, this::formatMember);
    }

    public void tampilkanDuaArah() {
        System.out.println("=== TAMPILAN PARENT -> CHILD ===");
        System.out.print(formatParentKeChild());
        System.out.println("=== TAMPILAN CHILD -> PARENT ===");
        System.out.print(formatChildKeParent());
    }

    private String formatKelas(Kelas kelas) {
        if (kelas == null) {
            return "-";
        }
        return String.format("[%s] %s (Kapasitas: %d)", kelas.getId(), kelas.getNama(), kelas.getKapasitas());
    }

    private String formatMember(Member member) {
        if (member == null) {
            return "-";
        }
        return String.format("[%s] %s (Paket: %s)", member.getId(), member.getNama(), member.getJenisPaket());
    }
}
