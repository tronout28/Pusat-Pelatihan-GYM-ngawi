package model.adt.mll;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Implementasi ADT Multi-Linked List (MLL) tipe many-to-many dengan list relasi.
 * - Insert parent dilakukan di akhir (insertLast).
 * - Insert child dilakukan di awal (insertFirst).
 * - Insert relasi dilakukan di akhir (insertLast) pada daftar relasi milik parent.
 *
 * @param <P> tipe data pada list parent
 * @param <C> tipe data pada list child
 */
public class MLL<P, C> {
    private NodeParent<P, C> firstParent;
    private NodeChild<C> firstChild;

    public MLL() {
        this.firstParent = null;
        this.firstChild = null;
    }

    public boolean isEmptyParent() {
        return firstParent == null;
    }

    public boolean isEmptyChild() {
        return firstChild == null;
    }

    public NodeParent<P, C> getFirstParent() {
        return firstParent;
    }

    public NodeChild<C> getFirstChild() {
        return firstChild;
    }

    // =========================================================================
    // OPERASI INSERT (Parent di akhir, Child di awal, Relasi di akhir)
    // =========================================================================

    /**
     * Menambahkan node parent baru di akhir list parent.
     */
    public NodeParent<P, C> insertParentAkhir(P data) {
        NodeParent<P, C> newNode = new NodeParent<>(data);
        if (firstParent == null) {
            firstParent = newNode;
        } else {
            NodeParent<P, C> curr = firstParent;
            while (curr.getNext() != null) {
                curr = curr.getNext();
            }
            curr.setNext(newNode);
        }
        return newNode;
    }

    /**
     * Menambahkan node child baru di awal list child.
     */
    public NodeChild<C> insertChildAwal(C data) {
        NodeChild<C> newNode = new NodeChild<>(data);
        newNode.setNext(firstChild);
        firstChild = newNode;
        return newNode;
    }

    /**
     * Menambahkan relasi antara parent dan child di akhir daftar relasi milik parent.
     *
     * @return true jika relasi berhasil ditambahkan, false jika node tidak valid/tidak ada/duplikat
     */
    public boolean insertRelasiAkhir(NodeParent<P, C> parent, NodeChild<C> child) {
        if (!containsParent(parent) || !containsChild(child)) {
            return false;
        }
        if (cekRelasi(parent, child)) {
            return false;
        }

        NodeRelasi<P, C> newRelasi = new NodeRelasi<>(parent, child);
        if (parent.getFirstRelasi() == null) {
            parent.setFirstRelasi(newRelasi);
        } else {
            NodeRelasi<P, C> curr = parent.getFirstRelasi();
            while (curr.getNext() != null) {
                curr = curr.getNext();
            }
            curr.setNext(newRelasi);
        }
        return true;
    }

    /**
     * Menambahkan relasi berdasarkan data parent dan child di akhir daftar relasi.
     */
    public boolean insertRelasiAkhir(P parentData, C childData) {
        return insertRelasiAkhir(cariParent(parentData), cariChild(childData));
    }

    // =========================================================================
    // OPERASI CARI & CEK RELASI
    // =========================================================================

    public NodeParent<P, C> cariParent(P data) {
        return cariParentBy(item -> Objects.equals(item, data));
    }

    public NodeParent<P, C> cariParentBy(Predicate<P> predicate) {
        if (predicate == null) {
            return null;
        }
        NodeParent<P, C> curr = firstParent;
        while (curr != null) {
            if (predicate.test(curr.getData())) {
                return curr;
            }
            curr = curr.getNext();
        }
        return null;
    }

    public NodeChild<C> cariChild(C data) {
        return cariChildBy(item -> Objects.equals(item, data));
    }

    public NodeChild<C> cariChildBy(Predicate<C> predicate) {
        if (predicate == null) {
            return null;
        }
        NodeChild<C> curr = firstChild;
        while (curr != null) {
            if (predicate.test(curr.getData())) {
                return curr;
            }
            curr = curr.getNext();
        }
        return null;
    }

    public NodeRelasi<P, C> cariRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        if (parent == null || child == null) {
            return null;
        }
        NodeRelasi<P, C> curr = parent.getFirstRelasi();
        while (curr != null) {
            if (curr.getChild() == child) {
                return curr;
            }
            curr = curr.getNext();
        }
        return null;
    }

    public boolean cekRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        return cariRelasi(parent, child) != null;
    }

    public boolean cekRelasi(P parentData, C childData) {
        return cekRelasi(cariParent(parentData), cariChild(childData));
    }

    private boolean containsParent(NodeParent<P, C> target) {
        if (target == null) {
            return false;
        }
        NodeParent<P, C> curr = firstParent;
        while (curr != null) {
            if (curr == target) {
                return true;
            }
            curr = curr.getNext();
        }
        return false;
    }

    private boolean containsChild(NodeChild<C> target) {
        if (target == null) {
            return false;
        }
        NodeChild<C> curr = firstChild;
        while (curr != null) {
            if (curr == target) {
                return true;
            }
            curr = curr.getNext();
        }
        return false;
    }

    // =========================================================================
    // OPERASI HAPUS (Parent, Child, Relasi)
    // =========================================================================

    /**
     * Menghapus relasi spesifik antara parent dan child.
     */
    public boolean hapusRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        if (parent == null || child == null || parent.getFirstRelasi() == null) {
            return false;
        }

        NodeRelasi<P, C> prev = null;
        NodeRelasi<P, C> curr = parent.getFirstRelasi();
        while (curr != null) {
            if (curr.getChild() == child) {
                if (prev == null) {
                    parent.setFirstRelasi(curr.getNext());
                } else {
                    prev.setNext(curr.getNext());
                }
                curr.setNext(null);
                curr.setParent(null);
                curr.setChild(null);
                return true;
            }
            prev = curr;
            curr = curr.getNext();
        }
        return false;
    }

    public boolean hapusRelasi(P parentData, C childData) {
        return hapusRelasi(cariParent(parentData), cariChild(childData));
    }

    /**
     * Menghapus node parent beserta seluruh relasi yang dimilikinya.
     */
    public boolean hapusParent(NodeParent<P, C> target) {
        if (target == null || firstParent == null) {
            return false;
        }

        NodeParent<P, C> prev = null;
        NodeParent<P, C> curr = firstParent;
        while (curr != null) {
            if (curr == target) {
                clearRelasiParent(curr);
                if (prev == null) {
                    firstParent = curr.getNext();
                } else {
                    prev.setNext(curr.getNext());
                }
                curr.setNext(null);
                return true;
            }
            prev = curr;
            curr = curr.getNext();
        }
        return false;
    }

    public boolean hapusParent(P data) {
        return hapusParent(cariParent(data));
    }

    public boolean hapusParentBy(Predicate<P> predicate) {
        return hapusParent(cariParentBy(predicate));
    }

    private void clearRelasiParent(NodeParent<P, C> parent) {
        NodeRelasi<P, C> rel = parent.getFirstRelasi();
        while (rel != null) {
            NodeRelasi<P, C> nextRel = rel.getNext();
            rel.setNext(null);
            rel.setParent(null);
            rel.setChild(null);
            rel = nextRel;
        }
        parent.setFirstRelasi(null);
    }

    /**
     * Menghapus node child beserta seluruh relasi di setiap parent yang menunjuk ke child tersebut.
     */
    public boolean hapusChild(NodeChild<C> target) {
        if (target == null || firstChild == null) {
            return false;
        }

        NodeChild<C> prev = null;
        NodeChild<C> curr = firstChild;
        while (curr != null) {
            if (curr == target) {
                NodeParent<P, C> p = firstParent;
                while (p != null) {
                    hapusSemuaRelasiKeChild(p, target);
                    p = p.getNext();
                }
                if (prev == null) {
                    firstChild = curr.getNext();
                } else {
                    prev.setNext(curr.getNext());
                }
                curr.setNext(null);
                return true;
            }
            prev = curr;
            curr = curr.getNext();
        }
        return false;
    }

    public boolean hapusChild(C data) {
        return hapusChild(cariChild(data));
    }

    public boolean hapusChildBy(Predicate<C> predicate) {
        return hapusChild(cariChildBy(predicate));
    }

    private void hapusSemuaRelasiKeChild(NodeParent<P, C> parent, NodeChild<C> targetChild) {
        NodeRelasi<P, C> prev = null;
        NodeRelasi<P, C> curr = parent.getFirstRelasi();
        while (curr != null) {
            NodeRelasi<P, C> nextRel = curr.getNext();
            if (curr.getChild() == targetChild) {
                if (prev == null) {
                    parent.setFirstRelasi(nextRel);
                } else {
                    prev.setNext(nextRel);
                }
                curr.setNext(null);
                curr.setParent(null);
                curr.setChild(null);
            } else {
                prev = curr;
            }
            curr = nextRel;
        }
    }

    // =========================================================================
    // OPERASI HITUNG JUMLAH
    // =========================================================================

    public int hitungJumlahParent() {
        int count = 0;
        NodeParent<P, C> curr = firstParent;
        while (curr != null) {
            count++;
            curr = curr.getNext();
        }
        return count;
    }

    public int hitungJumlahChild() {
        int count = 0;
        NodeChild<C> curr = firstChild;
        while (curr != null) {
            count++;
            curr = curr.getNext();
        }
        return count;
    }

    public int hitungJumlahRelasi() {
        int count = 0;
        NodeParent<P, C> p = firstParent;
        while (p != null) {
            count += hitungJumlahChildDariParent(p);
            p = p.getNext();
        }
        return count;
    }

    public int hitungJumlahChildDariParent(NodeParent<P, C> parent) {
        if (parent == null) {
            return 0;
        }
        int count = 0;
        NodeRelasi<P, C> rel = parent.getFirstRelasi();
        while (rel != null) {
            count++;
            rel = rel.getNext();
        }
        return count;
    }

    public int hitungJumlahParentDariChild(NodeChild<C> child) {
        if (child == null) {
            return 0;
        }
        int count = 0;
        NodeParent<P, C> p = firstParent;
        while (p != null) {
            if (cekRelasi(p, child)) {
                count++;
            }
            p = p.getNext();
        }
        return count;
    }

    // =========================================================================
    // OPERASI TRAVERSAL & TAMPILKAN DUA ARAH
    // =========================================================================

    public List<P> getAllParent() {
        List<P> result = new ArrayList<>();
        NodeParent<P, C> curr = firstParent;
        while (curr != null) {
            result.add(curr.getData());
            curr = curr.getNext();
        }
        return result;
    }

    public List<C> getAllChild() {
        List<C> result = new ArrayList<>();
        NodeChild<C> curr = firstChild;
        while (curr != null) {
            result.add(curr.getData());
            curr = curr.getNext();
        }
        return result;
    }

    public List<C> getChildDariParent(NodeParent<P, C> parent) {
        List<C> result = new ArrayList<>();
        if (parent == null) {
            return result;
        }
        NodeRelasi<P, C> rel = parent.getFirstRelasi();
        while (rel != null) {
            if (rel.getChild() != null) {
                result.add(rel.getChild().getData());
            }
            rel = rel.getNext();
        }
        return result;
    }

    public List<P> getParentDariChild(NodeChild<C> child) {
        List<P> result = new ArrayList<>();
        if (child == null) {
            return result;
        }
        NodeParent<P, C> p = firstParent;
        while (p != null) {
            if (cekRelasi(p, child)) {
                result.add(p.getData());
            }
            p = p.getNext();
        }
        return result;
    }

    /**
     * Membentuk representasi teks arah Parent -> Child menggunakan formatter default.
     */
    public String formatParentKeChild() {
        return formatParentKeChild(String::valueOf, String::valueOf);
    }

    /**
     * Membentuk representasi teks arah Parent -> Child menggunakan formatter kustom.
     */
    public String formatParentKeChild(Function<P, String> parentFormatter, Function<C, String> childFormatter) {
        if (isEmptyParent()) {
            return "(Tidak ada data parent)\n";
        }
        Function<P, String> fmtP = parentFormatter != null ? parentFormatter : String::valueOf;
        Function<C, String> fmtC = childFormatter != null ? childFormatter : String::valueOf;
        StringBuilder sb = new StringBuilder();
        NodeParent<P, C> p = firstParent;
        while (p != null) {
            sb.append("Parent: ").append(fmtP.apply(p.getData())).append("\n");
            NodeRelasi<P, C> rel = p.getFirstRelasi();
            if (rel == null) {
                sb.append("  -> (Belum ada relasi child)\n");
            } else {
                while (rel != null) {
                    sb.append("  -> ").append(fmtC.apply(rel.getChild().getData())).append("\n");
                    rel = rel.getNext();
                }
            }
            p = p.getNext();
        }
        return sb.toString();
    }

    /**
     * Membentuk representasi teks arah Child -> Parent menggunakan formatter default.
     */
    public String formatChildKeParent() {
        return formatChildKeParent(String::valueOf, String::valueOf);
    }

    /**
     * Membentuk representasi teks arah Child -> Parent menggunakan formatter kustom.
     */
    public String formatChildKeParent(Function<P, String> parentFormatter, Function<C, String> childFormatter) {
        if (isEmptyChild()) {
            return "(Tidak ada data child)\n";
        }
        Function<P, String> fmtP = parentFormatter != null ? parentFormatter : String::valueOf;
        Function<C, String> fmtC = childFormatter != null ? childFormatter : String::valueOf;
        StringBuilder sb = new StringBuilder();
        NodeChild<C> c = firstChild;
        while (c != null) {
            sb.append("Child: ").append(fmtC.apply(c.getData())).append("\n");
            List<P> parents = getParentDariChild(c);
            if (parents.isEmpty()) {
                sb.append("  <- (Belum berelasi dengan parent)\n");
            } else {
                for (P parentData : parents) {
                    sb.append("  <- ").append(fmtP.apply(parentData)).append("\n");
                }
            }
            c = c.getNext();
        }
        return sb.toString();
    }

    public void tampilkanParentKeChild() {
        System.out.print(formatParentKeChild());
    }

    public void tampilkanChildKeParent() {
        System.out.print(formatChildKeParent());
    }

    public void tampilkanDuaArah() {
        System.out.println("=== TAMPILAN PARENT -> CHILD ===");
        tampilkanParentKeChild();
        System.out.println("=== TAMPILAN CHILD -> PARENT ===");
        tampilkanChildKeParent();
    }
}
