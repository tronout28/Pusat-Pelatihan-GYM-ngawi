package controller;

import java.util.List;
import java.util.Optional;
import model.entity.Member;
import model.entity.MemberPremium;
import model.entity.MemberReguler;
import model.entity.MemberVIP;
import repository.MemberRepository;
import service.MemberService;
import service.QueueService.PromosiInfo;
import view.MemberView;

public class MemberController {

    private MemberRepository repository;
    private MemberService service;
    private MemberView view;

    // I.S. : -
    // F.S. : MemberController terbentuk dengan repository, service, dan view default
    public MemberController() {
        this(null, null, null);
    }

    // I.S. : repository, service, dan view boleh terdefinisi atau null
    // F.S. : MemberController terbentuk memakai instance yang diberikan (atau default jika null)
    public MemberController(MemberRepository repository, MemberService service, MemberView view) {
        if (repository == null) {
            this.repository = new MemberRepository();
        } else {
            this.repository = repository;
        }
        if (service == null) {
            this.service = new MemberService(this.repository);
        } else {
            this.service = service;
        }
        if (view == null) {
            this.view = new MemberView();
        } else {
            this.view = view;
        }
    }

    // I.S. : repository, service, dan view terdefinisi
    // F.S. : menu member berjalan sampai pengguna memilih 0 (kembali ke menu utama)
    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenu();
            int pilihan = view.bacaInt("Pilih menu: ");
            berjalan = prosesPilihan(pilihan);
        }
    }

    // I.S. : pilihan terdefinisi, atribut repository, service, dan view terdefinisi
    // F.S. : aksi sesuai pilihan dijalankan; mengembalikan false jika pilihan 0 (kembali)
    public boolean prosesPilihan(int pilihan) {
        boolean lanjut = true;
        try {
            switch (pilihan) {
                case 1:
                    prosesDaftar();
                    break;
                case 2:
                    prosesCari();
                    break;
                case 3:
                    view.tampilkanJudul("Daftar Member (Terurut In-Order)");
                    repository.cetakInOrder();
                    view.tampilkanRingkasanSingkat(repository.jumlahNode(), repository.jumlahAktif());
                    break;
                case 4:
                    prosesNonaktifAtauHapus();
                    break;
                case 5:
                    view.tampilkanJudul("Struktur Pohon BST");
                    if (repository.getBst().getRoot() == null) {
                        System.out.println("(BST kosong)");
                    } else {
                        view.tampilkanPohon(repository.getBst().getRoot(), 0);
                    }
                    break;
                case 0:
                    view.tampilkanPesan("Kembali ke menu utama.");
                    lanjut = false;
                    break;
                default:
                    view.tampilkanError("Pilihan menu tidak dikenal.");
                    break;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            view.tampilkanError(e.getMessage());
        }
        return lanjut;
    }

    // I.S. : service dan view terdefinisi
    // F.S. : member baru terdaftar di BST jika input valid, selain itu pesan error tercetak
    private void prosesDaftar() {
        String id = view.bacaString("Nomor Member (mis. M001)   : ");
        String nama = view.bacaString("Nama Member                : ");
        String paket = view.bacaString("Paket (Reguler/Premium/VIP): ");
        Member baru = buatMember(id, nama, paket);
        if (baru == null) {
            view.tampilkanError("Paket tidak valid. Gunakan Reguler, Premium, atau VIP.");
        } else {
            service.daftarkanMember(baru);
            view.tampilkanPesan("Member " + baru.getId() + " berhasil didaftarkan.");
        }
    }

    // I.S. : repository dan view terdefinisi
    // F.S. : detail member tercetak (atau pesan tidak ditemukan)
    private void prosesCari() {
        String id = view.bacaString("Nomor Member yang dicari: ");
        Optional<Member> hasil = repository.cariById(id);
        if (hasil.isPresent()) {
            view.tampilkanDetailMember(hasil.get());
        } else {
            view.tampilkanError("Member " + id + " tidak ditemukan.");
        }
    }

    // I.S. : repository, service, dan view terdefinisi
    // F.S. : member dinonaktifkan dan antrean dipromosikan; dihapus dari BST & MLL jika disetujui
    private void prosesNonaktifAtauHapus() {
        String id = view.bacaString("Nomor Member yang dinonaktifkan/dihapus: ");
        if (!repository.cariById(id).isPresent()) {
            view.tampilkanError("Member " + id + " tidak ditemukan.");
            return;
        }
        List<PromosiInfo> promosi = service.nonaktifkanMemberDanPromosi(id);
        if (view.bacaKonfirmasi("Hapus juga data member secara permanen dari BST & MLL?")) {
            repository.hapusById(id);
            if (service.getKelasService() != null) {
                service.getKelasService().getRepository().hapusMember(id);
            }
            view.tampilkanPesan("Member " + id + " dinonaktifkan dan dihapus dari sistem.");
        } else {
            view.tampilkanPesan("Member " + id + " dinonaktifkan (data tetap tersimpan di BST).");
        }
        for (PromosiInfo info : promosi) {
            view.tampilkanPesan("Kursi kosong diisi otomatis dari antrean: " + info);
        }
    }

    // I.S. : id, nama, paket terdefinisi
    // F.S. : mengembalikan Member sesuai paket, null jika paket tidak dikenal
    private Member buatMember(String id, String nama, String paket) {
        if (paket.equalsIgnoreCase("Reguler")) {
            return new MemberReguler(id, nama);
        } else if (paket.equalsIgnoreCase("Premium")) {
            return new MemberPremium(id, nama);
        } else if (paket.equalsIgnoreCase("VIP")) {
            return new MemberVIP(id, nama);
        }
        return null;
    }
}
