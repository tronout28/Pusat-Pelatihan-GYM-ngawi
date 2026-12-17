package model.kebijakan;

import model.Interface.KebijakanPaket;

public class KebijakanVIP implements KebijakanPaket {

    // I.S. : -
    // F.S. : mengembalikan nama paket "VIP"
    @Override
    public String getNamaPaket() {
        return "VIP";
    }

    // I.S. : -
    // F.S. : mengembalikan batas maksimal kelas untuk paket VIP (tanpa batas)
    @Override
    public int getBatasKelas() {
        return Integer.MAX_VALUE;
    }

    // I.S. : -
    // F.S. : mengembalikan bobot prioritas antrean untuk paket VIP (3)
    @Override
    public int getPrioritasAntrean() {
        return 3;
    }
}
