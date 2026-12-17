package model.entity;

import model.kebijakan.KebijakanPremium;

public class MemberPremium extends Member {

    // I.S. : id dan nama terdefinisi
    // F.S. : objek MemberPremium terbentuk dengan masa aktif default
    public MemberPremium(String id, String nama) {
        super(id, nama, new KebijakanPremium());
    }

    // I.S. : id, nama terdefinisi, masaAktifHari >= 0
    // F.S. : objek MemberPremium terbentuk dengan masa aktif tertentu
    public MemberPremium(String id, String nama, int masaAktifHari) {
        super(id, nama, new KebijakanPremium(), masaAktifHari);
    }

    // I.S. : objek MemberPremium terdefinisi
    // F.S. : mengembalikan "Premium"
    @Override
    public String getJenisPaket() {
        return "Premium";
    }
}
