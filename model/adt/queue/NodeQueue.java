package model.adt.queue;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import model.entity.Member;

/**
 * Node pada ADT QueuePrioritas yang menyimpan data Member,
 * bobot prioritas paket (VIP > Premium > Reguler), serta urutan/waktu daftar untuk FCFS.
 */
public class NodeQueue {

    private static final DateTimeFormatter FORMAT_WAKTU =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private final Member data;
    private final int prioritas;
    private final long urutanDaftar;
    private final long waktuDaftarMillis;
    private NodeQueue next;

    // I.S. : data tidak null, prioritas dan urutanDaftar terdefinisi
    // F.S. : NodeQueue terbentuk dengan waktu daftar saat ini dan next bernilai null
    public NodeQueue(Member data, int prioritas, long urutanDaftar) {
        this(data, prioritas, urutanDaftar, System.currentTimeMillis());
    }

    // I.S. : data tidak null, prioritas, urutanDaftar, dan waktuDaftarMillis terdefinisi
    // F.S. : NodeQueue terbentuk lengkap dengan next bernilai null
    public NodeQueue(Member data, int prioritas, long urutanDaftar, long waktuDaftarMillis) {
        this.data = Objects.requireNonNull(data, "Member tidak boleh null");
        this.prioritas = prioritas;
        this.urutanDaftar = urutanDaftar;
        this.waktuDaftarMillis = waktuDaftarMillis;
        this.next = null;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan objek Member
    public Member getData() {
        return data;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan bobot prioritas node
    public int getPrioritas() {
        return prioritas;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan urutan pendaftaran FCFS
    public long getUrutanDaftar() {
        return urutanDaftar;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan waktu pendaftaran dalam milidetik
    public long getWaktuDaftarMillis() {
        return waktuDaftarMillis;
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan string waktu pendaftaran terformat HH:mm:ss
    public String getWaktuDaftarFormatted() {
        return FORMAT_WAKTU.format(Instant.ofEpochMilli(waktuDaftarMillis));
    }

    // I.S. : node terdefinisi
    // F.S. : mengembalikan pointer ke NodeQueue berikutnya
    public NodeQueue getNext() {
        return next;
    }

    // I.S. : node terdefinisi
    // F.S. : pointer next node diperbarui
    public void setNext(NodeQueue next) {
        this.next = next;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (Paket: %s, Prioritas: %d, Urutan: #%d, Daftar: %s)",
                data.getId(),
                data.getNama(),
                data.getJenisPaket(),
                prioritas,
                urutanDaftar,
                getWaktuDaftarFormatted());
    }
}
