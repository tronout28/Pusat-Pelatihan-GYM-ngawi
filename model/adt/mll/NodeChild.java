package model.adt.mll;

/**
 * Node penyimpan data child pada struktur Multi-Linked List (MLL).
 *
 * @param <C> tipe data yang disimpan pada node child
 */
public class NodeChild<C> {
    private C data;
    private NodeChild<C> next;

    // I.S. : data terdefinisi (boleh null)
    // F.S. : NodeChild baru terbentuk dengan next bernilai null
    public NodeChild(C data) {
        this.data = data;
        this.next = null;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan data yang disimpan node child
    public C getData() {
        return data;
    }

    // I.S. : node terdefinisi
    // F.S. : data node child diperbarui
    public void setData(C data) {
        this.data = data;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan pointer ke NodeChild berikutnya
    public NodeChild<C> getNext() {
        return next;
    }

    // I.S. : node terdefinisi
    // F.S. : pointer next node child diperbarui
    public void setNext(NodeChild<C> next) {
        this.next = next;
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
