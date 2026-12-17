package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Interface.IRepositoryMember;
import model.adt.bst.BST;
import model.adt.bst.NodeBST;
import model.entity.Member;

// Catatan: Optional dan List dipertahankan karena diwajibkan oleh IRepositoryMember.
public class MemberRepository implements IRepositoryMember {

    private BST bst;

    // I.S. : -
    // F.S. : repository dengan BST kosong terbentuk
    public MemberRepository() {
        bst = new BST();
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
    // F.S. : mengembalikan Optional berisi member jika ID ditemukan, Optional kosong jika tidak
    @Override
    public Optional<Member> cariById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(bst.cari(id.trim()));
    }

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan list seluruh member terurut menaik berdasarkan ID (in-order)
    @Override
    public List<Member> ambilSemua() {
        List<Member> hasil = new ArrayList<>();
        isiInOrder(bst.getRoot(), hasil);
        return hasil;
    }

    // I.S. : node adalah akar subtree (boleh null), hasil sudah dibuat
    // F.S. : member pada subtree ditambahkan ke hasil secara in-order
    private void isiInOrder(NodeBST node, List<Member> hasil) {
        if (node != null) {
            isiInOrder(node.getLeft(), hasil);
            hasil.add(node.getData());
            isiInOrder(node.getRight(), hasil);
        }
    }

    // I.S. : repository terdefinisi
    // F.S. : member dinonaktifkan; jika hapusDariBst true node-nya juga dihapus dari BST.
    //        Mengembalikan true jika member ditemukan
    public boolean nonaktifkanMember(String id, boolean hapusDariBst) {
        if (id == null) {
            return false;
        }
        Member member = bst.cari(id.trim());
        if (member == null) {
            return false;
        }
        member.nonaktifkan();
        if (hapusDariBst) {
            bst.hapus(member.getId());
        }
        return true;
    }

    // I.S. : repository terdefinisi
    // F.S. : member dinonaktifkan lalu node-nya dihapus dari BST.
    //        Mengembalikan true jika member ditemukan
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
        for (Member m : ambilSemua()) {
            if (m.isAktif()) {
                jumlah++;
            }
        }
        return jumlah;
    }
}
