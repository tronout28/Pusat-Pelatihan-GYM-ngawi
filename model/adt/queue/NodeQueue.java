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

    public NodeQueue(Member data, int prioritas, long urutanDaftar) {
        this(data, prioritas, urutanDaftar, System.currentTimeMillis());
    }

    public NodeQueue(Member data, int prioritas, long urutanDaftar, long waktuDaftarMillis) {
        this.data = Objects.requireNonNull(data, "Member tidak boleh null");
        this.prioritas = prioritas;
        this.urutanDaftar = urutanDaftar;
        this.waktuDaftarMillis = waktuDaftarMillis;
        this.next = null;
    }

    public Member getData() {
        return data;
    }

    public int getPrioritas() {
        return prioritas;
    }

    public long getUrutanDaftar() {
        return urutanDaftar;
    }

    public long getWaktuDaftarMillis() {
        return waktuDaftarMillis;
    }

    public String getWaktuDaftarFormatted() {
        return FORMAT_WAKTU.format(Instant.ofEpochMilli(waktuDaftarMillis));
    }

    public NodeQueue getNext() {
        return next;
    }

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
