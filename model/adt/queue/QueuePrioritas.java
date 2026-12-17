package model.adt.queue;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import model.Interface.IAntrean;
import model.entity.Member;

/**
 * Implementasi ADT Priority Queue menggunakan singly linked list terurut.
 * Aturan pengurutan:
 * 1. Prioritas paket member: VIP (3) > Premium (2) > Reguler (1).
 * 2. Jika prioritas sama, diurutkan berdasarkan waktu/urutan daftar (FCFS).
 */
public class QueuePrioritas implements IAntrean {

    private NodeQueue head;
    private int size;
    private long sequenceCounter;

    // I.S. : -
    // F.S. : QueuePrioritas kosong terbentuk dengan size 0
    public QueuePrioritas() {
        this.head = null;
        this.size = 0;
        this.sequenceCounter = 0L;
    }

    // I.S. : member boleh null
    // F.S. : mengembalikan bobot prioritas (VIP=3, Premium=2, Reguler=1, lainnya=0)
    public static int hitungPrioritas(Member member) {
        int prioritas = 0;
        if (member != null && member.getJenisPaket() != null) {
            String paket = member.getJenisPaket().trim();
            if ("VIP".equalsIgnoreCase(paket)) {
                prioritas = 3;
            } else if ("Premium".equalsIgnoreCase(paket)) {
                prioritas = 2;
            } else if ("Reguler".equalsIgnoreCase(paket)) {
                prioritas = 1;
            }
        }
        return prioritas;
    }

    // I.S. : queue terdefinisi, member tidak null
    // F.S. : member disisipkan ke posisi sesuai prioritas + FCFS dan size bertambah 1
    @Override
    public void masukkan(Member member) {
        Objects.requireNonNull(member, "Member tidak boleh null");
        int prioritas = hitungPrioritas(member);
        long urutan = ++sequenceCounter;
        NodeQueue nodeBaru = new NodeQueue(member, prioritas, urutan);

        if (head == null || lebihPrioritas(nodeBaru, head)) {
            nodeBaru.setNext(head);
            head = nodeBaru;
        } else {
            NodeQueue curr = head;
            while (curr.getNext() != null && !lebihPrioritas(nodeBaru, curr.getNext())) {
                curr = curr.getNext();
            }
            nodeBaru.setNext(curr.getNext());
            curr.setNext(nodeBaru);
        }
        size++;
    }

    // I.S. : queue terdefinisi
    // F.S. : elemen teratas dikeluarkan dan dikembalikan dalam Optional (kosong jika antrean kosong)
    @Override
    public Optional<Member> keluarkan() {
        Optional<Member> hasil = Optional.empty();
        if (head != null) {
            NodeQueue keluar = head;
            head = head.getNext();
            keluar.setNext(null);
            size--;
            hasil = Optional.of(keluar.getData());
        }
        return hasil;
    }

    // I.S. : queue terdefinisi
    // F.S. : mengembalikan Optional berisi member teratas tanpa menghapusnya
    @Override
    public Optional<Member> lihatBerikutnya() {
        Optional<Member> hasil = Optional.empty();
        if (head != null) {
            hasil = Optional.of(head.getData());
        }
        return hasil;
    }

    // I.S. : queue terdefinisi
    // F.S. : mengembalikan true jika antrean kosong
    @Override
    public boolean kosong() {
        return size == 0;
    }

    // I.S. : queue terdefinisi
    // F.S. : mengembalikan jumlah member dalam antrean
    @Override
    public int ukuran() {
        return size;
    }

    // I.S. : queue terdefinisi, idMember boleh null
    // F.S. : mengembalikan true jika member dengan idMember berada di dalam antrean
    public boolean mengandung(String idMember) {
        boolean ditemukan = false;
        if (idMember != null && !idMember.trim().isEmpty()) {
            String target = idMember.trim();
            NodeQueue curr = head;
            while (curr != null && !ditemukan) {
                if (curr.getData().getId().equalsIgnoreCase(target)) {
                    ditemukan = true;
                } else {
                    curr = curr.getNext();
                }
            }
        }
        return ditemukan;
    }

    // I.S. : queue terdefinisi, idMember boleh null
    // F.S. : node member dengan idMember dihapus dari antrean jika ditemukan; size berkurang 1
    public boolean hapusById(String idMember) {
        boolean terhapus = false;
        if (head != null && idMember != null && !idMember.trim().isEmpty()) {
            String target = idMember.trim();
            NodeQueue prev = null;
            NodeQueue curr = head;
            while (curr != null && !terhapus) {
                if (curr.getData().getId().equalsIgnoreCase(target)) {
                    if (prev == null) {
                        head = curr.getNext();
                    } else {
                        prev.setNext(curr.getNext());
                    }
                    curr.setNext(null);
                    size--;
                    terhapus = true;
                } else {
                    prev = curr;
                    curr = curr.getNext();
                }
            }
        }
        return terhapus;
    }

    // I.S. : queue terdefinisi
    // F.S. : mengembalikan salinan daftar NodeQueue sesuai urutan prioritas + FCFS
    public List<NodeQueue> getDaftarNode() {
        List<NodeQueue> hasil = new ArrayList<>();
        NodeQueue curr = head;
        while (curr != null) {
            hasil.add(curr);
            curr = curr.getNext();
        }
        return hasil;
    }

    // I.S. : queue terdefinisi
    // F.S. : mengembalikan salinan daftar Member sesuai urutan prioritas + FCFS
    public List<Member> getDaftarMember() {
        List<Member> hasil = new ArrayList<>();
        NodeQueue curr = head;
        while (curr != null) {
            hasil.add(curr.getData());
            curr = curr.getNext();
        }
        return hasil;
    }

    // I.S. : queue terdefinisi
    // F.S. : seluruh node antrean dihapus sehingga antrean kosong (size = 0)
    public void bersihkan() {
        NodeQueue curr = head;
        while (curr != null) {
            NodeQueue next = curr.getNext();
            curr.setNext(null);
            curr = next;
        }
        head = null;
        size = 0;
    }

    private boolean lebihPrioritas(NodeQueue kandidat, NodeQueue pembanding) {
        if (kandidat.getPrioritas() != pembanding.getPrioritas()) {
            return kandidat.getPrioritas() > pembanding.getPrioritas();
        }
        return kandidat.getUrutanDaftar() < pembanding.getUrutanDaftar();
    }
}
