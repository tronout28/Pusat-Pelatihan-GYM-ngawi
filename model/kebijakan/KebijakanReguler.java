package model.kebijakan;

import model.Interface.KebijakanPaket;

public class KebijakanReguler implements KebijakanPaket {

    // I.S. : -
    // F.S. : mengembalikan nama paket "Reguler"
    @Override
    public String getNamaPaket() {
        return "Reguler";
    }

    // I.S. : -
    // F.S. : mengembalikan batas maksimal kelas untuk paket Reguler (2 kelas)
    @Override
    public int getBatasKelas() {
        return 2;
    }

    // I.S. : -
    // F.S. : mengembalikan bobot prioritas antrean untuk paket Reguler (1)
    @Override
    public int getPrioritasAntrean() {
        return 1;
    }
}
