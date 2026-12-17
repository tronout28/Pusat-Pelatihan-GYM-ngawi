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
    private final int kapasitas;
    private final Set<Member> anggota = new LinkedHashSet<>();

    public Kelas(String id, String nama, int kapasitas) {
        this.id = requireText(id, "ID kelas");
        this.nama = requireText(nama, "Nama kelas");
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas kelas harus lebih dari 0");
        }
        this.kapasitas = kapasitas;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public int getJumlahAnggota() {
        return anggota.size();
    }

    public boolean isPenuh() {
        return anggota.size() >= kapasitas;
    }

    public boolean memilikiAnggota(Member member) {
        return anggota.contains(member);
    }

    public List<Member> getAnggota() {
        return Collections.unmodifiableList(new ArrayList<>(anggota));
    }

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
}
