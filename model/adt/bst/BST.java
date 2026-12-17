package model.adt.bst;

import model.entity.Member;

public class BST {

    private NodeBST root;

    // I.S. : -
    // F.S. : BST kosong terbentuk (root = null)
    public BST() {
        root = null;
    }

    // I.S. : BST terdefinisi
    // F.S. : mengembalikan root (null jika BST kosong)
    public NodeBST getRoot() {
        return root;
    }

    // I.S. : BST terdefinisi
    // F.S. : mengembalikan true jika BST kosong
    public boolean isEmpty() {
        return root == null;
    }

    // ===================== INSERT =====================

    // I.S. : BST terdefinisi (boleh kosong), member tidak null
    // F.S. : member tersimpan di BST berdasarkan key nomor member
    //        (jika key sudah ada, BST tidak berubah)
    public void insert(Member member) {
        root = insertRec(root, member);
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : mengembalikan akar subtree setelah member disisipkan
    private NodeBST insertRec(NodeBST node, Member member) {
        if (node == null) {
            return new NodeBST(member.getId(), member);
        }
        int cmp = member.getId().compareToIgnoreCase(node.getKey());
        if (cmp < 0) {
            node.setLeft(insertRec(node.getLeft(), member));
        } else if (cmp > 0) {
            node.setRight(insertRec(node.getRight(), member));
        }
        return node;
    }

    // ===================== CARI =====================

    // I.S. : BST terdefinisi
    // F.S. : mengembalikan Member dengan key tersebut, null jika tidak ketemu atau key null
    public Member cari(String key) {
        if (key == null) {
            return null;
        }
        NodeBST hasil = cariRec(root, key);
        if (hasil == null) {
            return null;
        }
        return hasil.getData();
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : mengembalikan node dengan key tersebut, null jika tidak ketemu
    private NodeBST cariRec(NodeBST node, String key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareToIgnoreCase(node.getKey());
        if (cmp == 0) {
            return node;
        } else if (cmp < 0) {
            return cariRec(node.getLeft(), key);
        } else {
            return cariRec(node.getRight(), key);
        }
    }

    // ===================== HAPUS =====================

    // I.S. : BST terdefinisi
    // F.S. : node dengan key tersebut terhapus dari BST (jika ada dan key tidak null)
    public void hapus(String key) {
        if (key == null) {
            return;
        }
        root = hapusRec(root, key);
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : mengembalikan akar subtree setelah node dengan key dihapus.
    //        Kasus 1 daun -> null, kasus 2 satu anak -> diganti anaknya,
    //        kasus 3 dua anak -> diganti nilai minimum subtree kanan
    private NodeBST hapusRec(NodeBST node, String key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareToIgnoreCase(node.getKey());
        if (cmp < 0) {
            node.setLeft(hapusRec(node.getLeft(), key));
        } else if (cmp > 0) {
            node.setRight(hapusRec(node.getRight(), key));
        } else if (node.getLeft() == null && node.getRight() == null) {
            return null;
        } else if (node.getLeft() == null) {
            return node.getRight();
        } else if (node.getRight() == null) {
            return node.getLeft();
        } else {
            NodeBST pengganti = minNode(node.getRight());
            node.setKey(pengganti.getKey());
            node.setData(pengganti.getData());
            node.setRight(hapusRec(node.getRight(), pengganti.getKey()));
        }
        return node;
    }

    // ===================== TRAVERSAL =====================

    // I.S. : BST terdefinisi
    // F.S. : seluruh member tercetak berurutan kiri - akar - kanan (atau "(BST kosong)" jika kosong)
    public void inOrder() {
        if (root == null) {
            System.out.println("(BST kosong)");
        } else {
            inOrderRec(root);
        }
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : member pada subtree tercetak secara in-order
    private void inOrderRec(NodeBST node) {
        if (node != null) {
            inOrderRec(node.getLeft());
            cetak(node);
            inOrderRec(node.getRight());
        }
    }

    // I.S. : BST terdefinisi
    // F.S. : seluruh member tercetak berurutan akar - kiri - kanan (atau "(BST kosong)" jika kosong)
    public void preOrder() {
        if (root == null) {
            System.out.println("(BST kosong)");
        } else {
            preOrderRec(root);
        }
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : member pada subtree tercetak secara pre-order
    private void preOrderRec(NodeBST node) {
        if (node != null) {
            cetak(node);
            preOrderRec(node.getLeft());
            preOrderRec(node.getRight());
        }
    }

    // I.S. : BST terdefinisi
    // F.S. : seluruh member tercetak berurutan kiri - kanan - akar (atau "(BST kosong)" jika kosong)
    public void postOrder() {
        if (root == null) {
            System.out.println("(BST kosong)");
        } else {
            postOrderRec(root);
        }
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : member pada subtree tercetak secara post-order
    private void postOrderRec(NodeBST node) {
        if (node != null) {
            postOrderRec(node.getLeft());
            postOrderRec(node.getRight());
            cetak(node);
        }
    }

    // I.S. : node tidak null
    // F.S. : satu baris data member pada node tercetak
    private void cetak(NodeBST node) {
        Member m = node.getData();
        String status = "NONAKTIF";
        if (m.isAktif()) {
            status = "AKTIF";
        }
        System.out.println("[" + m.getId() + "] " + m.getNama()
                + " | Paket: " + m.getJenisPaket() + " | " + status);
    }

    // ===================== MIN, MAX, TINGGI, JUMLAH =====================

    // I.S. : BST terdefinisi
    // F.S. : mengembalikan Member dengan key terkecil, null jika BST kosong
    public Member cariMin() {
        if (root == null) {
            return null;
        }
        return minNode(root).getData();
    }

    // I.S. : node tidak null
    // F.S. : mengembalikan node paling kiri pada subtree
    private NodeBST minNode(NodeBST node) {
        if (node.getLeft() == null) {
            return node;
        }
        return minNode(node.getLeft());
    }

    // I.S. : BST terdefinisi
    // F.S. : mengembalikan Member dengan key terbesar, null jika BST kosong
    public Member cariMax() {
        if (root == null) {
            return null;
        }
        return maxNode(root).getData();
    }

    // I.S. : node tidak null
    // F.S. : mengembalikan node paling kanan pada subtree
    private NodeBST maxNode(NodeBST node) {
        if (node.getRight() == null) {
            return node;
        }
        return maxNode(node.getRight());
    }

    // I.S. : BST terdefinisi
    // F.S. : mengembalikan tinggi pohon (kosong = 0, satu node = 1)
    public int tinggi() {
        return tinggiRec(root);
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : mengembalikan tinggi subtree
    private int tinggiRec(NodeBST node) {
        if (node == null) {
            return 0;
        }
        int kiri = tinggiRec(node.getLeft());
        int kanan = tinggiRec(node.getRight());
        if (kiri > kanan) {
            return kiri + 1;
        }
        return kanan + 1;
    }

    // I.S. : BST terdefinisi
    // F.S. : mengembalikan jumlah node pada BST
    public int jumlahNode() {
        return jumlahRec(root);
    }

    // I.S. : node adalah akar subtree (boleh null)
    // F.S. : mengembalikan jumlah node pada subtree
    private int jumlahRec(NodeBST node) {
        if (node == null) {
            return 0;
        }
        return 1 + jumlahRec(node.getLeft()) + jumlahRec(node.getRight());
    }
}
