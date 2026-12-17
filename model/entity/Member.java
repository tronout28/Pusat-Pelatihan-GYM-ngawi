package model.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import model.Interface.KebijakanPaket;

public abstract class Member {

    public static final int MASA_AKTIF_DEFAULT_HARI = 30;

    private final String id;
    private final String nama;
    private final KebijakanPaket kebijakanPaket;
    private final List<Kelas> kelasTerdaftar = new ArrayList<>();
    private int masaAktifHari;
    private boolean aktif;

    // I.S. : id, nama, kebijakanPaket terdefinisi
    // F.S. : objek Member terbentuk aktif dengan masa aktif default 30 hari
    protected Member(String id, String nama, KebijakanPaket kebijakanPaket) {
        this(id, nama, kebijakanPaket, MASA_AKTIF_DEFAULT_HARI);
    }

    // I.S. : id, nama, kebijakanPaket terdefinisi, masaAktifHari >= 0
    // F.S. : objek Member terbentuk dengan masa aktif dan status aktif sesuai masaAktifHari > 0
    protected Member(String id, String nama, KebijakanPaket kebijakanPaket, int masaAktifHari) {
        this.id = requireText(id, "ID member");
        this.nama = requireText(nama, "Nama member");
        this.kebijakanPaket = Objects.requireNonNull(kebijakanPaket, "Kebijakan paket tidak boleh null");
        if (masaAktifHari < 0) {
            throw new IllegalArgumentException("Masa aktif tidak boleh negatif");
        }
        this.masaAktifHari = masaAktifHari;
        this.aktif = masaAktifHari > 0;
    }

    // I.S. : member terdefinisi
    // F.S. : mengembalikan nomor/ID member
    public String getId() {
        return id;
    }

    // I.S. : member terdefinisi
    // F.S. : mengembalikan nama member
    public String getNama() {
        return nama;
    }

    // I.S. : member terdefinisi
    // F.S. : mengembalikan sisa masa aktif member dalam satuan hari
    public int getMasaAktifHari() {
        return masaAktifHari;
    }

    // I.S. : member terdefinisi
    // F.S. : mengembalikan true jika member aktif dan masa aktif > 0
    public boolean isAktif() {
        return aktif;
    }

    // I.S. : member terdefinisi
    // F.S. : mengembalikan kebijakan paket milik member
    public KebijakanPaket getKebijakanPaket() {
        return kebijakanPaket;
    }

    public abstract String getJenisPaket();

    // I.S. : member terdefinisi
    // F.S. : mengembalikan salinan tak dapat diubah daftar kelas yang diikuti member
    public List<Kelas> getKelasTerdaftar() {
        return Collections.unmodifiableList(new ArrayList<>(kelasTerdaftar));
    }

    // I.S. : member dan kelas terdefinisi
    // F.S. : mengembalikan true jika member terdaftar di kelas tersebut
    public boolean terdaftarDi(Kelas kelas) {
        return kelasTerdaftar.contains(kelas);
    }

    // I.S. : tambahHari > 0
    // F.S. : masa aktif bertambah dan status member menjadi aktif
    public void perpanjangMasaAktif(int tambahHari) {
        if (tambahHari <= 0) {
            throw new IllegalArgumentException("Tambahan masa aktif harus lebih dari 0 hari");
        }
        this.masaAktifHari += tambahHari;
        this.aktif = true;
    }

    // I.S. : hari > 0
    // F.S. : masa aktif berkurang; jika habis (<= 0), member dinonaktifkan beserta seluruh kelasnya
    public void kurangiMasaAktif(int hari) {
        if (hari <= 0) {
            throw new IllegalArgumentException("Pengurangan masa aktif harus lebih dari 0 hari");
        }
        this.masaAktifHari = Math.max(0, this.masaAktifHari - hari);
        if (this.masaAktifHari == 0) {
            nonaktifkan();
        }
    }

    // I.S. : member terdefinisi
    // F.S. : member menjadi nonaktif, masa aktif 0, dan dihapus dari seluruh kelas yang diikuti
    public void nonaktifkan() {
        if (!aktif && masaAktifHari == 0) {
            return;
        }

        aktif = false;
        masaAktifHari = 0;
        for (Kelas kelas : new ArrayList<>(kelasTerdaftar)) {
            kelas.hapusAnggota(this);
        }
    }

    // I.S. : kelas terdefinisi
    // F.S. : kelas ditambahkan ke daftar kelasTerdaftar milik member
    void tambahKelas(Kelas kelas) {
        kelasTerdaftar.add(kelas);
    }

    // I.S. : kelas terdefinisi
    // F.S. : kelas dihapus dari daftar kelasTerdaftar milik member
    void hapusKelas(Kelas kelas) {
        kelasTerdaftar.remove(kelas);
    }

    // I.S. : value dan fieldName terdefinisi
    // F.S. : mengembalikan teks ter-trim jika tidak kosong
    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " tidak boleh null");
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong");
        }
        return value.trim();
    }
}
