package model.kebijakan;

import model.Interface.KebijakanPaket;

public class KebijakanPremium implements KebijakanPaket {

    @Override
    public String getNamaPaket() {
        return "Premium";
    }

    @Override
    public int getBatasKelas() {
        return 10;
    }
}
