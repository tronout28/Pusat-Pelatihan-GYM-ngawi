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

    public QueuePrioritas() {
        this.head = null;
        this.size = 0;
        this.sequenceCounter = 0L;
    }

    /**
     * Menghitung bobot prioritas paket member: VIP > Premium > Reguler.
     */
    public static int hitungPrioritas(Member member) {
        if (member == null || member.getJenisPaket() == null) {
            return 0;
        }
        String paket = member.getJenisPaket().trim();
        if ("VIP".equalsIgnoreCase(paket)) {
            return 3;
        }
        if ("Premium".equalsIgnoreCase(paket)) {
            return 2;
        }
        if ("Reguler".equalsIgnoreCase(paket)) {
            return 1;
        }
        return 0;
    }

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

    @Override
    public Optional<Member> keluarkan() {
        if (head == null) {
            return Optional.empty();
        }
        NodeQueue keluar = head;
        head = head.getNext();
        keluar.setNext(null);
        size--;
        return Optional.of(keluar.getData());
    }

    @Override
    public Optional<Member> lihatBerikutnya() {
        if (head == null) {
            return Optional.empty();
        }
        return Optional.of(head.getData());
    }

    @Override
    public boolean kosong() {
        return size == 0;
    }

    @Override
    public int ukuran() {
        return size;
    }

    /**
     * Mengecek apakah member dengan ID tertentu sudah berada di dalam antrean.
     */
    public boolean mengandung(String idMember) {
        if (idMember == null || idMember.trim().isEmpty()) {
            return false;
        }
        String target = idMember.trim();
        NodeQueue curr = head;
        while (curr != null) {
            if (curr.getData().getId().equalsIgnoreCase(target)) {
                return true;
            }
            curr = curr.getNext();
        }
        return false;
    }

    /**
     * Menghapus member tertentu dari antrean berdasarkan ID member.
     */
    public boolean hapusById(String idMember) {
        if (head == null || idMember == null || idMember.trim().isEmpty()) {
            return false;
        }
        String target = idMember.trim();
        NodeQueue prev = null;
        NodeQueue curr = head;
        while (curr != null) {
            if (curr.getData().getId().equalsIgnoreCase(target)) {
                if (prev == null) {
                    head = curr.getNext();
                } else {
                    prev.setNext(curr.getNext());
                }
                curr.setNext(null);
                size--;
                return true;
            }
            prev = curr;
            curr = curr.getNext();
        }
        return false;
    }

    /**
     * Mengembalikan salinan daftar node dalam antrean sesuai urutan prioritas + FCFS.
     */
    public List<NodeQueue> getDaftarNode() {
        List<NodeQueue> hasil = new ArrayList<>();
        NodeQueue curr = head;
        while (curr != null) {
            hasil.add(curr);
            curr = curr.getNext();
        }
        return hasil;
    }

    /**
     * Mengembalikan salinan daftar member dalam antrean sesuai urutan prioritas + FCFS.
     */
    public List<Member> getDaftarMember() {
        List<Member> hasil = new ArrayList<>();
        NodeQueue curr = head;
        while (curr != null) {
            hasil.add(curr.getData());
            curr = curr.getNext();
        }
        return hasil;
    }

    /**
     * Mengosongkan seluruh isi antrean.
     */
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
