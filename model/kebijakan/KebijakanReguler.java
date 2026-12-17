package model.kebijakan;

import model.Interface.KebijakanPaket;

public class KebijakanReguler implements KebijakanPaket {

    @Override
    public String getNamaPaket() {
        return "Reguler";
    }

    @Override
    public int getBatasKelas() {
        return 2;
    }
}
