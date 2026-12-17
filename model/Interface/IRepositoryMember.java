package model.Interface;

import model.entity.Member;

public interface IRepositoryMember {

    // I.S. : member tidak null dan ID member belum terdaftar
    // F.S. : member tersimpan ke dalam repository
    void simpan(Member member);

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan Member dengan ID tersebut, atau null jika tidak ditemukan
    Member cariById(String id);

    // I.S. : repository terdefinisi
    // F.S. : menonaktifkan dan menghapus member dengan ID tersebut jika ditemukan
    boolean hapusById(String id);

    // I.S. : repository terdefinisi
    // F.S. : mengembalikan seluruh Member dalam repository sebagai array
    Member[] ambilSemua();
}
