package model.adt.mll;

/**
 * Node penyimpan data parent beserta head dari daftar relasi miliknya pada ADT MLL.
 *
 * @param <P> tipe data yang disimpan pada node parent
 * @param <C> tipe data yang disimpan pada node child yang berelasi
 */
public class NodeParent<P, C> {
    private P data;
    private NodeParent<P, C> next;
    private NodeRelasi<P, C> firstRelasi;

    public NodeParent(P data) {
        this.data = data;
        this.next = null;
        this.firstRelasi = null;
    }

    public P getData() {
        return data;
    }

    public void setData(P data) {
        this.data = data;
    }

    public NodeParent<P, C> getNext() {
        return next;
    }

    public void setNext(NodeParent<P, C> next) {
        this.next = next;
    }

    public NodeRelasi<P, C> getFirstRelasi() {
        return firstRelasi;
    }

    public void setFirstRelasi(NodeRelasi<P, C> firstRelasi) {
        this.firstRelasi = firstRelasi;
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
