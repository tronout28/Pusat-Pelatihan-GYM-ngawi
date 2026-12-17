package model.Interface;

public interface KebijakanPaket {

    // I.S. : objek kebijakan terdefinisi
    // F.S. : mengembalikan nama jenis paket member
    String getNamaPaket();

    // I.S. : objek kebijakan terdefinisi
    // F.S. : mengembalikan batas maksimal jumlah kelas yang dapat diikuti
    int getBatasKelas();

    // I.S. : objek kebijakan terdefinisi
    // F.S. : mengembalikan bobot prioritas antrean (nilai lebih besar = prioritas lebih tinggi)
    int getPrioritasAntrean();
}
