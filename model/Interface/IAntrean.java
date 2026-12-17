package model.Interface;

import java.util.Optional;
import model.entity.Member;

public interface IAntrean {

    void masukkan(Member member);

    Optional<Member> keluarkan();

    Optional<Member> lihatBerikutnya();

    boolean kosong();

    int ukuran();
}
