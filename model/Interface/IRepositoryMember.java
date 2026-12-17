package model.Interface;

import java.util.List;
import java.util.Optional;
import model.entity.Member;

public interface IRepositoryMember {

    void simpan(Member member);

    Optional<Member> cariById(String id);

    List<Member> ambilSemua();
}
