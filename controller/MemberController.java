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
    // F.S. : menu member berjalan sampai pengguna memilih 0 (keluar)
    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            view.tampilkanMenu();
            int pilihan = view.bacaInt("Pilih menu: ");
            berjalan = prosesPilihan(pilihan);
        }
    }

    // I.S. : pilihan terdefinisi, atribut repository, service, dan view terdefinisi
    // F.S. : aksi sesuai pilihan dijalankan; mengembalikan false jika pilihan 0 (keluar)
    public boolean prosesPilihan(int pilihan) {
        boolean lanjut = true;
        try {
            if (pilihan == 1) {
                prosesDaftar();
            } else if (pilihan == 2) {
                prosesCari();
            } else if (pilihan == 3) {
                prosesNonaktif();
            } else if (pilihan == 4) {
                prosesHapus();
            } else if (pilihan == 5) {
                view.tampilkanJudul("Member (In-Order)");
                repository.cetakInOrder();
            } else if (pilihan == 6) {
                view.tampilkanJudul("Member (Pre-Order)");
                repository.cetakPreOrder();
            } else if (pilihan == 7) {
                view.tampilkanJudul("Member (Post-Order)");
                repository.cetakPostOrder();
            } else if (pilihan == 8) {
                view.tampilkanMinMax(repository.cariMin(), repository.cariMax());
            } else if (pilihan == 9) {
                view.tampilkanStatistik(repository.tinggiPohon(), repository.jumlahNode(), repository.jumlahAktif());
            } else if (pilihan == 10) {
                view.tampilkanJudul("Struktur Pohon BST");
                view.tampilkanPohon(repository.getBst().getRoot(), 0);
            } else if (pilihan == 0) {
                view.tampilkanPesan("Keluar dari menu member.");
                lanjut = false;
            } else {
                view.tampilkanError("Pilihan menu tidak dikenal.");
            }
        } catch (IllegalArgumentException e) {
            view.tampilkanError(e.getMessage());
        } catch (IllegalStateException e) {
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
    // F.S. : member dinonaktifkan; node dihapus dari BST jika pengguna menyetujui
    private void prosesNonaktif() {
        String id = view.bacaString("Nomor Member yang dinonaktifkan: ");
        if (repository.cariById(id).isPresent()) {
            List<PromosiInfo> promosi = service.nonaktifkanMemberDanPromosi(id);
            if (view.bacaKonfirmasi("Hapus juga node member dari BST?")) {
                repository.hapusById(id);
                if (service.getKelasService() != null) {
                    service.getKelasService().getRepository().hapusMember(id);
                }
                view.tampilkanPesan("Member " + id + " dinonaktifkan dan dihapus dari BST.");
            } else {
                view.tampilkanPesan("Member " + id + " dinonaktifkan (tetap ada di BST).");
            }
            for (PromosiInfo info : promosi) {
                view.tampilkanPesan("Kursi kosong diisi otomatis dari antrean: " + info);
            }
        } else {
            view.tampilkanError("Member " + id + " tidak ditemukan.");
        }
    }

    // I.S. : repository, service, dan view terdefinisi
    // F.S. : member dinonaktifkan lalu dihapus dari BST jika ditemukan
    private void prosesHapus() {
        String id = view.bacaString("Nomor Member yang dihapus: ");
        if (repository.cariById(id).isPresent()) {
            List<PromosiInfo> promosi = service.nonaktifkanMemberDanPromosi(id);
            repository.hapusById(id);
            if (service.getKelasService() != null) {
                service.getKelasService().getRepository().hapusMember(id);
            }
            view.tampilkanPesan("Member " + id + " dihapus dari BST.");
            for (PromosiInfo info : promosi) {
                view.tampilkanPesan("Kursi kosong diisi otomatis dari antrean: " + info);
            }
        } else {
            view.tampilkanError("Member " + id + " tidak ditemukan.");
        }
    }

    // I.S. : id, nama, paket terdefinisi
    // F.S. : mengembalikan Member sesuai paket, null jika paket tidak dikenal
    private Member buatMember(String id, String nama, String paket) {
        Member hasil = null;
        if (paket.equalsIgnoreCase("Reguler")) {
            hasil = new MemberReguler(id, nama);
        } else if (paket.equalsIgnoreCase("Premium")) {
            hasil = new MemberPremium(id, nama);
        } else if (paket.equalsIgnoreCase("VIP")) {
            hasil = new MemberVIP(id, nama);
        }
        return hasil;
    }
}
