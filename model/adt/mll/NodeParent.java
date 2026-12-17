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

    // I.S. : data terdefinisi (boleh null)
    // F.S. : NodeParent baru terbentuk dengan next dan firstRelasi bernilai null
    public NodeParent(P data) {
        this.data = data;
        this.next = null;
        this.firstRelasi = null;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan data parent
    public P getData() {
        return data;
    }

    // I.S. : node terdefinisi
    // F.S. : data parent diperbarui
    public void setData(P data) {
        this.data = data;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan pointer ke NodeParent berikutnya
    public NodeParent<P, C> getNext() {
        return next;
    }

    // I.S. : node terdefinisi
    // F.S. : pointer next parent diperbarui
    public void setNext(NodeParent<P, C> next) {
        this.next = next;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan head daftar relasi milik parent
    public NodeRelasi<P, C> getFirstRelasi() {
        return firstRelasi;
    }

    // I.S. : node terdefinisi
    // F.S. : head daftar relasi milik parent diperbarui
    public void setFirstRelasi(NodeRelasi<P, C> firstRelasi) {
        this.firstRelasi = firstRelasi;
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
