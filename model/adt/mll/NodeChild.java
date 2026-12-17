package model.adt.mll;

/**
 * Node penyimpan data child pada struktur Multi-Linked List (MLL).
 *
 * @param <C> tipe data yang disimpan pada node child
 */
public class NodeChild<C> {
    private C data;
    private NodeChild<C> next;

    public NodeChild(C data) {
        this.data = data;
        this.next = null;
    }

    public C getData() {
        return data;
    }

    public void setData(C data) {
        this.data = data;
    }

    public NodeChild<C> getNext() {
        return next;
    }

    public void setNext(NodeChild<C> next) {
        this.next = next;
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
