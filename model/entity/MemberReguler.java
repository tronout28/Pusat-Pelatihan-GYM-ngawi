package model.entity;

import model.kebijakan.KebijakanReguler;

public class MemberReguler extends Member {

    public MemberReguler(String id, String nama) {
        super(id, nama, new KebijakanReguler());
    }

    @Override
    public String getJenisPaket() {
        return "Reguler";
    }
}
