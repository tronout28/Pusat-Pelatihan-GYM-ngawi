package model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Kelas {

    private final String id;
    private final String nama;
    private final String hari;
    private final String jam;
    private final String instruktur;
    private final int kapasitas;
    private final Set<Member> anggota = new LinkedHashSet<>();

    // I.S. : id, nama terdefinisi dan kapasitas > 0
    // F.S. : objek Kelas terbentuk dengan atribut jadwal default "-"
    public Kelas(String id, String nama, int kapasitas) {
        this(id, nama, "-", "-", "-", kapasitas);
    }

    // I.S. : id, nama, hari, jam, instruktur terdefinisi dan kapasitas > 0
    // F.S. : objek Kelas terbentuk lengkap dengan atribut jadwal dan instruktur
    public Kelas(String id, String nama, String hari, String jam, String instruktur, int kapasitas) {
        this.id = requireText(id, "ID kelas");
        this.nama = requireText(nama, "Nama kelas");
        this.hari = optionalText(hari);
        this.jam = optionalText(jam);
        this.instruktur = optionalText(instruktur);
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas kelas harus lebih dari 0");
        }
        this.kapasitas = kapasitas;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan kode/ID kelas
    public String getId() {
        return id;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan nama kelas
    public String getNama() {
        return nama;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan hari pelaksanaan kelas
    public String getHari() {
        return hari;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan jam pelaksanaan kelas
    public String getJam() {
        return jam;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan nama instruktur kelas
    public String getInstruktur() {
        return instruktur;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan kapasitas maksimal kelas
    public int getKapasitas() {
        return kapasitas;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan jumlah anggota terdaftar di kelas
    public int getJumlahAnggota() {
        return anggota.size();
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan true jika jumlah anggota >= kapasitas
    public boolean isPenuh() {
        return anggota.size() >= kapasitas;
    }

    // I.S. : kelas dan member terdefinisi
    // F.S. : mengembalikan true jika member ada di himpunan anggota kelas
    public boolean memilikiAnggota(Member member) {
        return anggota.contains(member);
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan salinan tak dapat diubah daftar anggota kelas
    public List<Member> getAnggota() {
        return Collections.unmodifiableList(new ArrayList<>(anggota));
    }

    // I.S. : member aktif, belum terdaftar, dan kelas belum penuh
    // F.S. : member ditambahkan ke anggota kelas dan kelas ditambahkan ke daftar kelas member
    public void tambahAnggota(Member member) {
        Objects.requireNonNull(member, "Member tidak boleh null");
        if (!member.isAktif()) {
            throw new IllegalStateException("Member tidak aktif");
        }
        if (anggota.contains(member)) {
            throw new IllegalStateException("Member sudah terdaftar di kelas ini");
        }
        if (isPenuh()) {
            throw new IllegalStateException("Kapasitas kelas sudah penuh");
        }

        anggota.add(member);
        member.tambahKelas(this);
    }

    // I.S. : kelas terdefinisi, member boleh null
    // F.S. : member dihapus dari anggota kelas dan kelas dihapus dari daftar kelas member
    public void hapusAnggota(Member member) {
        if (member != null && anggota.remove(member)) {
            member.hapusKelas(this);
        }
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " tidak boleh null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong");
        }
        return value.trim();
    }

    private static String optionalText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "-";
        }
        return value.trim();
    }
}
