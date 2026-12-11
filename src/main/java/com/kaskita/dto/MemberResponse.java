package com.kaskita.dto;

import com.kaskita.model.Member;
import com.kaskita.util.Indo;

public record MemberResponse(Long id, String nama, String nim, boolean active, String initials) {

    public static MemberResponse dari(Member m) {
        return new MemberResponse(m.getId(), m.getNama(), m.getNim(), m.isActive(), Indo.inisial(m.getNama()));
    }
}
