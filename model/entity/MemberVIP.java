package model.entity;

import model.kebijakan.KebijakanVIP;

public class MemberVIP extends Member {

    public MemberVIP(String id, String nama) {
        super(id, nama, new KebijakanVIP());
    }

    @Override
    public String getJenisPaket() {
        return "VIP";
    }
}
