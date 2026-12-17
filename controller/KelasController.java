package controller;

import model.entity.Kelas;
import model.entity.Member;
import service.KelasService;
import service.KelasService.InfoJadwal;
import service.KelasService.JadwalHarian;
import service.QueueService.HasilPendaftaran;
import service.QueueService.PromosiInfo;
import view.KelasView;
import view.KelasView.InputKelas;
import view.KelasView.InputMember;

/**
 * Controller untuk menghubungkan input/output pada KelasView
 * dengan logika bisnis di KelasService.
 */
public class KelasController {

    private final KelasService service;
    private final KelasView view;

    // I.S. : -
    // F.S. : KelasController terbentuk dengan service dan view default
    public KelasController() {
        this(new KelasService(), new KelasView());
    }

    // I.S. : service dan view boleh null
    // F.S. : KelasController terbentuk memakai service dan view yang diberikan
    public KelasController(KelasService service, KelasView view) {
        this.service = service != null ? service : new KelasService();
        this.view = view != null ? view : new KelasView();
    }

    // I.S. : controller terdefinisi
    // F.S. : mengembalikan KelasService
    public KelasService getService() {
        return service;
    }

    // I.S. : controller terdefinisi
    // F.S. : mengembalikan KelasView
    public KelasView getView() {
        return view;
    }

    // I.S. : service dan view terdefinisi
    // F.S. : menu manajemen kelas berjalan hingga pengguna memilih 0
    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenu();
            int pilihan = view.bacaPilihanMenu();
            berjalan = prosesPilihan(pilihan);
        }
    }

    // I.S. : pilihan terdefinisi
    // F.S. : aksi sesuai pilihan dijalankan; mengembalikan false jika pilihan 0
    public boolean prosesPilihan(int pilihan) {
        try {
            switch (pilihan) {
                case 1:
                    handleTambahKelas();
                    break;
                case 2:
                    handleLihatDaftarKelas();
                    break;
                case 3:
                    handleCariKelas();
                    break;
                case 4:
                    handleHapusKelas();
                    break;
                case 5:
                    handleTambahMember();
                    break;
                case 6:
                    handleLihatDaftarMember();
                    break;
                case 7:
                    handleHapusMember();
                    break;
                case 8:
                    handleDaftarkanMember();
                    break;
                case 9:
                    handleBatalkanPendaftaran();
                    break;
                case 0:
                    view.tampilkanPesan("Kembali ke menu utama.");
                    return false;
                default:
                    view.tampilkanError("Pilihan menu tidak dikenal.");
                    break;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.tampilkanError(e.getMessage());
        }
        return true;
    }

    // I.S. : view dan service terdefinisi
    // F.S. : kelas baru ditambahkan ke service dan pesan konfirmasi tercetak
    private void handleTambahKelas() {
        InputKelas input = view.inputDataKelas();
        InfoJadwal tersimpan = service.tambahKelas(
                input.id,
                input.nama,
                input.hari,
                input.jam,
                input.instruktur,
                input.kapasitas
        );
        view.tampilkanPesan("Kelas berhasil ditambahkan: " + tersimpan);
    }

    // I.S. : view dan service terdefinisi
    // F.S. : daftar seluruh kelas atau kelas pada hari tertentu tercetak
    private void handleLihatDaftarKelas() {
        String filterHari = view.bacaString("Filter hari (Senin..Minggu, Enter untuk semua): ");
        if (filterHari.isEmpty() || "semua".equalsIgnoreCase(filterHari)) {
            view.tampilkanDaftarKelas(service.getSemuaInfoJadwal(), service);
        } else {
            String hariNormal = KelasService.normalisasiHari(filterHari);
            view.tampilkanKelasPerHari(hariNormal, service.getKelasPerHari(hariNormal), service);
        }
    }

    // I.S. : view dan service terdefinisi
    // F.S. : detail kelas dan daftar pesertanya tercetak, atau pesan tidak ditemukan
    private void handleCariKelas() {
        String idKelas = view.bacaString("Masukkan ID Kelas: ");
        Kelas kelas = service.cariKelas(idKelas);
        if (kelas == null) {
            view.tampilkanError("Kelas dengan ID '" + idKelas + "' tidak ditemukan.");
            return;
        }
        InfoJadwal info = service.getInfoJadwal(idKelas);
        Member[] peserta = service.getPesertaKelas(idKelas);
        view.tampilkanDetailKelas(info, peserta);
    }

    // I.S. : view dan service terdefinisi
    // F.S. : kelas beserta seluruh relasinya terhapus dan pesan konfirmasi tercetak
    private void handleHapusKelas() {
        String idKelas = view.bacaString("Masukkan ID Kelas yang akan dihapus: ");
        service.hapusKelas(idKelas);
        view.tampilkanPesan("Kelas '" + idKelas + "' beserta seluruh relasinya berhasil dihapus.");
    }

    // I.S. : view dan service terdefinisi
    // F.S. : member baru ditambahkan ke MLL dan BST serta pesan konfirmasi tercetak
    private void handleTambahMember() {
        InputMember input = view.inputDataMember();
        Member tersimpan = service.tambahMember(input.id, input.nama, input.paket);
        view.tampilkanPesan(String.format("Member berhasil ditambahkan: [%s] %s (Paket: %s)",
                tersimpan.getId(), tersimpan.getNama(), tersimpan.getJenisPaket()));
    }

    // I.S. : view dan service terdefinisi
    // F.S. : member dihapus beserta relasinya dan antrean kelas terdampak dipromosikan
    private void handleHapusMember() {
        String idMember = view.bacaString("Masukkan ID Member yang akan dihapus: ");
        PromosiInfo[] promosi = service.hapusMemberDanPromosi(idMember);
        view.tampilkanPesan("Member '" + idMember + "' beserta seluruh relasi kelasnya berhasil dihapus.");
        for (int i = 0; i < promosi.length; i++) {
            view.tampilkanPesan("Kursi kosong diisi otomatis dari antrean: " + promosi[i]);
        }
    }

    // I.S. : view dan service terdefinisi
    // F.S. : member didaftarkan ke kelas atau masuk antrean prioritas jika penuh
    private void handleDaftarkanMember() {
        String idKelas = view.bacaString("Masukkan ID Kelas  : ");
        String idMember = view.bacaString("Masukkan ID Member : ");
        HasilPendaftaran hasil = service.daftarkanAtauAntre(idKelas, idMember);
        if (hasil.isLangsungTerdaftar()) {
            view.tampilkanPesan("Member '" + hasil.getMember().getId()
                    + "' berhasil didaftarkan ke kelas '" + hasil.getKelas().getId() + "'.");
        } else {
            view.tampilkanPesan("Kelas '" + hasil.getKelas().getNama() + "' sudah penuh. Member ["
                    + hasil.getMember().getId() + "] " + hasil.getMember().getNama()
                    + " (" + hasil.getMember().getJenisPaket() + ") masuk antrean tunggu posisi #"
                    + hasil.getPosisiAntrean() + ".");
        }
    }

    // I.S. : view dan service terdefinisi
    // F.S. : pendaftaran member dibatalkan dan antrean teratas dipromosikan bila tersedia
    private void handleBatalkanPendaftaran() {
        String idKelas = view.bacaString("Masukkan ID Kelas  : ");
        String idMember = view.bacaString("Masukkan ID Member : ");
        Member pengganti = service.batalkanPendaftaranDanPromosi(idKelas, idMember);
        view.tampilkanPesan("Pendaftaran member '" + idMember + "' di kelas '" + idKelas + "' dibatalkan.");
        if (pengganti != null) {
            view.tampilkanPesan("Kursi kosong diisi otomatis dari antrean: ["
                    + pengganti.getId() + "] " + pengganti.getNama()
                    + " (Paket: " + pengganti.getJenisPaket() + ").");
        }
    }

    // I.S. : view dan service terdefinisi
    // F.S. : daftar seluruh member atau jadwal kelas seorang member (harian/mingguan) tercetak
    private void handleLihatDaftarMember() {
        String idMember = view.bacaString("Filter ID Member (Enter untuk semua member): ");
        if (idMember.isEmpty() || "semua".equalsIgnoreCase(idMember)) {
            view.tampilkanDaftarMember(service.getSemuaMember(), service);
            return;
        }
        Member member = service.cariMember(idMember);
        if (member == null) {
            view.tampilkanError("Member dengan ID '" + idMember + "' tidak ditemukan.");
            return;
        }
        String hari = view.bacaString("Filter hari (Senin..Minggu, Enter untuk semua jadwal): ");
        if (hari.isEmpty() || "semua".equalsIgnoreCase(hari)) {
            JadwalHarian[] jadwalMingguan = service.getJadwalMingguanMember(idMember);
            view.tampilkanJadwalMingguan(member, jadwalMingguan);
        } else {
            String hariNormal = KelasService.normalisasiHari(hari);
            InfoJadwal[] jadwal = service.getJadwalMemberPerHari(idMember, hariNormal);
            view.tampilkanJadwalPerHari(member, hariNormal, jadwal);
        }
    }
}
