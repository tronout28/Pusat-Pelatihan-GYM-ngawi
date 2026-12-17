package service;

import model.Interface.KebijakanPaket;
import model.adt.queue.NodeQueue;
import model.adt.queue.QueuePrioritas;
import model.entity.Kelas;
import model.entity.Member;
import repository.KelasRepository;

/**
 * Service untuk mengelola antrean tunggu prioritas per kelas gym:
 * - Enqueue otomatis ketika kelas penuh (VIP > Premium > Reguler, lalu FCFS).
 * - Dequeue otomatis ketika ada kursi kosong akibat pembatalan pendaftaran
 *   atau member menjadi nonaktif / dihapus.
 */
public class QueueService {

    /**
     * Hasil operasi pendaftaran member ke kelas (langsung terdaftar atau masuk antrean).
     */
    public static class HasilPendaftaran {
        private final boolean langsungTerdaftar;
        private final int posisiAntrean;
        private final Kelas kelas;
        private final Member member;

        // I.S. : kelas dan member terdefinisi
        // F.S. : objek HasilPendaftaran terbentuk
        public HasilPendaftaran(boolean langsungTerdaftar, int posisiAntrean, Kelas kelas, Member member) {
            this.langsungTerdaftar = langsungTerdaftar;
            this.posisiAntrean = posisiAntrean;
            this.kelas = kelas;
            this.member = member;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan true jika member langsung terdaftar ke kelas
        public boolean isLangsungTerdaftar() {
            return langsungTerdaftar;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan true jika member masuk antrean tunggu
        public boolean isMasukAntrean() {
            return !langsungTerdaftar;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan posisi antrean (0 jika langsung terdaftar)
        public int getPosisiAntrean() {
            return posisiAntrean;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan objek Kelas
        public Kelas getKelas() {
            return kelas;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan objek Member
        public Member getMember() {
            return member;
        }
    }

    /**
     * Informasi promosi otomatis seorang member dari antrean tunggu ke dalam kelas.
     */
    public static class PromosiInfo {
        private final Kelas kelas;
        private final Member member;

        // I.S. : kelas dan member terdefinisi
        // F.S. : objek PromosiInfo terbentuk
        public PromosiInfo(Kelas kelas, Member member) {
            this.kelas = kelas;
            this.member = member;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan objek Kelas
        public Kelas getKelas() {
            return kelas;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan objek Member yang dipromosikan
        public Member getMember() {
            return member;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan ringkasan teks promosi antrean
        @Override
        public String toString() {
            return String.format("[%s] %s -> [%s] %s (Paket: %s)",
                    kelas.getId(), kelas.getNama(),
                    member.getId(), member.getNama(), member.getJenisPaket());
        }
    }

    /**
     * Pasangan Kelas beserta daftar NodeQueue antrean tunggunya.
     */
    public static class AntreanKelasInfo {
        private final Kelas kelas;
        private final NodeQueue[] daftarAntrean;

        // I.S. : kelas dan daftarAntrean terdefinisi
        // F.S. : objek AntreanKelasInfo terbentuk
        public AntreanKelasInfo(Kelas kelas, NodeQueue[] daftarAntrean) {
            this.kelas = kelas;
            this.daftarAntrean = daftarAntrean;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan objek Kelas
        public Kelas getKelas() {
            return kelas;
        }

        // I.S. : objek terdefinisi
        // F.S. : mengembalikan array NodeQueue pada antrean kelas
        public NodeQueue[] getDaftarAntrean() {
            return daftarAntrean;
        }
    }

    private static class NodeSlotAntrean {
        private final String kelasKey;
        private final QueuePrioritas queue;
        private NodeSlotAntrean next;

        // I.S. : kelasKey dan queue terdefinisi
        // F.S. : slot antrean terbentuk
        NodeSlotAntrean(String kelasKey, QueuePrioritas queue) {
            this.kelasKey = kelasKey;
            this.queue = queue;
            this.next = null;
        }
    }

    private final KelasService kelasService;
    private NodeSlotAntrean headAntrean;

    // I.S. : kelasService tidak null
    // F.S. : QueueService terbentuk dan terpasang pada kelasService
    public QueueService(KelasService kelasService) {
        if (kelasService == null) {
            throw new IllegalArgumentException("KelasService tidak boleh null");
        }
        this.kelasService = kelasService;
        this.headAntrean = null;
        this.kelasService.setQueueService(this);
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan KelasService yang terhubung
    public KelasService getKelasService() {
        return kelasService;
    }

    // I.S. : idKelas dan idMember valid, member layak mengikuti kelas
    // F.S. : member langsung terdaftar jika ada kursi kosong, atau masuk antrean prioritas jika penuh
    public HasilPendaftaran daftarkanAtauAntre(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");

        Kelas kelas = wajibAdaKelas(kelasId);
        Member member = wajibAdaMember(memberId);
        validasiKelayakanMemberUntukKelas(kelas, member);

        KelasRepository repo = kelasService.getRepository();
        int pesertaSaatIni = repo.hitungPesertaKelas(kelas.getId());
        HasilPendaftaran hasil;
        if (pesertaSaatIni < kelas.getKapasitas() && !kelas.isPenuh()) {
            kelasService.daftarkanMemberKeKelas(kelas.getId(), member.getId());
            hasil = new HasilPendaftaran(true, 0, kelas, member);
        } else {
            int posisi = enqueueInternal(kelas, member);
            hasil = new HasilPendaftaran(false, posisi, kelas, member);
        }
        return hasil;
    }

    // I.S. : idKelas dan idMember valid, member layak dan belum ada di antrean
    // F.S. : member masuk antrean prioritas kelas dan mengembalikan posisi antrean (1-based)
    public int enqueue(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");

        Kelas kelas = wajibAdaKelas(kelasId);
        Member member = wajibAdaMember(memberId);
        validasiKelayakanMemberUntukKelas(kelas, member);

        KelasRepository repo = kelasService.getRepository();
        int pesertaSaatIni = repo.hitungPesertaKelas(kelas.getId());
        if (pesertaSaatIni < kelas.getKapasitas() && !kelas.isPenuh()) {
            throw new IllegalStateException(
                    "Kelas '" + kelas.getNama() + "' masih memiliki kursi tersedia ("
                            + pesertaSaatIni + "/" + kelas.getKapasitas()
                            + "). Member dapat langsung didaftarkan tanpa antrean."
            );
        }
        return enqueueInternal(kelas, member);
    }

    // I.S. : kelas dan member terdefinisi serta layak mengantre
    // F.S. : member masuk ke QueuePrioritas milik kelas dan posisi 1-based dikembalikan
    private int enqueueInternal(Kelas kelas, Member member) {
        QueuePrioritas queue = ambilAtauBuatAntrean(kelas.getId());
        if (queue.mengandung(member.getId())) {
            throw new IllegalArgumentException(
                    "Member '" + member.getNama() + "' sudah berada dalam antrean kelas '" + kelas.getNama() + "'."
            );
        }
        queue.masukkan(member);
        return hitungPosisiMember(queue, member.getId());
    }

    // I.S. : idKelas terdaftar
    // F.S. : member prioritas tertinggi dikeluarkan dari antrean tanpa didaftarkan ke kelas (null jika kosong)
    public Member dequeue(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        wajibAdaKelas(kelasId);
        QueuePrioritas queue = cariAntrean(kelasId);
        Member hasil = null;
        if (queue != null && !queue.kosong()) {
            hasil = queue.keluarkan();
        }
        return hasil;
    }

    // I.S. : idKelas valid
    // F.S. : jika ada kursi kosong dan kandidat layak di antrean, kandidat dikeluarkan lalu didaftarkan ke kelas
    public Member promosikanDariAntrean(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        Kelas kelas = kelasService.cariKelas(kelasId);
        Member dipromosikan = null;

        if (kelas != null) {
            QueuePrioritas queue = cariAntrean(kelas.getId());
            if (queue != null && !queue.kosong()) {
                KelasRepository repo = kelasService.getRepository();
                while (dipromosikan == null
                        && !queue.kosong()
                        && repo.hitungPesertaKelas(kelas.getId()) < kelas.getKapasitas()
                        && !kelas.isPenuh()) {
                    Member kandidat = queue.keluarkan();
                    if (kandidat != null && layakDipromosikan(kelas, kandidat, repo)) {
                        if (!kelas.memilikiAnggota(kandidat)) {
                            kelas.tambahAnggota(kandidat);
                        }
                        if (repo.tambahRelasi(kelas.getId(), kandidat.getId())) {
                            dipromosikan = kandidat;
                        } else {
                            kelas.hapusAnggota(kandidat);
                        }
                    }
                }
            }
        }
        return dipromosikan;
    }

    // I.S. : daftarKelas boleh null
    // F.S. : mencoba mempromosikan antrean pada setiap kelas dalam daftar dan mengembalikan array hasilnya
    public PromosiInfo[] promosikanUntukKelas(Kelas[] daftarKelas) {
        if (daftarKelas == null || daftarKelas.length == 0) {
            return new PromosiInfo[0];
        }
        PromosiInfo[] sementara = new PromosiInfo[daftarKelas.length];
        int jumlah = 0;
        for (int i = 0; i < daftarKelas.length; i++) {
            Kelas kelas = daftarKelas[i];
            if (kelas != null) {
                Member dipromosikan = promosikanDariAntrean(kelas.getId());
                if (dipromosikan != null) {
                    sementara[jumlah] = new PromosiInfo(kelas, dipromosikan);
                    jumlah++;
                }
            }
        }
        PromosiInfo[] hasil = new PromosiInfo[jumlah];
        for (int i = 0; i < jumlah; i++) {
            hasil[i] = sementara[i];
        }
        return hasil;
    }

    // I.S. : idKelas dan idMember tidak kosong
    // F.S. : member dihapus dari antrean kelas jika ada
    public boolean batalkanAntrean(String idKelas, String idMember) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        String memberId = wajibIsi(idMember, "ID Member");
        wajibAdaKelas(kelasId);
        QueuePrioritas queue = cariAntrean(kelasId);
        boolean hasil = false;
        if (queue != null) {
            hasil = queue.hapusById(memberId);
        }
        return hasil;
    }

    // I.S. : idMember boleh null
    // F.S. : member dihapus dari seluruh antrean kelas; mengembalikan jumlah antrean yang terdampak
    public int hapusMemberDariSemuaAntrean(String idMember) {
        int terhapus = 0;
        if (idMember != null && !idMember.trim().isEmpty()) {
            String target = idMember.trim();
            NodeSlotAntrean curr = headAntrean;
            while (curr != null) {
                if (curr.queue.hapusById(target)) {
                    terhapus++;
                }
                curr = curr.next;
            }
        }
        return terhapus;
    }

    // I.S. : idKelas boleh null
    // F.S. : seluruh antrean kelas dihapus dan dibersihkan
    public void hapusAntreanKelas(String idKelas) {
        if (idKelas != null && !idKelas.trim().isEmpty()) {
            String key = idKelas.trim().toLowerCase();
            NodeSlotAntrean prev = null;
            NodeSlotAntrean curr = headAntrean;
            boolean ketemu = false;
            while (curr != null && !ketemu) {
                if (curr.kelasKey.equals(key)) {
                    if (prev == null) {
                        headAntrean = curr.next;
                    } else {
                        prev.next = curr.next;
                    }
                    curr.next = null;
                    curr.queue.bersihkan();
                    ketemu = true;
                } else {
                    prev = curr;
                    curr = curr.next;
                }
            }
        }
    }

    // I.S. : idKelas terdaftar
    // F.S. : mengembalikan QueuePrioritas milik kelas
    public QueuePrioritas getAntreanKelas(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        wajibAdaKelas(kelasId);
        QueuePrioritas queue = cariAntrean(kelasId);
        return queue != null ? queue : new QueuePrioritas();
    }

    // I.S. : idKelas terdaftar
    // F.S. : mengembalikan array NodeQueue pada antrean kelas
    public NodeQueue[] getDaftarAntrean(String idKelas) {
        return getAntreanKelas(idKelas).getDaftarNode();
    }

    // I.S. : idKelas terdaftar
    // F.S. : mengembalikan kandidat teratas pada antrean kelas tanpa menghapusnya (null jika kosong)
    public Member lihatBerikutnya(String idKelas) {
        return getAntreanKelas(idKelas).lihatBerikutnya();
    }

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan jumlah member dalam antrean kelas
    public int hitungUkuranAntrean(String idKelas) {
        String kelasId = wajibIsi(idKelas, "ID Kelas");
        QueuePrioritas queue = cariAntrean(kelasId);
        return queue != null ? queue.ukuran() : 0;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan total member yang sedang mengantre di semua kelas
    public int hitungTotalAntreanSemuaKelas() {
        int total = 0;
        NodeSlotAntrean curr = headAntrean;
        while (curr != null) {
            total += curr.queue.ukuran();
            curr = curr.next;
        }
        return total;
    }

    // I.S. : service terdefinisi
    // F.S. : mengembalikan array seluruh kelas beserta daftar node antreannya
    public AntreanKelasInfo[] getSemuaAntreanPerKelas() {
        Kelas[] semuaKelas = kelasService.getSemuaKelas();
        AntreanKelasInfo[] hasil = new AntreanKelasInfo[semuaKelas.length];
        for (int i = 0; i < semuaKelas.length; i++) {
            Kelas kelas = semuaKelas[i];
            QueuePrioritas queue = cariAntrean(kelas.getId());
            NodeQueue[] nodes = queue != null ? queue.getDaftarNode() : new NodeQueue[0];
            hasil[i] = new AntreanKelasInfo(kelas, nodes);
        }
        return hasil;
    }

    // =========================================================================
    // HELPER INTERNAL
    // =========================================================================

    // I.S. : idKelas tidak null/kosong
    // F.S. : mengembalikan QueuePrioritas untuk idKelas atau null jika belum ada
    private QueuePrioritas cariAntrean(String idKelas) {
        String key = idKelas.trim().toLowerCase();
        NodeSlotAntrean curr = headAntrean;
        QueuePrioritas hasil = null;
        while (curr != null && hasil == null) {
            if (curr.kelasKey.equals(key)) {
                hasil = curr.queue;
            } else {
                curr = curr.next;
            }
        }
        return hasil;
    }

    // I.S. : idKelas tidak null/kosong
    // F.S. : mengembalikan QueuePrioritas milik kelas, membuat baru jika belum ada
    private QueuePrioritas ambilAtauBuatAntrean(String idKelas) {
        String key = idKelas.trim().toLowerCase();
        QueuePrioritas queue = cariAntrean(key);
        if (queue == null) {
            queue = new QueuePrioritas();
            NodeSlotAntrean baru = new NodeSlotAntrean(key, queue);
            if (headAntrean == null) {
                headAntrean = baru;
            } else {
                NodeSlotAntrean curr = headAntrean;
                while (curr.next != null) {
                    curr = curr.next;
                }
                curr.next = baru;
            }
        }
        return queue;
    }

    // I.S. : idKelas tidak kosong
    // F.S. : mengembalikan Kelas jika terdaftar, atau melempar IllegalArgumentException
    private Kelas wajibAdaKelas(String idKelas) {
        Kelas kelas = kelasService.cariKelas(idKelas);
        if (kelas == null) {
            throw new IllegalArgumentException("Kelas dengan ID '" + idKelas + "' tidak ditemukan.");
        }
        return kelas;
    }

    // I.S. : idMember tidak kosong
    // F.S. : mengembalikan Member jika terdaftar, atau melempar IllegalArgumentException
    private Member wajibAdaMember(String idMember) {
        Member member = kelasService.cariMember(idMember);
        if (member == null) {
            throw new IllegalArgumentException("Member dengan ID '" + idMember + "' tidak ditemukan.");
        }
        return member;
    }

    // I.S. : kelas dan member terdefinisi
    // F.S. : memvalidasi status aktif, belum terdaftar di kelas, dan batas kelas sesuai paket
    private void validasiKelayakanMemberUntukKelas(Kelas kelas, Member member) {
        if (!member.isAktif() || member.getMasaAktifHari() <= 0) {
            throw new IllegalStateException("Member '" + member.getNama() + "' tidak aktif.");
        }
        KelasRepository repo = kelasService.getRepository();
        if (repo.cekRelasi(kelas.getId(), member.getId())) {
            throw new IllegalArgumentException(
                    "Member '" + member.getNama() + "' sudah terdaftar di kelas '" + kelas.getNama() + "'."
            );
        }
        KebijakanPaket kebijakan = member.getKebijakanPaket();
        if (kebijakan != null
                && kebijakan.getBatasKelas() < Integer.MAX_VALUE
                && repo.hitungKelasMember(member.getId()) >= kebijakan.getBatasKelas()) {
            throw new IllegalStateException(
                    "Batas kelas untuk paket " + kebijakan.getNamaPaket()
                            + " (" + kebijakan.getBatasKelas() + " kelas) sudah tercapai."
            );
        }
    }

    // I.S. : kelas, kandidat, repo terdefinisi
    // F.S. : mengembalikan true jika kandidat masih aktif, terdaftar di MLL, dan memenuhi batas paket
    private boolean layakDipromosikan(Kelas kelas, Member kandidat, KelasRepository repo) {
        boolean layak = true;
        if (kandidat == null || !kandidat.isAktif() || kandidat.getMasaAktifHari() <= 0) {
            layak = false;
        } else if (repo.cariMember(kandidat.getId()) == null) {
            layak = false;
        } else if (repo.cekRelasi(kelas.getId(), kandidat.getId())) {
            layak = false;
        } else {
            KebijakanPaket kebijakan = kandidat.getKebijakanPaket();
            if (kebijakan != null
                    && kebijakan.getBatasKelas() < Integer.MAX_VALUE
                    && repo.hitungKelasMember(kandidat.getId()) >= kebijakan.getBatasKelas()) {
                layak = false;
            }
        }
        return layak;
    }

    // I.S. : queue dan idMember terdefinisi
    // F.S. : mengembalikan posisi 1-based member pada antrean
    private int hitungPosisiMember(QueuePrioritas queue, String idMember) {
        NodeQueue[] nodes = queue.getDaftarNode();
        int posisi = nodes.length;
        boolean ketemu = false;
        int i = 0;
        while (i < nodes.length && !ketemu) {
            if (nodes[i].getData().getId().equalsIgnoreCase(idMember)) {
                posisi = i + 1;
                ketemu = true;
            } else {
                i++;
            }
        }
        return posisi;
    }

    // I.S. : value dan namaField terdefinisi
    // F.S. : mengembalikan teks ter-trim jika tidak kosong
    private static String wajibIsi(String value, String namaField) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(namaField + " tidak boleh kosong.");
        }
        return value.trim();
    }
}
