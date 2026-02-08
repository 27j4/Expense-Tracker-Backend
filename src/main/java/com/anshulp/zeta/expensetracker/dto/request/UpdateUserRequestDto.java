package com.anshulp.zeta.expensetracker.dto.request;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class UpdateUserRequestDto {

    private String name;
    private String email;
    private String password;
    private String role = "USER"; // Default role is USER

}
