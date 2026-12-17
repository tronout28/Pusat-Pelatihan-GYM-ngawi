package model.kebijakan;

import model.Interface.KebijakanPaket;

public class KebijakanVIP implements KebijakanPaket {

    @Override
    public String getNamaPaket() {
        return "VIP";
    }

    @Override
    public int getBatasKelas() {
        return 5;
    }
}
