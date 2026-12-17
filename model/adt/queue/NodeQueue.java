package model.adt.queue;

import model.entity.Member;

/**
 * Node pada ADT QueuePrioritas yang menyimpan data Member,
 * bobot prioritas paket, serta urutan/waktu daftar untuk FCFS.
 */
public class NodeQueue {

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
        if (data == null) {
            throw new IllegalArgumentException("Member tidak boleh null");
        }
        this.data = data;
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
    // F.S. : mengembalikan string waktu pendaftaran terformat HH:mm:ss (WIB)
    public String getWaktuDaftarFormatted() {
        long totalDetik = (waktuDaftarMillis + 7L * 3600L * 1000L) / 1000L;
        long detikDalamHari = totalDetik % 86400L;
        if (detikDalamHari < 0) {
            detikDalamHari += 86400L;
        }
        int jam = (int) (detikDalamHari / 3600L);
        int menit = (int) ((detikDalamHari % 3600L) / 60L);
        int detik = (int) (detikDalamHari % 60L);
        return String.format("%02d:%02d:%02d", jam, menit, detik);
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

    // I.S. : node terdefinisi
    // F.S. : mengembalikan representasi teks node antrean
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
