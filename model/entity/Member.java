package model.entity;

import model.Interface.KebijakanPaket;

public abstract class Member {

    public static final int MASA_AKTIF_DEFAULT_HARI = 30;
    private static final int KAPASITAS_AWAL_KELAS = 4;

    private final String id;
    private final String nama;
    private final KebijakanPaket kebijakanPaket;
    private Kelas[] kelasTerdaftar;
    private int jumlahKelas;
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
        if (kebijakanPaket == null) {
            throw new IllegalArgumentException("Kebijakan paket tidak boleh null");
        }
        this.kebijakanPaket = kebijakanPaket;
        if (masaAktifHari < 0) {
            throw new IllegalArgumentException("Masa aktif tidak boleh negatif");
        }
        this.kelasTerdaftar = new Kelas[KAPASITAS_AWAL_KELAS];
        this.jumlahKelas = 0;
        this.masaAktifHari = masaAktifHari;
        this.aktif = masaAktifHari > 0;
    }

    // I.S. : id, nama, tipePaket terdefinisi
    // F.S. : mengembalikan objek subclass Member sesuai tipePaket (Reguler, Premium, atau VIP)
    public static Member buatSesuaiPaket(String id, String nama, String tipePaket) {
        String paket = requireText(tipePaket, "Tipe paket");
        Member hasil;
        if ("Reguler".equalsIgnoreCase(paket)) {
            hasil = new MemberReguler(id, nama);
        } else if ("Premium".equalsIgnoreCase(paket)) {
            hasil = new MemberPremium(id, nama);
        } else if ("VIP".equalsIgnoreCase(paket)) {
            hasil = new MemberVIP(id, nama);
        } else {
            throw new IllegalArgumentException(
                    "Tipe paket '" + tipePaket + "' tidak valid. Gunakan: Reguler, VIP, atau Premium."
            );
        }
        return hasil;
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

    // I.S. : member terdefinisi
    // F.S. : mengembalikan nama jenis paket milik member
    public abstract String getJenisPaket();

    // I.S. : member terdefinisi
    // F.S. : mengembalikan jumlah kelas yang sedang diikuti member
    public int getJumlahKelasTerdaftar() {
        return jumlahKelas;
    }

    // I.S. : member terdefinisi
    // F.S. : mengembalikan salinan array daftar kelas yang diikuti member
    public Kelas[] getKelasTerdaftar() {
        Kelas[] salinan = new Kelas[jumlahKelas];
        for (int i = 0; i < jumlahKelas; i++) {
            salinan[i] = kelasTerdaftar[i];
        }
        return salinan;
    }

    // I.S. : member dan kelas terdefinisi
    // F.S. : mengembalikan true jika member terdaftar di kelas tersebut
    public boolean terdaftarDi(Kelas kelas) {
        boolean ditemukan = false;
        if (kelas != null) {
            int i = 0;
            while (i < jumlahKelas && !ditemukan) {
                if (kelasTerdaftar[i] == kelas) {
                    ditemukan = true;
                } else {
                    i++;
                }
            }
        }
        return ditemukan;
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
        this.masaAktifHari = this.masaAktifHari > hari ? this.masaAktifHari - hari : 0;
        if (this.masaAktifHari == 0) {
            nonaktifkan();
        }
    }

    // I.S. : member terdefinisi
    // F.S. : member menjadi nonaktif, masa aktif 0, dan dihapus dari seluruh kelas yang diikuti
    public void nonaktifkan() {
        if (aktif || masaAktifHari > 0) {
            aktif = false;
            masaAktifHari = 0;
            Kelas[] salinan = getKelasTerdaftar();
            for (int i = 0; i < salinan.length; i++) {
                salinan[i].hapusAnggota(this);
            }
        }
    }

    // I.S. : kelas terdefinisi
    // F.S. : kelas ditambahkan ke daftar kelasTerdaftar milik member
    void tambahKelas(Kelas kelas) {
        if (kelas != null && !terdaftarDi(kelas)) {
            if (jumlahKelas >= kelasTerdaftar.length) {
                Kelas[] baru = new Kelas[kelasTerdaftar.length * 2];
                for (int i = 0; i < jumlahKelas; i++) {
                    baru[i] = kelasTerdaftar[i];
                }
                kelasTerdaftar = baru;
            }
            kelasTerdaftar[jumlahKelas] = kelas;
            jumlahKelas++;
        }
    }

    // I.S. : kelas terdefinisi
    // F.S. : kelas dihapus dari daftar kelasTerdaftar milik member
    void hapusKelas(Kelas kelas) {
        if (kelas != null) {
            int idx = -1;
            int i = 0;
            while (i < jumlahKelas && idx == -1) {
                if (kelasTerdaftar[i] == kelas) {
                    idx = i;
                } else {
                    i++;
                }
            }
            if (idx != -1) {
                for (int j = idx; j < jumlahKelas - 1; j++) {
                    kelasTerdaftar[j] = kelasTerdaftar[j + 1];
                }
                kelasTerdaftar[jumlahKelas - 1] = null;
                jumlahKelas--;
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
}
