package controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import model.entity.Kelas;
import model.entity.Member;
import service.KelasService;
import service.KelasService.InfoJadwal;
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

    public KelasController() {
        this(new KelasService(), new KelasView());
    }

    public KelasController(KelasService service, KelasView view) {
        this.service = service != null ? service : new KelasService();
        this.view = view != null ? view : new KelasView();
    }

    public KelasService getService() {
        return service;
    }

    public KelasView getView() {
        return view;
    }

    /**
     * Menjalankan loop menu interaktif manajemen kelas gym.
     */
    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenu();
            int pilihan = view.bacaPilihanMenu();
            berjalan = prosesPilihan(pilihan);
        }
    }

    /**
     * Memproses satu pilihan menu. Mengembalikan false jika pengguna memilih keluar (0).
     */
    public boolean prosesPilihan(int pilihan) {
        try {
            switch (pilihan) {
                case 1:
                    handleTambahKelas();
                    break;
                case 2:
                    view.tampilkanDaftarKelas(service.getSemuaInfoJadwal(), service);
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
                    view.tampilkanDaftarMember(service.getSemuaMember(), service);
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
                case 10:
                    handleCekRelasi();
                    break;
                case 11:
                    handleJadwalMemberPerHari();
                    break;
                case 12:
                    handleJadwalMingguanMember();
                    break;
                case 13:
                    handleKelasPerHari();
                    break;
                case 14:
                    view.tampilkanDuaArah(
                            service.formatTampilanDuaArahKelasKeMember(),
                            service.formatTampilanDuaArahMemberKeKelas()
                    );
                    break;
                case 15:
                    view.tampilkanStatistik(
                            service.hitungJumlahKelas(),
                            service.hitungJumlahMember(),
                            service.hitungJumlahRelasi()
                    );
                    break;
                case 0:
                    view.tampilkanPesan("Keluar dari menu manajemen kelas.");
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

    private void handleCariKelas() {
        String idKelas = view.bacaString("Masukkan ID Kelas: ");
        Kelas kelas = service.cariKelas(idKelas);
        if (kelas == null) {
            view.tampilkanError("Kelas dengan ID '" + idKelas + "' tidak ditemukan.");
            return;
        }
        InfoJadwal info = service.getInfoJadwal(idKelas);
        List<Member> peserta = service.getPesertaKelas(idKelas);
        view.tampilkanDetailKelas(info, peserta);
    }

    private void handleHapusKelas() {
        String idKelas = view.bacaString("Masukkan ID Kelas yang akan dihapus: ");
        service.hapusKelas(idKelas);
        view.tampilkanPesan("Kelas '" + idKelas + "' beserta seluruh relasinya berhasil dihapus.");
    }

    private void handleTambahMember() {
        InputMember input = view.inputDataMember();
        Member tersimpan = service.tambahMember(input.id, input.nama, input.paket);
        view.tampilkanPesan(String.format("Member berhasil ditambahkan: [%s] %s (Paket: %s)",
                tersimpan.getId(), tersimpan.getNama(), tersimpan.getJenisPaket()));
    }

    private void handleHapusMember() {
        String idMember = view.bacaString("Masukkan ID Member yang akan dihapus: ");
        List<PromosiInfo> promosi = service.hapusMemberDanPromosi(idMember);
        view.tampilkanPesan("Member '" + idMember + "' beserta seluruh relasi kelasnya berhasil dihapus.");
        for (PromosiInfo info : promosi) {
            view.tampilkanPesan("Kursi kosong diisi otomatis dari antrean: " + info);
        }
    }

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

    private void handleBatalkanPendaftaran() {
        String idKelas = view.bacaString("Masukkan ID Kelas  : ");
        String idMember = view.bacaString("Masukkan ID Member : ");
        Optional<Member> pengganti = service.batalkanPendaftaranDanPromosi(idKelas, idMember);
        view.tampilkanPesan("Pendaftaran member '" + idMember + "' di kelas '" + idKelas + "' dibatalkan.");
        if (pengganti.isPresent()) {
            Member m = pengganti.get();
            view.tampilkanPesan("Kursi kosong diisi otomatis dari antrean: ["
                    + m.getId() + "] " + m.getNama() + " (Paket: " + m.getJenisPaket() + ").");
        }
    }

    private void handleCekRelasi() {
        String idKelas = view.bacaString("Masukkan ID Kelas  : ");
        String idMember = view.bacaString("Masukkan ID Member : ");
        boolean terdaftar = service.cekMemberTerdaftarDiKelas(idKelas, idMember);
        if (terdaftar) {
            view.tampilkanPesan("YA, member '" + idMember + "' terdaftar pada kelas '" + idKelas + "'.");
        } else {
            view.tampilkanPesan("TIDAK, member '" + idMember + "' tidak terdaftar pada kelas '" + idKelas + "'.");
        }
    }

    private void handleJadwalMemberPerHari() {
        String idMember = view.bacaString("Masukkan ID Member           : ");
        String hari = view.bacaString("Masukkan Hari (Senin..Minggu): ");
        Member member = service.cariMember(idMember);
        if (member == null) {
            view.tampilkanError("Member dengan ID '" + idMember + "' tidak ditemukan.");
            return;
        }
        String hariNormal = KelasService.normalisasiHari(hari);
        List<InfoJadwal> jadwal = service.getJadwalMemberPerHari(idMember, hariNormal);
        view.tampilkanJadwalPerHari(member, hariNormal, jadwal);
    }

    private void handleJadwalMingguanMember() {
        String idMember = view.bacaString("Masukkan ID Member: ");
        Member member = service.cariMember(idMember);
        if (member == null) {
            view.tampilkanError("Member dengan ID '" + idMember + "' tidak ditemukan.");
            return;
        }
        Map<String, List<InfoJadwal>> jadwalMingguan = service.getJadwalMingguanMember(idMember);
        view.tampilkanJadwalMingguan(member, jadwalMingguan);
    }

    private void handleKelasPerHari() {
        String hari = view.bacaString("Masukkan Hari (Senin..Minggu): ");
        String hariNormal = KelasService.normalisasiHari(hari);
        List<InfoJadwal> daftarKelas = service.getKelasPerHari(hariNormal);
        view.tampilkanKelasPerHari(hariNormal, daftarKelas, service);
    }
}
