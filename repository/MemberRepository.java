package repository;

import model.Interface.IRepositoryMember;
import model.adt.bst.BST;
import model.adt.bst.NodeBST;
import model.entity.Member;

public class MemberRepository implements IRepositoryMember {

    private final BST bst;

    // I.S. : -
    // F.S. : repository dengan BST kosong terbentuk
    public MemberRepository() {
        this.bst = new BST();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan BST milik repository
    public BST getBst() {
        return bst;
    }

    // I.S. : member tidak null, ID member belum ada di BST
    // F.S. : member tersimpan di BST; jika ID sudah ada, dilempar IllegalArgumentException
    @Override
    public void simpan(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member tidak boleh null");
        }
        if (bst.cari(member.getId()) != null) {
            throw new IllegalArgumentException("ID member sudah terdaftar: " + member.getId());
        }
        bst.insert(member);
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan Member jika ID ditemukan, null jika tidak ditemukan
    @Override
    public Member cariById(String id) {
        if (id == null) {
            return null;
        }
        return bst.cari(id.trim());
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan array seluruh member terurut menaik berdasarkan ID (in-order)
    @Override
    public Member[] ambilSemua() {
        int total = bst.jumlahNode();
        Member[] hasil = new Member[total];
        int[] index = new int[1];
        isiInOrder(bst.getRoot(), hasil, index);
        return hasil;
    }

    // I.S. : node adalah akar subtree (boleh null), hasil dan index sudah dibuat
    // F.S. : member pada subtree ditambahkan ke array hasil secara in-order
    private void isiInOrder(NodeBST node, Member[] hasil, int[] index) {
        if (node != null) {
            isiInOrder(node.getLeft(), hasil, index);
            if (index[0] < hasil.length) {
                hasil[index[0]] = node.getData();
                index[0]++;
            }
            isiInOrder(node.getRight(), hasil, index);
        }
    }

    // I.S. : repository terdefinisi
    // F.S. : member dinonaktifkan; jika hapusDariBst true node-nya juga dihapus dari BST.
    //        Mengembalikan true jika member ditemukan
    public boolean nonaktifkanMember(String id, boolean hapusDariBst) {
        boolean ditemukan = false;
        if (id != null) {
            Member member = bst.cari(id.trim());
            if (member != null) {
                member.nonaktifkan();
                if (hapusDariBst) {
                    bst.hapus(member.getId());
                }
                ditemukan = true;
            }
        }
        return ditemukan;
    }

    // I.S. : repository terdefinisi
    // F.S. : member dinonaktifkan lalu node-nya dihapus dari BST.
    //        Mengembalikan true jika member ditemukan
    @Override
    public boolean hapusById(String id) {
        return nonaktifkanMember(id, true);
    }

    // I.S. : repository terdefinisi
    // F.S. : seluruh member tercetak secara in-order
    public void cetakInOrder() {
        bst.inOrder();
    }

    // I.S. : repository terdefinisi
    // F.S. : seluruh member tercetak secara pre-order
    public void cetakPreOrder() {
        bst.preOrder();
    }

    // I.S. : repository terdefinisi
    // F.S. : seluruh member tercetak secara post-order
    public void cetakPostOrder() {
        bst.postOrder();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan member ber-ID terkecil, null jika kosong
    public Member cariMin() {
        return bst.cariMin();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan member ber-ID terbesar, null jika kosong
    public Member cariMax() {
        return bst.cariMax();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan tinggi pohon BST
    public int tinggiPohon() {
        return bst.tinggi();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan jumlah node pada BST
    public int jumlahNode() {
        return bst.jumlahNode();
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan jumlah member yang berstatus aktif
    public int jumlahAktif() {
        int jumlah = 0;
        Member[] semua = ambilSemua();
        for (int i = 0; i < semua.length; i++) {
            if (semua[i].isAktif()) {
                jumlah++;
            }
        }
        return jumlah;
    }
}
