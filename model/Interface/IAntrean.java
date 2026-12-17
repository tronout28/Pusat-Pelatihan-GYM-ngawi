package model.Interface;

import model.entity.Member;

public interface IAntrean {

    // I.S. : antrean terdefinisi, member tidak null
    // F.S. : member dimasukkan ke dalam antrean
    void masukkan(Member member);

    // I.S. : antrean terdefinisi
    // F.S. : mengeluarkan dan mengembalikan member terdepan, atau null jika antrean kosong
    Member keluarkan();

    // I.S. : antrean terdefinisi
    // F.S. : mengembalikan member terdepan tanpa menghapusnya, atau null jika antrean kosong
    Member lihatBerikutnya();

    // I.S. : antrean terdefinisi
    // F.S. : mengembalikan true jika antrean kosong
    boolean kosong();

    // I.S. : antrean terdefinisi
    // F.S. : mengembalikan jumlah elemen di dalam antrean
    int ukuran();
}
