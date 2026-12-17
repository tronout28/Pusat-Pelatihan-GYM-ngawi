package model.entity;

public class Kelas {

    private final String id;
    private final String nama;
    private final String hari;
    private final String jam;
    private final String instruktur;
    private final int kapasitas;
    private final Member[] anggota;
    private int jumlahAnggota;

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
        this.anggota = new Member[kapasitas];
        this.jumlahAnggota = 0;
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
        return jumlahAnggota;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan true jika jumlah anggota >= kapasitas
    public boolean isPenuh() {
        return jumlahAnggota >= kapasitas;
    }

    // I.S. : kelas dan member terdefinisi
    // F.S. : mengembalikan true jika member ada di daftar anggota kelas
    public boolean memilikiAnggota(Member member) {
        boolean ditemukan = false;
        if (member != null) {
            int i = 0;
            while (i < jumlahAnggota && !ditemukan) {
                if (anggota[i] == member) {
                    ditemukan = true;
                } else {
                    i++;
                }
            }
        }
        return ditemukan;
    }

    // I.S. : kelas terdefinisi
    // F.S. : mengembalikan salinan array daftar anggota kelas
    public Member[] getAnggota() {
        Member[] salinan = new Member[jumlahAnggota];
        for (int i = 0; i < jumlahAnggota; i++) {
            salinan[i] = anggota[i];
        }
        return salinan;
    }

    // I.S. : member aktif, belum terdaftar, dan kelas belum penuh
    // F.S. : member ditambahkan ke anggota kelas dan kelas ditambahkan ke daftar kelas member
    public void tambahAnggota(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member tidak boleh null");
        }
        if (!member.isAktif()) {
            throw new IllegalStateException("Member tidak aktif");
        }
        if (memilikiAnggota(member)) {
            throw new IllegalStateException("Member sudah terdaftar di kelas ini");
        }
        if (isPenuh()) {
            throw new IllegalStateException("Kapasitas kelas sudah penuh");
        }

        anggota[jumlahAnggota] = member;
        jumlahAnggota++;
        member.tambahKelas(this);
    }

    // I.S. : kelas terdefinisi, member boleh null
    // F.S. : member dihapus dari anggota kelas dan kelas dihapus dari daftar kelas member
    public void hapusAnggota(Member member) {
        if (member != null) {
            int idx = -1;
            int i = 0;
            while (i < jumlahAnggota && idx == -1) {
                if (anggota[i] == member) {
                    idx = i;
                } else {
                    i++;
                }
            }
            if (idx != -1) {
                for (int j = idx; j < jumlahAnggota - 1; j++) {
                    anggota[j] = anggota[j + 1];
                }
                anggota[jumlahAnggota - 1] = null;
                jumlahAnggota--;
                member.hapusKelas(this);
            }
        }
    }

    // I.S. : value dan fieldName terdefinisi
    // F.S. : mengembalikan teks ter-trim jika tidak kosong
    private static String requireText(String value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " tidak boleh null");
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " tidak boleh kosong");
        }
        return trimmed;
    }

    // I.S. : value boleh null atau kosong
    // F.S. : mengembalikan teks ter-trim atau "-" jika null/kosong
    private static String optionalText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "-";
        }
        return value.trim();
    }
}
