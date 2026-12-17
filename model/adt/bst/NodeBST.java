package model.adt.bst;

import model.entity.Member;

public class NodeBST {

    private String key;
    private Member data;
    private NodeBST left;
    private NodeBST right;

    // I.S. : key dan data terdefinisi
    // F.S. : node baru terbentuk dengan anak kiri dan kanan bernilai null
    public NodeBST(String key, Member data) {
        this.key = key;
        this.data = data;
        this.left = null;
        this.right = null;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan key (nomor member) node
    public String getKey() {
        return key;
    }

    // I.S. : node terdefinisi
    // F.S. : key node berubah menjadi key yang diberikan
    public void setKey(String key) {
        this.key = key;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan data member pada node
    public Member getData() {
        return data;
    }

    // I.S. : node terdefinisi
    // F.S. : data member pada node berubah menjadi data yang diberikan
    public void setData(Member data) {
        this.data = data;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan anak kiri (null jika tidak ada)
    public NodeBST getLeft() {
        return left;
    }

    // I.S. : node terdefinisi
    // F.S. : anak kiri node berubah menjadi node yang diberikan
    public void setLeft(NodeBST left) {
        this.left = left;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan anak kanan (null jika tidak ada)
    public NodeBST getRight() {
        return right;
    }

    // I.S. : node terdefinisi
    // F.S. : anak kanan node berubah menjadi node yang diberikan
    public void setRight(NodeBST right) {
        this.right = right;
    }
}
