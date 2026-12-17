package repository;

import model.adt.mll.MLL;
import model.adt.mll.NodeChild;
import model.adt.mll.NodeParent;
import model.entity.Kelas;
import model.entity.Member;

/**
 * Repository yang membungkus ADT MLL-01 untuk mengelola relasi many-to-many
 * sesuai spesifikasi Topik 10:
 * - Parent: Member (insert di akhir list parent)
 * - Child : Kelas (insert di awal list child)
 * - Relasi: List relasi di dalam parent (Member) menunjuk ke Kelas (insert di akhir)
 */
public class KelasRepository {

    private final MLL<Member, Kelas> mll;

    // I.S. : -
    // F.S. : KelasRepository terbentuk membungkus MLL<Member, Kelas> baru yang kosong
    public KelasRepository() {
        this.mll = new MLL<>();
    }

    // I.S. : mll boleh terdefinisi atau null
    // F.S. : KelasRepository terbentuk membungkus mll yang diberikan (atau MLL baru jika null)
    public KelasRepository(MLL<Member, Kelas> mll) {
        this.mll = mll != null ? mll : new MLL<>();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan objek MLL<Member, Kelas> yang dibungkus
    public MLL<Member, Kelas> getMll() {
        return mll;
    }

    // =========================================================================
    // OPERASI INSERT (Parent=Member di akhir, Child=Kelas di awal, Relasi di akhir)
    // =========================================================================

    // I.S. : repository terdefinisi, kelas boleh null
    // F.S. : kelas ditambahkan sebagai Child di awal list jika belum terdaftar
    public boolean tambahKelas(Kelas kelas) {
        boolean berhasil = false;
        if (kelas != null && cariNodeKelas(kelas.getId()) == null) {
            mll.insertChildAwal(kelas);
            berhasil = true;
        }
        return berhasil;
    }

    // I.S. : repository terdefinisi, member boleh null
    // F.S. : member ditambahkan sebagai Parent di akhir list jika belum terdaftar
    public boolean tambahMember(Member member) {
        boolean berhasil = false;
        if (member != null && cariNodeMember(member.getId()) == null) {
            mll.insertParentAkhir(member);
            berhasil = true;
        }
        return berhasil;
    }

    // I.S. : repository terdefinisi, idKelas dan idMember terdefinisi
    // F.S. : relasi ditambahkan di akhir daftar relasi milik Member (Parent) menunjuk ke Kelas (Child)
    public boolean tambahRelasi(String idKelas, String idMember) {
        NodeParent<Member, Kelas> parent = cariNodeMember(idMember);
        NodeChild<Kelas> child = cariNodeKelas(idKelas);
        return mll.insertRelasiAkhir(parent, child);
    }

    // =========================================================================
    // OPERASI CARI & CEK RELASI
    // =========================================================================

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan NodeParent<Member, Kelas> untuk idMember atau null jika tidak ditemukan
    public NodeParent<Member, Kelas> cariNodeMember(String idMember) {
        NodeParent<Member, Kelas> hasil = null;
        if (idMember != null && !idMember.trim().isEmpty()) {
            String key = idMember.trim();
            hasil = mll.cariParentBy(m -> m.getId().equalsIgnoreCase(key));
        }
        return hasil;
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan NodeChild<Kelas> untuk idKelas atau null jika tidak ditemukan
    public NodeChild<Kelas> cariNodeKelas(String idKelas) {
        NodeChild<Kelas> hasil = null;
        if (idKelas != null && !idKelas.trim().isEmpty()) {
            String key = idKelas.trim();
            hasil = mll.cariChildBy(k -> k.getId().equalsIgnoreCase(key));
        }
        return hasil;
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan entitas Kelas sesuai idKelas atau null jika tidak ditemukan
    public Kelas cariKelas(String idKelas) {
        NodeChild<Kelas> node = cariNodeKelas(idKelas);
        return node != null ? node.getData() : null;
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan entitas Member sesuai idMember atau null jika tidak ditemukan
    public Member cariMember(String idMember) {
        NodeParent<Member, Kelas> node = cariNodeMember(idMember);
        return node != null ? node.getData() : null;
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan true jika Member (Parent) berelasi dengan Kelas (Child)
    public boolean cekRelasi(String idKelas, String idMember) {
        return mll.cekRelasi(cariNodeMember(idMember), cariNodeKelas(idKelas));
    }

    // =========================================================================
    // OPERASI HAPUS
    // =========================================================================

    // I.S. : repository terdefinisi
    // F.S. : Kelas (Child) beserta seluruh relasi dari Member yang menunjuknya terhapus
    public boolean hapusKelas(String idKelas) {
        return mll.hapusChild(cariNodeKelas(idKelas));
    }

    // I.S. : repository terdefinisi
    // F.S. : Member (Parent) beserta seluruh relasi kelasnya terhapus
    public boolean hapusMember(String idMember) {
        return mll.hapusParent(cariNodeMember(idMember));
    }

    // I.S. : repository terdefinisi
    // F.S. : relasi antara Member (Parent) dan Kelas (Child) terhapus jika ada
    public boolean hapusRelasi(String idKelas, String idMember) {
        return mll.hapusRelasi(cariNodeMember(idMember), cariNodeKelas(idKelas));
    }

    // =========================================================================
    // QUERY & HITUNG JUMLAH
    // =========================================================================

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan array seluruh Kelas (Child) di MLL
    public Kelas[] getSemuaKelas() {
        return keArrayKelas(mll.getAllChild());
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan array seluruh Member (Parent) di MLL
    public Member[] getSemuaMember() {
        return keArrayMember(mll.getAllParent());
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan array Member (Parent) yang mengikuti Kelas (Child)
    public Member[] getMemberDiKelas(String idKelas) {
        return keArrayMember(mll.getParentDariChild(cariNodeKelas(idKelas)));
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan array Kelas (Child) yang diikuti Member (Parent)
    public Kelas[] getKelasDariMember(String idMember) {
        return keArrayKelas(mll.getChildDariParent(cariNodeMember(idMember)));
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan jumlah Kelas (Child)
    public int hitungJumlahKelas() {
        return mll.hitungJumlahChild();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan jumlah Member (Parent)
    public int hitungJumlahMember() {
        return mll.hitungJumlahParent();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan total seluruh relasi Member-Kelas
    public int hitungJumlahRelasi() {
        return mll.hitungJumlahRelasi();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan jumlah peserta (Parent) pada suatu Kelas (Child)
    public int hitungPesertaKelas(String idKelas) {
        return mll.hitungJumlahParentDariChild(cariNodeKelas(idKelas));
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan jumlah Kelas (Child) yang diikuti suatu Member (Parent)
    public int hitungKelasMember(String idMember) {
        return mll.hitungJumlahChildDariParent(cariNodeMember(idMember));
    }

    // =========================================================================
    // TAMPILAN DUA ARAH
    // =========================================================================

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan teks relasi arah Parent (Member) -> Child (Kelas)
    public String formatParentKeChild() {
        return mll.formatParentKeChild(this::formatMember, this::formatKelas);
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan teks relasi arah Child (Kelas) -> Parent (Member)
    public String formatChildKeParent() {
        return mll.formatChildKeParent(this::formatMember, this::formatKelas);
    }

    // I.S. : repository terdefinisi
    // F.S. : menampilkan relasi dua arah Member <-> Kelas ke konsol
    public void tampilkanDuaArah() {
        System.out.println("=== TAMPILAN PARENT (MEMBER) -> CHILD (KELAS) ===");
        System.out.print(formatParentKeChild());
        System.out.println("=== TAMPILAN CHILD (KELAS) -> PARENT (MEMBER) ===");
        System.out.print(formatChildKeParent());
    }

    // I.S. : raw berisi objek Kelas (tidak null)
    // F.S. : mengembalikan array bertipe Kelas[] dengan elemen yang sama
    private Kelas[] keArrayKelas(Object[] raw) {
        Kelas[] hasil = new Kelas[raw.length];
        for (int i = 0; i < raw.length; i++) {
            hasil[i] = (Kelas) raw[i];
        }
        return hasil;
    }

    // I.S. : raw berisi objek Member (tidak null)
    // F.S. : mengembalikan array bertipe Member[] dengan elemen yang sama
    private Member[] keArrayMember(Object[] raw) {
        Member[] hasil = new Member[raw.length];
        for (int i = 0; i < raw.length; i++) {
            hasil[i] = (Member) raw[i];
        }
        return hasil;
    }

    // I.S. : kelas boleh null
    // F.S. : mengembalikan representasi ringkas kelas dalam format teks
    private String formatKelas(Kelas kelas) {
        String hasil = "-";
        if (kelas != null) {
            hasil = String.format("[%s] %s (%s, %s | Instruktur: %s | Kapasitas: %d)",
                    kelas.getId(), kelas.getNama(), kelas.getHari(),
                    kelas.getJam(), kelas.getInstruktur(), kelas.getKapasitas());
        }
        return hasil;
    }

    // I.S. : member boleh null
    // F.S. : mengembalikan representasi ringkas member dalam format teks
    private String formatMember(Member member) {
        String hasil = "-";
        if (member != null) {
            String status = member.isAktif() ? "AKTIF" : "NONAKTIF";
            hasil = String.format("[%s] %s (Paket: %s, %s, Masa Aktif: %d hari)",
                    member.getId(), member.getNama(), member.getJenisPaket(),
                    status, member.getMasaAktifHari());
        }
        return hasil;
    }
}
