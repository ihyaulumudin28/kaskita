package com.kaskita.dto;

import com.kaskita.model.AppUser;
import com.kaskita.util.Indo;

public record UserResponse(String username, String displayName, String role, String initials, Long memberId) {

    public static UserResponse dari(AppUser u) {
        return new UserResponse(u.getUsername(), u.getDisplayName(), u.getRole().name(),
                Indo.inisial(u.getDisplayName()), u.getMemberId());
    }
}
