package model.adt.mll;

/**
 * Node penghubung relasi many-to-many antara NodeParent dan NodeChild pada ADT MLL.
 *
 * @param <P> tipe data parent
 * @param <C> tipe data child
 */
public class NodeRelasi<P, C> {
    private NodeParent<P, C> parent;
    private NodeChild<C> child;
    private NodeRelasi<P, C> next;

    // I.S. : parent dan child terdefinisi
    // F.S. : NodeRelasi baru terbentuk menghubungkan parent dan child dengan next bernilai null
    public NodeRelasi(NodeParent<P, C> parent, NodeChild<C> child) {
        this.parent = parent;
        this.child = child;
        this.next = null;
    }

    // I.S. : node relasi terdefinisi
    // F.S. : mengembalikan pointer parent
    public NodeParent<P, C> getParent() {
        return parent;
    }

    // I.S. : node relasi terdefinisi
    // F.S. : pointer parent diperbarui
    public void setParent(NodeParent<P, C> parent) {
        this.parent = parent;
    }

    // I.S. : node relasi terdefinisi
    // F.S. : mengembalikan pointer child
    public NodeChild<C> getChild() {
        return child;
    }

    // I.S. : node relasi terdefinisi
    // F.S. : pointer child diperbarui
    public void setChild(NodeChild<C> child) {
        this.child = child;
    }

    // I.S. : node relasi terdefinisi
    // F.S. : mengembalikan pointer ke NodeRelasi berikutnya
    public NodeRelasi<P, C> getNext() {
        return next;
    }

    // I.S. : node relasi terdefinisi
    // F.S. : pointer next node relasi diperbarui
    public void setNext(NodeRelasi<P, C> next) {
        this.next = next;
    }
}
