package model.entity;

import model.kebijakan.KebijakanVIP;

public class MemberVIP extends Member {

    // I.S. : id dan nama terdefinisi
    // F.S. : objek MemberVIP terbentuk dengan masa aktif default
    public MemberVIP(String id, String nama) {
        super(id, nama, new KebijakanVIP());
    }

    // I.S. : id, nama terdefinisi, masaAktifHari >= 0
    // F.S. : objek MemberVIP terbentuk dengan masa aktif tertentu
    public MemberVIP(String id, String nama, int masaAktifHari) {
        super(id, nama, new KebijakanVIP(), masaAktifHari);
    }

    // I.S. : objek MemberVIP terdefinisi
    // F.S. : mengembalikan "VIP"
    @Override
    public String getJenisPaket() {
        return "VIP";
    }
}
