package model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import model.Interface.KebijakanPaket;
    
public abstract class Member {

    private final String id;
    private final String nama;
    private final KebijakanPaket kebijakanPaket;
    private final List<Kelas> kelasTerdaftar = new ArrayList<>();
    private boolean aktif = true;

    protected Member(String id, String nama, KebijakanPaket kebijakanPaket) {
        this.id = requireText(id, "ID member");
        this.nama = requireText(nama, "Nama member");
        this.kebijakanPaket = Objects.requireNonNull(kebijakanPaket, "Kebijakan paket tidak boleh null");
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public boolean isAktif() {
        return aktif;
    }

    public KebijakanPaket getKebijakanPaket() {
        return kebijakanPaket;
    }

    public abstract String getJenisPaket();

    public List<Kelas> getKelasTerdaftar() {
        return Collections.unmodifiableList(new ArrayList<>(kelasTerdaftar));
    }

    public boolean terdaftarDi(Kelas kelas) {
        return kelasTerdaftar.contains(kelas);
    }

    public void nonaktifkan() {
        if (!aktif) {
            return;
        }

        aktif = false;
        for (Kelas kelas : new ArrayList<>(kelasTerdaftar)) {
            kelas.hapusAnggota(this);
        }
    }

    void tambahKelas(Kelas kelas) {
        kelasTerdaftar.add(kelas);
    }

    void hapusKelas(Kelas kelas) {
        kelasTerdaftar.remove(kelas);
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " tidak boleh null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong");
        }
        return value.trim();
    }
}
