package model.kebijakan;

import model.Interface.KebijakanPaket;

public class KebijakanPremium implements KebijakanPaket {

    // I.S. : -
    // F.S. : mengembalikan nama paket "Premium"
    @Override
    public String getNamaPaket() {
        return "Premium";
    }

    // I.S. : -
    // F.S. : mengembalikan batas maksimal kelas untuk paket Premium (tanpa batas)
    @Override
    public int getBatasKelas() {
        return Integer.MAX_VALUE;
    }

    // I.S. : -
    // F.S. : mengembalikan bobot prioritas antrean untuk paket Premium (2)
    @Override
    public int getPrioritasAntrean() {
        return 2;
    }
}
