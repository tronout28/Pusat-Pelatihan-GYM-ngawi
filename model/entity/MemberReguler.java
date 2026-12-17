package model.entity;

import model.kebijakan.KebijakanReguler;

public class MemberReguler extends Member {

    // I.S. : id dan nama terdefinisi
    // F.S. : objek MemberReguler terbentuk dengan masa aktif default
    public MemberReguler(String id, String nama) {
        super(id, nama, new KebijakanReguler());
    }

    // I.S. : id, nama terdefinisi, masaAktifHari >= 0
    // F.S. : objek MemberReguler terbentuk dengan masa aktif tertentu
    public MemberReguler(String id, String nama, int masaAktifHari) {
        super(id, nama, new KebijakanReguler(), masaAktifHari);
    }

    // I.S. : objek MemberReguler terdefinisi
    // F.S. : mengembalikan "Reguler"
    @Override
    public String getJenisPaket() {
        return "Reguler";
    }
}
