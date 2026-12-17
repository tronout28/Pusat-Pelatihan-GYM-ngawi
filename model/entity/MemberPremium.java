package model.entity;

import model.kebijakan.KebijakanPremium;

public class MemberPremium extends Member {

    public MemberPremium(String id, String nama) {
        super(id, nama, new KebijakanPremium());
    }

    @Override
    public String getJenisPaket() {
        return "Premium";
    }
}
