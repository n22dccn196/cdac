package vn.ptithcm.e22.myauction.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.ptithcm.e22.myauction.config.ValidPassword;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {
    private String id;
    // @NotEmpty(message = "Username should not be empty")
    private String username;
    // @NotEmpty(message = "Password should not be empty")
    @ValidPassword
    private String password;
}
