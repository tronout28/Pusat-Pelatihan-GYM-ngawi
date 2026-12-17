package model.adt.mll;

/**
 * Implementasi ADT Multi-Linked List (MLL) model MLL-01 (relasi di dalam parent).
 * - Insert parent dilakukan di akhir (insertLast).
 * - Insert child dilakukan di awal (insertFirst).
 * - Insert relasi dilakukan di akhir (insertLast) pada daftar relasi milik parent.
 *
 * @param <P> tipe data pada list parent
 * @param <C> tipe data pada list child
 */
public class MLL<P, C> {

    public interface Kondisi<T> {
        // I.S. : data terdefinisi
        // F.S. : mengembalikan true jika data memenuhi kriteria pencarian
        boolean cocok(T data);
    }

    public interface Formatter<T> {
        // I.S. : data terdefinisi
        // F.S. : mengembalikan representasi teks dari data
        String format(T data);
    }

    private NodeParent<P, C> firstParent;
    private NodeChild<C> firstChild;

    // I.S. : -
    // F.S. : MLL kosong terbentuk dengan firstParent dan firstChild bernilai null
    public MLL() {
        this.firstParent = null;
        this.firstChild = null;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan true jika list parent kosong
    public boolean isEmptyParent() {
        return firstParent == null;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan true jika list child kosong
    public boolean isEmptyChild() {
        return firstChild == null;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan head list parent
    public NodeParent<P, C> getFirstParent() {
        return firstParent;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan head list child
    public NodeChild<C> getFirstChild() {
        return firstChild;
    }

    // =========================================================================
    // OPERASI INSERT (Parent di akhir, Child di awal, Relasi di akhir)
    // =========================================================================

    // I.S. : MLL terdefinisi (boleh kosong), data parent terdefinisi
    // F.S. : node parent baru ditambahkan di akhir list parent dan dikembalikan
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

    // I.S. : MLL terdefinisi (boleh kosong), data child terdefinisi
    // F.S. : node child baru ditambahkan di awal list child dan dikembalikan
    public NodeChild<C> insertChildAwal(C data) {
        NodeChild<C> newNode = new NodeChild<>(data);
        newNode.setNext(firstChild);
        firstChild = newNode;
        return newNode;
    }

    // I.S. : MLL terdefinisi, parent dan child boleh null
    // F.S. : jika parent & child valid dan belum berelasi, node relasi baru ditambahkan di akhir
    //        daftar relasi milik parent dan mengembalikan true; selain itu mengembalikan false
    public boolean insertRelasiAkhir(NodeParent<P, C> parent, NodeChild<C> child) {
        boolean berhasil = false;
        if (containsParent(parent) && containsChild(child) && !cekRelasi(parent, child)) {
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
            berhasil = true;
        }
        return berhasil;
    }

    // I.S. : MLL terdefinisi, parentData dan childData terdefinisi
    // F.S. : menambahkan relasi di akhir daftar relasi parent jika kedua data ditemukan
    public boolean insertRelasiAkhir(P parentData, C childData) {
        return insertRelasiAkhir(cariParent(parentData), cariChild(childData));
    }

    // =========================================================================
    // OPERASI CARI & CEK RELASI
    // =========================================================================

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan NodeParent dengan data sama, atau null jika tidak ditemukan
    public NodeParent<P, C> cariParent(P data) {
        return cariParentBy(item -> data == null ? item == null : data.equals(item));
    }

    // I.S. : MLL terdefinisi, kondisi boleh null
    // F.S. : mengembalikan NodeParent pertama yang memenuhi kondisi, atau null jika tidak ada
    public NodeParent<P, C> cariParentBy(Kondisi<P> kondisi) {
        NodeParent<P, C> hasil = null;
        if (kondisi != null) {
            NodeParent<P, C> curr = firstParent;
            while (curr != null && hasil == null) {
                if (kondisi.cocok(curr.getData())) {
                    hasil = curr;
                } else {
                    curr = curr.getNext();
                }
            }
        }
        return hasil;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan NodeChild dengan data sama, atau null jika tidak ditemukan
    public NodeChild<C> cariChild(C data) {
        return cariChildBy(item -> data == null ? item == null : data.equals(item));
    }

    // I.S. : MLL terdefinisi, kondisi boleh null
    // F.S. : mengembalikan NodeChild pertama yang memenuhi kondisi, atau null jika tidak ada
    public NodeChild<C> cariChildBy(Kondisi<C> kondisi) {
        NodeChild<C> hasil = null;
        if (kondisi != null) {
            NodeChild<C> curr = firstChild;
            while (curr != null && hasil == null) {
                if (kondisi.cocok(curr.getData())) {
                    hasil = curr;
                } else {
                    curr = curr.getNext();
                }
            }
        }
        return hasil;
    }

    // I.S. : MLL terdefinisi, parent dan child boleh null
    // F.S. : mengembalikan NodeRelasi yang menghubungkan parent dan child, atau null jika tidak ada
    public NodeRelasi<P, C> cariRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        NodeRelasi<P, C> hasil = null;
        if (parent != null && child != null) {
            NodeRelasi<P, C> curr = parent.getFirstRelasi();
            while (curr != null && hasil == null) {
                if (curr.getChild() == child) {
                    hasil = curr;
                } else {
                    curr = curr.getNext();
                }
            }
        }
        return hasil;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan true jika parent dan child saling berelasi
    public boolean cekRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        return cariRelasi(parent, child) != null;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan true jika parentData dan childData saling berelasi
    public boolean cekRelasi(P parentData, C childData) {
        return cekRelasi(cariParent(parentData), cariChild(childData));
    }

    // I.S. : MLL terdefinisi, target boleh null
    // F.S. : mengembalikan true jika target ada di list parent
    private boolean containsParent(NodeParent<P, C> target) {
        boolean ditemukan = false;
        if (target != null) {
            NodeParent<P, C> curr = firstParent;
            while (curr != null && !ditemukan) {
                if (curr == target) {
                    ditemukan = true;
                } else {
                    curr = curr.getNext();
                }
            }
        }
        return ditemukan;
    }

    // I.S. : MLL terdefinisi, target boleh null
    // F.S. : mengembalikan true jika target ada di list child
    private boolean containsChild(NodeChild<C> target) {
        boolean ditemukan = false;
        if (target != null) {
            NodeChild<C> curr = firstChild;
            while (curr != null && !ditemukan) {
                if (curr == target) {
                    ditemukan = true;
                } else {
                    curr = curr.getNext();
                }
            }
        }
        return ditemukan;
    }

    // =========================================================================
    // OPERASI HAPUS (Parent, Child, Relasi)
    // =========================================================================

    // I.S. : MLL terdefinisi, parent dan child boleh null
    // F.S. : relasi antara parent dan child terhapus jika ada, mengembalikan true jika terhapus
    public boolean hapusRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        boolean terhapus = false;
        if (parent != null && child != null && parent.getFirstRelasi() != null) {
            NodeRelasi<P, C> prev = null;
            NodeRelasi<P, C> curr = parent.getFirstRelasi();
            while (curr != null && !terhapus) {
                if (curr.getChild() == child) {
                    if (prev == null) {
                        parent.setFirstRelasi(curr.getNext());
                    } else {
                        prev.setNext(curr.getNext());
                    }
                    curr.setNext(null);
                    curr.setParent(null);
                    curr.setChild(null);
                    terhapus = true;
                } else {
                    prev = curr;
                    curr = curr.getNext();
                }
            }
        }
        return terhapus;
    }

    // I.S. : MLL terdefinisi
    // F.S. : relasi antara parentData dan childData terhapus jika ada
    public boolean hapusRelasi(P parentData, C childData) {
        return hapusRelasi(cariParent(parentData), cariChild(childData));
    }

    // I.S. : MLL terdefinisi, target boleh null
    // F.S. : node parent target beserta seluruh relasinya terhapus dari MLL jika ditemukan
    public boolean hapusParent(NodeParent<P, C> target) {
        boolean terhapus = false;
        if (target != null && firstParent != null) {
            NodeParent<P, C> prev = null;
            NodeParent<P, C> curr = firstParent;
            while (curr != null && !terhapus) {
                if (curr == target) {
                    clearRelasiParent(curr);
                    if (prev == null) {
                        firstParent = curr.getNext();
                    } else {
                        prev.setNext(curr.getNext());
                    }
                    curr.setNext(null);
                    terhapus = true;
                } else {
                    prev = curr;
                    curr = curr.getNext();
                }
            }
        }
        return terhapus;
    }

    // I.S. : MLL terdefinisi
    // F.S. : parent dengan data tersebut beserta relasinya terhapus jika ditemukan
    public boolean hapusParent(P data) {
        return hapusParent(cariParent(data));
    }

    // I.S. : MLL terdefinisi
    // F.S. : parent pertama yang memenuhi kondisi beserta relasinya terhapus jika ditemukan
    public boolean hapusParentBy(Kondisi<P> kondisi) {
        return hapusParent(cariParentBy(kondisi));
    }

    // I.S. : parent tidak null
    // F.S. : seluruh node relasi milik parent dilepaskan dan firstRelasi bernilai null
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

    // I.S. : MLL terdefinisi, target boleh null
    // F.S. : node child target beserta seluruh relasi dari setiap parent yang menunjuknya terhapus
    public boolean hapusChild(NodeChild<C> target) {
        boolean terhapus = false;
        if (target != null && firstChild != null) {
            NodeChild<C> prev = null;
            NodeChild<C> curr = firstChild;
            while (curr != null && !terhapus) {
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
                    terhapus = true;
                } else {
                    prev = curr;
                    curr = curr.getNext();
                }
            }
        }
        return terhapus;
    }

    // I.S. : MLL terdefinisi
    // F.S. : child dengan data tersebut beserta seluruh relasinya terhapus jika ditemukan
    public boolean hapusChild(C data) {
        return hapusChild(cariChild(data));
    }

    // I.S. : MLL terdefinisi
    // F.S. : child pertama yang memenuhi kondisi beserta seluruh relasinya terhapus jika ditemukan
    public boolean hapusChildBy(Kondisi<C> kondisi) {
        return hapusChild(cariChildBy(kondisi));
    }

    // I.S. : parent dan targetChild tidak null
    // F.S. : seluruh relasi pada parent yang menunjuk ke targetChild terhapus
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

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan jumlah seluruh node parent
    public int hitungJumlahParent() {
        int count = 0;
        NodeParent<P, C> curr = firstParent;
        while (curr != null) {
            count++;
            curr = curr.getNext();
        }
        return count;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan jumlah seluruh node child
    public int hitungJumlahChild() {
        int count = 0;
        NodeChild<C> curr = firstChild;
        while (curr != null) {
            count++;
            curr = curr.getNext();
        }
        return count;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan total seluruh relasi pada MLL
    public int hitungJumlahRelasi() {
        int count = 0;
        NodeParent<P, C> p = firstParent;
        while (p != null) {
            count += hitungJumlahChildDariParent(p);
            p = p.getNext();
        }
        return count;
    }

    // I.S. : MLL terdefinisi, parent boleh null
    // F.S. : mengembalikan jumlah child yang berelasi dengan parent tertentu
    public int hitungJumlahChildDariParent(NodeParent<P, C> parent) {
        int count = 0;
        if (parent != null) {
            NodeRelasi<P, C> rel = parent.getFirstRelasi();
            while (rel != null) {
                count++;
                rel = rel.getNext();
            }
        }
        return count;
    }

    // I.S. : MLL terdefinisi, child boleh null
    // F.S. : mengembalikan jumlah parent yang berelasi dengan child tertentu
    public int hitungJumlahParentDariChild(NodeChild<C> child) {
        int count = 0;
        if (child != null) {
            NodeParent<P, C> p = firstParent;
            while (p != null) {
                if (cekRelasi(p, child)) {
                    count++;
                }
                p = p.getNext();
            }
        }
        return count;
    }

    // =========================================================================
    // OPERASI TRAVERSAL & TAMPILKAN DUA ARAH
    // =========================================================================

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan array seluruh data parent secara berurutan
    public Object[] getAllParent() {
        int total = hitungJumlahParent();
        Object[] result = new Object[total];
        NodeParent<P, C> curr = firstParent;
        int idx = 0;
        while (curr != null && idx < total) {
            result[idx] = curr.getData();
            idx++;
            curr = curr.getNext();
        }
        return result;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan array seluruh data child secara berurutan
    public Object[] getAllChild() {
        int total = hitungJumlahChild();
        Object[] result = new Object[total];
        NodeChild<C> curr = firstChild;
        int idx = 0;
        while (curr != null && idx < total) {
            result[idx] = curr.getData();
            idx++;
            curr = curr.getNext();
        }
        return result;
    }

    // I.S. : MLL terdefinisi, parent boleh null
    // F.S. : mengembalikan array data child yang berelasi dengan parent
    public Object[] getChildDariParent(NodeParent<P, C> parent) {
        int total = hitungJumlahChildDariParent(parent);
        Object[] result = new Object[total];
        if (parent != null) {
            NodeRelasi<P, C> rel = parent.getFirstRelasi();
            int idx = 0;
            while (rel != null && idx < total) {
                if (rel.getChild() != null) {
                    result[idx] = rel.getChild().getData();
                    idx++;
                }
                rel = rel.getNext();
            }
        }
        return result;
    }

    // I.S. : MLL terdefinisi, child boleh null
    // F.S. : mengembalikan array data parent yang berelasi dengan child
    public Object[] getParentDariChild(NodeChild<C> child) {
        int total = hitungJumlahParentDariChild(child);
        Object[] result = new Object[total];
        if (child != null) {
            NodeParent<P, C> p = firstParent;
            int idx = 0;
            while (p != null && idx < total) {
                if (cekRelasi(p, child)) {
                    result[idx] = p.getData();
                    idx++;
                }
                p = p.getNext();
            }
        }
        return result;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan teks relasi Parent -> Child dengan formatter default
    public String formatParentKeChild() {
        return formatParentKeChild(String::valueOf, String::valueOf);
    }

    // I.S. : MLL terdefinisi, parentFormatter dan childFormatter boleh null
    // F.S. : mengembalikan teks relasi Parent -> Child
    public String formatParentKeChild(Formatter<P> parentFormatter, Formatter<C> childFormatter) {
        String hasil;
        if (isEmptyParent()) {
            hasil = "(Tidak ada data parent)\n";
        } else {
            Formatter<P> fmtP = parentFormatter != null ? parentFormatter : String::valueOf;
            Formatter<C> fmtC = childFormatter != null ? childFormatter : String::valueOf;
            StringBuilder sb = new StringBuilder();
            NodeParent<P, C> p = firstParent;
            while (p != null) {
                sb.append("Parent: ").append(fmtP.format(p.getData())).append("\n");
                NodeRelasi<P, C> rel = p.getFirstRelasi();
                if (rel == null) {
                    sb.append("  -> (Belum ada relasi child)\n");
                } else {
                    while (rel != null) {
                        sb.append("  -> ").append(fmtC.format(rel.getChild().getData())).append("\n");
                        rel = rel.getNext();
                    }
                }
                p = p.getNext();
            }
            hasil = sb.toString();
        }
        return hasil;
    }

    // I.S. : MLL terdefinisi
    // F.S. : mengembalikan teks relasi Child -> Parent dengan formatter default
    public String formatChildKeParent() {
        return formatChildKeParent(String::valueOf, String::valueOf);
    }

    // I.S. : MLL terdefinisi, parentFormatter dan childFormatter boleh null
    // F.S. : mengembalikan teks relasi Child -> Parent
    public String formatChildKeParent(Formatter<P> parentFormatter, Formatter<C> childFormatter) {
        String hasil;
        if (isEmptyChild()) {
            hasil = "(Tidak ada data child)\n";
        } else {
            Formatter<P> fmtP = parentFormatter != null ? parentFormatter : String::valueOf;
            Formatter<C> fmtC = childFormatter != null ? childFormatter : String::valueOf;
            StringBuilder sb = new StringBuilder();
            NodeChild<C> c = firstChild;
            while (c != null) {
                sb.append("Child: ").append(fmtC.format(c.getData())).append("\n");
                Object[] parents = getParentDariChild(c);
                if (parents.length == 0) {
                    sb.append("  <- (Belum berelasi dengan parent)\n");
                } else {
                    for (int i = 0; i < parents.length; i++) {
                        @SuppressWarnings("unchecked")
                        P parentData = (P) parents[i];
                        sb.append("  <- ").append(fmtP.format(parentData)).append("\n");
                    }
                }
                c = c.getNext();
            }
            hasil = sb.toString();
        }
        return hasil;
    }

    // I.S. : MLL terdefinisi
    // F.S. : relasi Parent -> Child tercetak ke konsol
    public void tampilkanParentKeChild() {
        System.out.print(formatParentKeChild());
    }

    // I.S. : MLL terdefinisi
    // F.S. : relasi Child -> Parent tercetak ke konsol
    public void tampilkanChildKeParent() {
        System.out.print(formatChildKeParent());
    }

    // I.S. : MLL terdefinisi
    // F.S. : relasi dua arah (Parent -> Child dan Child -> Parent) tercetak ke konsol
    public void tampilkanDuaArah() {
        System.out.println("=== TAMPILAN PARENT -> CHILD ===");
        tampilkanParentKeChild();
        System.out.println("=== TAMPILAN CHILD -> PARENT ===");
        tampilkanChildKeParent();
    }
}
